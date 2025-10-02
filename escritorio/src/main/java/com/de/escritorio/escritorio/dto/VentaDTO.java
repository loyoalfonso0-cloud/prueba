package com.de.escritorio.escritorio.dto;

import com.de.escritorio.escritorio.model.PaymentMethod;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para transferencia de datos de Venta
 */
public class VentaDTO {
    
    private Long id;
    
    @Valid
    @NotNull(message = "Items son requeridos")
    private List<VentaItemDTO> items;
    
    @DecimalMin(value = "0.01", message = "Total debe ser mayor a 0")
    private BigDecimal totalBs;
    
    @DecimalMin(value = "0.01", message = "Tasa debe ser mayor a 0")
    private BigDecimal tasa;
    
    @NotNull(message = "Método de pago es requerido")
    private PaymentMethod metodoPago;
    
    private BigDecimal recibidoBs;
    private BigDecimal recibidoUsd;
    private LocalDateTime creadoEn;
    
    public VentaDTO() {}
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public List<VentaItemDTO> getItems() { return items; }
    public void setItems(List<VentaItemDTO> items) { this.items = items; }
    
    public BigDecimal getTotalBs() { return totalBs; }
    public void setTotalBs(BigDecimal totalBs) { this.totalBs = totalBs; }
    
    public BigDecimal getTasa() { return tasa; }
    public void setTasa(BigDecimal tasa) { this.tasa = tasa; }
    
    public PaymentMethod getMetodoPago() { return metodoPago; }
    public void setMetodoPago(PaymentMethod metodoPago) { this.metodoPago = metodoPago; }
    
    public BigDecimal getRecibidoBs() { return recibidoBs; }
    public void setRecibidoBs(BigDecimal recibidoBs) { this.recibidoBs = recibidoBs; }
    
    public BigDecimal getRecibidoUsd() { return recibidoUsd; }
    public void setRecibidoUsd(BigDecimal recibidoUsd) { this.recibidoUsd = recibidoUsd; }
    
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
