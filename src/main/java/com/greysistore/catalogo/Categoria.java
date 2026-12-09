package com.greysistore.catalogo;

import java.util.Arrays;
import java.util.Optional;

/** Las líneas de producto de la tienda. El slug es el que aparece en la URL. */
public enum Categoria {

    LABIALES("labiales", "Labiales", "Mates, cremosos y con brillo, en tonos que duran todo el día."),
    BASES("bases", "Bases y rostro", "Bases, esponjas y borlas para una piel pareja."),
    SOMBRAS("sombras", "Sombras y ojos", "Paletas, máscaras y delineadores para cada mirada."),
    SKINCARE("skincare", "Skincare", "Hidratación y cuidado antes y después del maquillaje."),
    ACCESORIOS("accesorios", "Accesorios", "Pinceles, esponjas y esmaltes para completar tu kit.");

    private final String slug;
    private final String nombre;
    private final String descripcion;

    Categoria(String slug, String nombre, String descripcion) {
        this.slug = slug;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public String getSlug() { return slug; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }

    public static Optional<Categoria> desdeSlug(String slug) {
        if (slug == null || slug.isBlank()) return Optional.empty();
        return Arrays.stream(values()).filter(c -> c.slug.equalsIgnoreCase(slug)).findFirst();
    }
}
