package com.greysistore.catalogo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Un producto del catálogo, listo para mostrar. {@code imagen} es el nombre base de
 * una foto incluida en static/img/productos (variantes -500, -960 y -1280), o
 * "subida:archivo.jpg" para una foto subida desde el panel.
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

    public static final String PREFIJO_SUBIDA = "subida:";

    /** URL de la foto con el ancho más cercano disponible (500, 960 o 1280). */
    public String foto(int ancho) {
        if (imagen == null || imagen.isBlank()) return "/img/favicon.svg";
        if (imagen.startsWith(PREFIJO_SUBIDA)) return "/subidas/" + imagen.substring(PREFIJO_SUBIDA.length());
        return "/img/productos/" + imagen + "-" + ancho + ".webp";
    }

    public boolean isFotoSubida() {
        return imagen != null && imagen.startsWith(PREFIJO_SUBIDA);
    }

    public boolean tieneTonos() {
        return tonos != null && !tonos.isEmpty();
    }

    public Tono tonoPorNombre(String nombre) {
        if (!tieneTonos()) return null;
        return tonos.stream().filter(t -> t.nombre().equals(nombre)).findFirst().orElse(tonos.get(0));
    }
}
