package com.greysistore.pedidos;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Un producto dentro de un pedido, con el precio que tenía al pedirlo. */
@Embeddable
public class LineaPedido {

    @Column(nullable = false, length = 80)
    private String slug;
    @Column(nullable = false, length = 80)
    private String nombre;
    @Column(length = 60)
    private String tono;
    private int cantidad;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    protected LineaPedido() {}

    public LineaPedido(String slug, String nombre, String tono, int cantidad, BigDecimal subtotal) {
        this.slug = slug;
        this.nombre = nombre;
        this.tono = tono;
        this.cantidad = cantidad;
        this.subtotal = subtotal;
    }

    public String getSlug() { return slug; }
    public String getNombre() { return nombre; }
    public String getTono() { return tono; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getSubtotal() { return subtotal; }
}
