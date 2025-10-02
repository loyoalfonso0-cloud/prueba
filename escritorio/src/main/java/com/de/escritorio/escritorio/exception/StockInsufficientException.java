package com.de.escritorio.escritorio.exception;

/**
 * Excepción para stock insuficiente
 */
public class StockInsufficientException extends BusinessException {
    
    private final String producto;
    private final int disponible;
    private final int solicitado;
    
    public StockInsufficientException(String producto, int disponible, int solicitado) {
        super(String.format("Stock insuficiente para '%s'. Disponible: %d, Solicitado: %d", 
                producto, disponible, solicitado), "STOCK_INSUFFICIENT");
        this.producto = producto;
        this.disponible = disponible;
        this.solicitado = solicitado;
    }
    
    public String getProducto() {
        return producto;
    }
    
    public int getDisponible() {
        return disponible;
    }
    
    public int getSolicitado() {
        return solicitado;
    }
}
