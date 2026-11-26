package com.nexaprint.backend.exception;

import com.nexaprint.backend.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Construye una respuesta de error con fecha, estado y mensaje.
     *
     * @param status código de estado HTTP
     * @param mensaje mensaje que se devolverá
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    private ResponseEntity<ErrorResponse> error(int status, String mensaje) {
        return ResponseEntity.status(status).body(ErrorResponse.builder()
                .timestamp(LocalDateTime.now()).status(status).mensaje(mensaje).build());
    }

    /**
     * Devuelve HTTP 403 para un recurso no autorizado.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> forbidden(Exception ex) { return error(403, ex.getMessage()); }

    /**
     * Devuelve HTTP 401 sin revelar detalles de las credenciales.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ErrorResponse> unauthorized(Exception ex) { return error(401, "Credenciales invalidas o cuenta desactivada"); }

    /**
     * Devuelve HTTP 409 para conflictos de reglas de negocio, integridad o concurrencia.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler({ConflictoException.class, org.springframework.dao.DataIntegrityViolationException.class,
            org.springframework.dao.PessimisticLockingFailureException.class})
    public ResponseEntity<ErrorResponse> conflict(Exception ex) {
        return error(409, ex instanceof ConflictoException ? ex.getMessage() : "Conflicto con datos existentes. Actualiza y vuelve a intentar");
    }

    /**
     * Devuelve HTTP 400 para datos de entrada o parámetros inválidos.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler({IllegalArgumentException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.multipart.support.MissingServletRequestPartException.class})
    public ResponseEntity<ErrorResponse> badRequest(Exception ex) { return error(400, "Datos invalidos: revisa los campos enviados"); }

    /**
     * Devuelve HTTP 413 cuando el archivo supera el tamaño permitido.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> tooLarge(Exception ex) { return error(413, "El archivo supera los 5 MB permitidos"); }

    /**
     * Devuelve HTTP 409 cuando el correo ya está registrado.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(EmailYaRegistradoException.class)
    public ResponseEntity<ErrorResponse> handleEmailYaRegistrado(EmailYaRegistradoException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Devuelve HTTP 404 cuando el recurso solicitado no existe.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Devuelve HTTP 409 cuando el nombre de insumo ya está registrado.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(InsumoYaExisteException.class)
    public ResponseEntity<ErrorResponse> handleInsumoYaExiste(InsumoYaExisteException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .mensaje(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Devuelve HTTP 401 cuando falla la autenticación.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.UNAUTHORIZED.value())
                .mensaje("Email o contraseña incorrectos")
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * Agrupa los errores de validación por campo y devuelve HTTP 400.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fieldError -> errores.put(fieldError.getField(), fieldError.getDefaultMessage()));

        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .mensaje("Error de validación en los datos enviados")
                .errores(errores)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Devuelve HTTP 500 con un mensaje genérico para no exponer detalles internos.
     *
     * @param ex excepción que origina la respuesta
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .mensaje("Ocurrio un error inesperado")
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
