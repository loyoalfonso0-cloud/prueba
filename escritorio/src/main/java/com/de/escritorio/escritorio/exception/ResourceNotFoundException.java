package com.de.escritorio.escritorio.exception;

/**
 * Excepción para recursos no encontrados
 */
public class ResourceNotFoundException extends BusinessException {
    
    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND");
    }
    
    public ResourceNotFoundException(String resource, Long id) {
        super(String.format("%s con ID %d no encontrado", resource, id), "RESOURCE_NOT_FOUND");
    }
    
    public ResourceNotFoundException(String resource, String identifier) {
        super(String.format("%s '%s' no encontrado", resource, identifier), "RESOURCE_NOT_FOUND");
    }
}
