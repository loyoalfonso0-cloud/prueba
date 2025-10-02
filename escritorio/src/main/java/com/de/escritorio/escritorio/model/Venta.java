package com.de.escritorio.escritorio.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
public class Venta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ElementCollection
    @CollectionTable(name = "venta_items", joinColumns = @JoinColumn(name = "venta_id"))
    private List<VentaItem> items = new ArrayList<>();

    private BigDecimal totalBs;
    private BigDecimal tasa;

    @Enumerated(EnumType.STRING)
    private PaymentMethod metodoPago;

    private BigDecimal recibidoBs;
    private BigDecimal recibidoUsd;

    private LocalDateTime creadoEn = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public List<VentaItem> getItems() { return items; }
    public void setItems(List<VentaItem> items) { this.items = items; }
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
