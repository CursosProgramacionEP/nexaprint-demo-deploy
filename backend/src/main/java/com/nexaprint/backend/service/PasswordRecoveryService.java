package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.request.PasswordResetRequest;
import com.nexaprint.backend.entity.PasswordRecovery;
import com.nexaprint.backend.exception.PasswordRecoveryException;
import com.nexaprint.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;

@Service @RequiredArgsConstructor @Slf4j
public class PasswordRecoveryService {
    public static final String REQUEST_MESSAGE =
        "Si el correo pertenece a una cuenta activa, recibirá instrucciones para restablecer su contraseña.";
    private final UsuarioRepository users;
    private final PasswordRecoveryRepository recoveries;
    private final PasswordEncoder encoder;
    private final PasswordRecoveryMailSender mail;
    private final SecureRandom random = new SecureRandom();
    @Value("${app.recovery.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    /**
     * Normaliza el correo utilizado como clave del registro de recuperación.
     *
     * @param email correo de la cuenta
     * @return correo sin espacios externos y en minúsculas
     * @author Grupo 07
     */
    private String key(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    /**
     * Genera un enlace aleatorio de un solo uso, almacena su hash y envía instrucciones a una cuenta activa respetando el intervalo de reenvío.
     *
     * @param email correo de la cuenta
     * @throws com.nexaprint.backend.exception.PasswordRecoveryException si falta configuración de correo o de la URL del frontend
     * @author Grupo 07
     */
    @Transactional
    public void requestLink(String email) {
        mail.requireConfiguration();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        String link = resetLink(token);
        var found = users.findForPasswordRecovery(email.trim());
        if (found.isEmpty() || !found.get().isActivo()) return;
        var user = found.get();
        String id = key(user.getEmail());
        var record = recoveries.findById(id).orElseGet(() -> new PasswordRecovery(id));
        Instant now = Instant.now();
        if (record.getLastSentAt() != null && now.isBefore(record.getLastSentAt().plusSeconds(60))) return;
        record.setCodeHash(hash(token));
        record.setExpiresAt(now.plusSeconds(600));
        record.setLastSentAt(now);
        record.setAttempts(0);
        recoveries.save(record);
        try {
            mail.sendLink(user.getEmail(), link);
        } catch (MailException failure) {
            record.setCodeHash(null);
            recoveries.save(record);
            log.warn("No se pudo enviar un enlace de recuperación. Revisa SMTP. Tipo: {}",
                failure.getClass().getSimpleName());
        }
    }

    /**
     * Comprueba vigencia y cuenta activa sin consumir el enlace de recuperación.
     *
     * @param token token que debe verificarse
     * @throws com.nexaprint.backend.exception.PasswordRecoveryException si el enlace es inválido, vencido o utilizado
     * @author Grupo 07
     */
    @Transactional
    public void validateToken(String token) { activeRecord(token); }

    /**
     * Cambia la contraseña con BCrypt, consume el enlace e invalida los JWT emitidos antes del restablecimiento.
     *
     * @param request datos validados de la operación
     * @throws com.nexaprint.backend.exception.PasswordRecoveryException si el enlace no es válido o la contraseña excede el límite de bytes de BCrypt
     * @author Grupo 07
     */
    @Transactional
    public void reset(PasswordResetRequest request) {
        var record = activeRecord(request.token());
        var user = users.findForPasswordRecovery(record.getEmail()).orElseThrow(this::invalidLink);
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new PasswordRecoveryException(HttpStatus.BAD_REQUEST,
                "La contraseña es demasiado larga. Use como máximo 72 bytes.");
        }
        user.setPasswordHash(encoder.encode(request.password()));
        users.save(user);
        record.setCodeHash(null);
        record.setExpiresAt(null);
        record.setSessionVersion(record.getSessionVersion() + 1);
        recoveries.save(record);
    }

    /**
     * Localiza el hash del enlace y bloquea al usuario antes de comprobar vigencia y disponibilidad.
     *
     * @param token token que debe verificarse
     * @return registro válido que puede consumirse dentro de la transacción
     * @throws com.nexaprint.backend.exception.PasswordRecoveryException si el enlace no corresponde a una cuenta activa o ya no sirve
     * @author Grupo 07
     */
    private PasswordRecovery activeRecord(String token) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) throw invalidLink();
        String digest = hash(token);
        String email = recoveries.findEmailByTokenHash(digest).orElseThrow(this::invalidLink);
        // Bloquear primero al usuario y después leer el registro actualizado.
        var user = users.findForPasswordRecovery(email).orElseThrow(this::invalidLink);
        var record = recoveries.findById(email).orElseThrow(this::invalidLink);
        if (!user.isActivo() || record.getCodeHash() == null || record.getExpiresAt() == null ||
            !Instant.now().isBefore(record.getExpiresAt()) ||
            !MessageDigest.isEqual(record.getCodeHash().getBytes(StandardCharsets.US_ASCII),
                digest.getBytes(StandardCharsets.US_ASCII))) throw invalidLink();
        return record;
    }

    /**
     * Construye el enlace desde la URL configurada del frontend, sin aceptar un destino de la petición HTTP.
     *
     * @param token token que debe verificarse
     * @return URL del formulario con el token en su fragmento
     * @throws com.nexaprint.backend.exception.PasswordRecoveryException si la URL configurada no es válida
     * @author Grupo 07
     */
    private String resetLink(String token) {
        try {
            URI base = URI.create(frontendUrl.trim());
            if (!Set.of("http", "https").contains(base.getScheme()) || base.getHost() == null ||
                base.getUserInfo() != null || base.getQuery() != null || base.getFragment() != null) {
                throw new IllegalArgumentException();
            }
            // El destino proviene de configuración, nunca de la cabecera Host del solicitante.
            return base.toString().replaceAll("/+$", "") + "/restablecer-contrasena#token=" + token;
        } catch (IllegalArgumentException failure) {
            throw new PasswordRecoveryException(HttpStatus.SERVICE_UNAVAILABLE,
                "La recuperación por correo aún no está configurada. Contacta al administrador.");
        }
    }

    /**
     * Calcula SHA-256 del token aleatorio de 256 bits para no almacenarlo en texto plano.
     *
     * @param token token que debe verificarse
     * @return representación hexadecimal del hash, de 64 caracteres
     * @author Grupo 07
     */
    private String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }

    /**
     * Construye el error genérico para enlaces inexistentes, vencidos o consumidos.
     *
     * @return excepción de recuperación con estado HTTP 400
     * @author Grupo 07
     */
    private PasswordRecoveryException invalidLink() {
        return new PasswordRecoveryException(HttpStatus.BAD_REQUEST,
            "El enlace es inválido, ha vencido o ya fue utilizado. Solicite uno nuevo.");
    }
}
