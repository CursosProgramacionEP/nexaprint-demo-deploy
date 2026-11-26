package com.nexaprint.backend.util;

import com.nexaprint.backend.repository.PasswordRecoveryRepository;
import lombok.RequiredArgsConstructor;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class JwtUtil {
    private final PasswordRecoveryRepository passwordRecoveries;

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * Construye la clave HMAC a partir del secreto configurado.
     *
     * @return clave de firma de los JWT
     * @author Grupo 07
     */
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(
                java.util.Base64.getEncoder().encodeToString(secret.getBytes())
        );
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Emite un JWT firmado con correo, rol, versión de sesión y tiempo de expiración.
     *
     * @param email correo de la cuenta
     * @param rol rol de la cuenta
     * @return token JWT firmado
     * @author Grupo 07
     */
    public String generateToken(String email, String rol) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("rol", rol);
        claims.put("sessionVersion", currentSessionVersion(email));
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extrae el correo del sujeto de un JWT cuya firma se comprueba al leerlo.
     *
     * @param token token que debe verificarse
     * @return correo del sujeto
     * @author Grupo 07
     */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Lee el rol registrado en el JWT; la autorización efectiva se consulta en la base de datos.
     *
     * @param token token que debe verificarse
     * @return rol contenido en la reclamación del token
     * @author Grupo 07
     */
    public String extractRol(String token) {
        return extractAllClaims(token).get("rol", String.class);
    }

    /**
     * Comprueba identidad, expiración y versión de sesión para rechazar tokens anteriores a una recuperación.
     *
     * @param token token que debe verificarse
     * @param email correo de la cuenta
     * @return true si el token corresponde a la cuenta y conserva su vigencia
     * @author Grupo 07
     */
    public boolean isTokenValid(String token, String email) {
        final String tokenEmail = extractEmail(token);
        Object value = extractAllClaims(token).get("sessionVersion");
        long version = value instanceof Number number ? number.longValue() : 0L;
        return tokenEmail.equals(email) && !isTokenExpired(token)
            && version == currentSessionVersion(email);
    }

    /**
     * Consulta la versión de sesión de la cuenta; las cuentas sin recuperación usan la versión cero.
     *
     * @param email correo de la cuenta
     * @return versión de sesión almacenada o 0
     * @author Grupo 07
     */
    private long currentSessionVersion(String email) {
        return passwordRecoveries.findById(email.trim().toLowerCase(java.util.Locale.ROOT))
            .map(com.nexaprint.backend.entity.PasswordRecovery::getSessionVersion).orElse(0L);
    }

    /**
     * Compara la expiración del token con la hora actual.
     *
     * @param token token que debe verificarse
     * @return true si la fecha de expiración ya pasó
     * @author Grupo 07
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Lee la fecha de expiración del token firmado.
     *
     * @param token token que debe verificarse
     * @return fecha de expiración del JWT
     * @author Grupo 07
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Resuelve una reclamación a partir del conjunto de datos verificado del token.
     *
     * @param <T> tipo de la reclamación solicitada
     * @param token token que debe verificarse
     * @param claimsResolver función que selecciona el dato requerido
     * @return valor de la reclamación seleccionada
     * @author Grupo 07
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Verifica firma y vigencia al interpretar el JWT y devuelve sus reclamaciones.
     *
     * @param token token que debe verificarse
     * @return reclamaciones verificadas del token
     * @throws io.jsonwebtoken.JwtException si la firma, vigencia o estructura del token no es válida
     * @author Grupo 07
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
