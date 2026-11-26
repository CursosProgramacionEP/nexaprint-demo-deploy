package com.nexaprint.backend.config;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

final class SecurityErrors {
    private SecurityErrors() {}
    /**
     * Escribe una respuesta JSON UTF-8 con estado HTTP y mensaje para errores de seguridad.
     *
     * @param response respuesta HTTP que se escribirá
     * @param status código de estado HTTP
     * @param mensaje mensaje que se devolverá
     * @throws IOException si no puede completarse la operación
     * @author Grupo 07
     */
    static void write(HttpServletResponse response, int status, String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"mensaje\":\"" + mensaje + "\"}");
    }
}

