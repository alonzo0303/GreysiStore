package com.greysistore.web;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.greysistore.carrito.Carrito;
import com.greysistore.catalogo.Categoria;
import com.greysistore.inventario.InventarioService;

/** Lo que necesitan todas las páginas: categorías del menú, carrito y contacto. */
@ControllerAdvice
public class DatosGlobales {

    private final Carrito carrito;
    private final TiendaProperties tienda;
    private final InventarioService inventario;

    public DatosGlobales(Carrito carrito, TiendaProperties tienda, InventarioService inventario) {
        this.carrito = carrito;
        this.tienda = tienda;
        this.inventario = inventario;
    }

    /** Unidades disponibles por producto, para marcar agotados en la tienda. */
    @ModelAttribute("stock")
    public java.util.Map<String, Integer> stock() {
        return inventario.stockPorProducto();
    }

    @ModelAttribute("categorias")
    public Categoria[] categorias() {
        return Categoria.values();
    }

    @ModelAttribute("cantidadCarrito")
    public int cantidadCarrito() {
        return carrito.getCantidadTotal();
    }

    @ModelAttribute("whatsappContacto")
    public String whatsappContacto() {
        return tienda.enlaceWhatsApp("Hola GreysiStore, tengo una consulta sobre un producto.");
    }

    /** Ruta de la página actual, para volver a ella después de agregar al carrito. */
    @ModelAttribute("rutaActual")
    public String rutaActual(HttpServletRequest request) {
        String query = request.getQueryString();
        return request.getRequestURI() + (query == null ? "" : "?" + query);
    }

    @ModelAttribute("instagram")
    public String instagram() {
        return tienda.instagram();
    }
}
