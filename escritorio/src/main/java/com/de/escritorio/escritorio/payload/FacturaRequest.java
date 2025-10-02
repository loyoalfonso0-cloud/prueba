package com.de.escritorio.escritorio.payload;

import com.de.escritorio.escritorio.model.PaymentMethod;
import java.util.List;

public class FacturaRequest {
    public static class Item {
        private String nombre;
        private double precio;
        private int cantidad;
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public double getPrecio() { return precio; }
        public void setPrecio(double precio) { this.precio = precio; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    }

    private List<Item> items;
    private double totalBs;
    private double tasa;
    private PaymentMethod metodoPago;
    private double recibidoBs;
    private double recibidoUsd;

    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }
    public double getTotalBs() { return totalBs; }
    public void setTotalBs(double totalBs) { this.totalBs = totalBs; }
    public double getTasa() { return tasa; }
    public void setTasa(double tasa) { this.tasa = tasa; }
    public PaymentMethod getMetodoPago() { return metodoPago; }
    public void setMetodoPago(PaymentMethod metodoPago) { this.metodoPago = metodoPago; }
    public double getRecibidoBs() { return recibidoBs; }
    public void setRecibidoBs(double recibidoBs) { this.recibidoBs = recibidoBs; }
    public double getRecibidoUsd() { return recibidoUsd; }
    public void setRecibidoUsd(double recibidoUsd) { this.recibidoUsd = recibidoUsd; }
}
