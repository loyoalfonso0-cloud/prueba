package com.de.escritorio.escritorio.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Servicio de auditoría para logging de operaciones críticas
 */
@Service
public class AuditService {

    private static final Logger auditLogger = LoggerFactory.getLogger("AUDIT");
    private static final Logger securityLogger = LoggerFactory.getLogger("SECURITY");
    private static final Logger businessLogger = LoggerFactory.getLogger("BUSINESS");
    
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Registra operaciones de auditoría general
     */
    public void logAudit(String operation, String entity, Long entityId, String details) {
        String message = String.format("[AUDIT] %s | %s | Entity: %s (ID: %d) | Details: %s", 
                LocalDateTime.now().format(formatter), operation, entity, entityId, details);
        auditLogger.info(message);
    }

    /**
     * Registra operaciones de seguridad
     */
    public void logSecurity(String operation, String username, String details) {
        String message = String.format("[SECURITY] %s | %s | User: %s | Details: %s", 
                LocalDateTime.now().format(formatter), operation, username, details);
        securityLogger.warn(message);
    }

    /**
     * Registra operaciones de negocio críticas
     */
    public void logBusiness(String operation, String details, Object data) {
        String message = String.format("[BUSINESS] %s | %s | Details: %s | Data: %s", 
                LocalDateTime.now().format(formatter), operation, details, data);
        businessLogger.info(message);
    }

    /**
     * Registra errores de negocio
     */
    public void logBusinessError(String operation, String error, Throwable throwable) {
        String message = String.format("[BUSINESS_ERROR] %s | %s | Error: %s", 
                LocalDateTime.now().format(formatter), operation, error);
        businessLogger.error(message, throwable);
    }

    /**
     * Registra operaciones de venta
     */
    public void logVenta(String operation, Long ventaId, String details) {
        logAudit(operation, "Venta", ventaId, details);
    }

    /**
     * Registra operaciones de usuario
     */
    public void logUsuario(String operation, Long usuarioId, String details) {
        logAudit(operation, "Usuario", usuarioId, details);
    }

    /**
     * Registra operaciones de medicamento
     */
    public void logMedicamento(String operation, Long medicamentoId, String details) {
        logAudit(operation, "Medicamento", medicamentoId, details);
    }

    /**
     * Registra cambios de stock
     */
    public void logStockChange(String medicamento, int cantidadAnterior, int cantidadNueva, String motivo) {
        String details = String.format("Stock change: %s | From: %d | To: %d | Reason: %s", 
                medicamento, cantidadAnterior, cantidadNueva, motivo);
        logBusiness("STOCK_CHANGE", details, null);
    }

    /**
     * Registra intentos de acceso fallidos
     */
    public void logFailedAccess(String username, String ip, String reason) {
        String details = String.format("Failed access attempt | IP: %s | Reason: %s", ip, reason);
        logSecurity("FAILED_ACCESS", username, details);
    }

    /**
     * Registra operaciones de autenticación
     */
    public void logAuthentication(String username, boolean success, String details) {
        String operation = success ? "LOGIN_SUCCESS" : "LOGIN_FAILED";
        logSecurity(operation, username, details);
    }
}

