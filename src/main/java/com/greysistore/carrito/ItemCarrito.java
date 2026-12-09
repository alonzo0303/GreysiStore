package com.greysistore.carrito;

import java.math.BigDecimal;

import com.greysistore.catalogo.Producto;
import com.greysistore.catalogo.Tono;

/** Una línea del carrito: un producto, en un tono, con su cantidad. */
public class ItemCarrito implements java.io.Serializable {

    private final Producto producto;
    private final Tono tono;
    private int cantidad;

    public ItemCarrito(Producto producto, Tono tono, int cantidad) {
        this.producto = producto;
        this.tono = tono;
        this.cantidad = cantidad;
    }

    public String getClave() {
        return clave(producto.slug(), tono == null ? null : tono.nombre());
    }

    static String clave(String slug, String tono) {
        return tono == null || tono.isBlank() ? slug : slug + "::" + tono;
    }

    public Producto getProducto() { return producto; }
    public Tono getTono() { return tono; }
    public int getCantidad() { return cantidad; }

    void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public BigDecimal getSubtotal() {
        return producto.precio().multiply(BigDecimal.valueOf(cantidad));
    }
}
