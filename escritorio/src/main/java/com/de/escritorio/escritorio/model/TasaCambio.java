package com.de.escritorio.escritorio.model;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tasa_cambio")
public class TasaCambio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal valor; // Bolívares por 1 USD

    public TasaCambio() {}
    public TasaCambio(BigDecimal valor) { this.valor = valor; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
}
