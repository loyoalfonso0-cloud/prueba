package com.de.escritorio.escritorio.exception;

/**
 * Excepción para errores de validación
 */
public class ValidationException extends BusinessException {
    
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR");
    }
    
    public ValidationException(String field, String message) {
        super(String.format("Error de validación en '%s': %s", field, message), "VALIDATION_ERROR");
    }
}
