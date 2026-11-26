package com.nexaprint.backend.service;

import com.nexaprint.backend.exception.PasswordRecoveryException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;
import java.nio.charset.StandardCharsets;

@Service @RequiredArgsConstructor
public class PasswordRecoveryMailSender {
    private final JavaMailSender sender;
    @Value("${app.recovery.enabled:false}")
    private boolean enabled;
    @Value("${app.recovery.from:}")
    private String from;
    @Value("${spring.mail.username:}")
    private String username;
    @Value("${spring.mail.password:}")
    private String password;
    @Value("classpath:mail/password-reset.html")
    private Resource template;

    /**
     * Verifica que la recuperación esté habilitada y que existan las credenciales SMTP requeridas.
     *
     * @throws PasswordRecoveryException si el correo no está configurado
     * @author Grupo 07
     */
    public void requireConfiguration() {
        if (!enabled || from.isBlank() || username.isBlank() || password.isBlank()) {
            throw new PasswordRecoveryException(HttpStatus.SERVICE_UNAVAILABLE,
                "La recuperación por correo aún no está configurada. Contacta al administrador.");
        }
    }

    /**
     * Prepara el correo con botón HTML y alternativa en texto plano, y lo entrega al transporte SMTP.
     *
     * @param recipient correo registrado de la cuenta destinataria
     * @param resetUrl enlace de recuperación generado por el servidor
     * @throws org.springframework.mail.MailException si falla la preparación o el envío del mensaje
     * @author Grupo 07
     */
    public void sendLink(String recipient, String resetUrl) {
        try {
            var message = sender.createMimeMessage();
            var helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(recipient);
            helper.setSubject("NexaPrint · Restablezca su contraseña");
            String html = template.getContentAsString(StandardCharsets.UTF_8)
                .replace("{{RESET_URL}}", HtmlUtils.htmlEscape(resetUrl));
            String plain = "Hola,\n\nRecibimos una solicitud para restablecer su contraseña de NexaPrint.\n" +
                "Abra este enlace para crear una nueva contraseña:\n" + resetUrl +
                "\n\nEl enlace caduca en 10 minutos y solo puede usarse una vez.\n" +
                "Si no solicitó este cambio, ignore este correo.\n\nNexaPrint · Taller 3D y Electrónica";
            helper.setText(plain, html);
            sender.send(message);
        } catch (org.springframework.mail.MailException failure) {
            throw failure;
        } catch (Exception failure) {
            throw new MailPreparationException("No se pudo preparar el correo de recuperación", failure);
        }
    }
}
