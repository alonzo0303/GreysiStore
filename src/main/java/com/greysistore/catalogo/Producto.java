package com.greysistore.catalogo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Un producto del catálogo. {@code imagen} es el nombre base de la foto en
 * static/img/productos (se sirven las variantes -500, -960 y -1280).
 */
public record Producto(
        String slug,
        String nombre,
        Categoria categoria,
        BigDecimal precio,
        String resumen,
        String descripcion,
        List<String> detalles,
        List<Tono> tonos,
        String imagen,
        String alt,
        boolean nuevo,
        boolean destacado) implements java.io.Serializable {

    public boolean tieneTonos() {
        return tonos != null && !tonos.isEmpty();
    }

    public Tono tonoPorNombre(String nombre) {
        if (!tieneTonos()) return null;
        return tonos.stream().filter(t -> t.nombre().equals(nombre)).findFirst().orElse(tonos.get(0));
    }
}
