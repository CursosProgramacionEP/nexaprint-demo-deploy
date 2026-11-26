package com.nexaprint.backend.service;

import com.nexaprint.backend.exception.PasswordRecoveryException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class PasswordRecoveryRateLimiter {
    private record Window(long started, int count) {}
    private final Map<String, Window> windows = new HashMap<>();
    private static final long WINDOW_MS = 600_000;

    /**
     * Limita por operación e IP las peticiones de recuperación dentro de una ventana de diez minutos.
     *
     * @param operation request, validate o reset
     * @param address dirección remota observada por el servidor
     * @throws com.nexaprint.backend.exception.PasswordRecoveryException si se supera el límite de peticiones
     * @author Grupo 07
     */
    public synchronized void check(String operation, String address) {
        long now = System.currentTimeMillis();
        windows.entrySet().removeIf(entry -> now - entry.getValue().started() >= WINDOW_MS);
        String key = operation + ":" + address;
        var previous = windows.get(key);
        int maximum = operation.equals("request") ? 5 : 20;
        if ((previous != null && previous.count() >= maximum) ||
            (previous == null && windows.size() >= 4096)) {
            throw new PasswordRecoveryException(HttpStatus.TOO_MANY_REQUESTS,
                "Demasiados intentos. Espera unos minutos antes de volver a intentarlo.");
        }
        windows.put(key, new Window(previous == null ? now : previous.started(),
            previous == null ? 1 : previous.count() + 1));
    }
}
