package com.de.escritorio.escritorio.model;

import javax.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class VentaItem {
    private String nombre;
    private BigDecimal precio; // en Bs
    private Integer cantidad;

    public VentaItem() {}

    public VentaItem(String nombre, BigDecimal precio, Integer cantidad) {
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
