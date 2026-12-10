package com.greysistore.catalogo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Producto guardado en la base de datos, con su stock. Un producto "sacado" de la
 * tienda queda con {@code activo = false} para no romper pedidos anteriores.
 */
@Entity
@Table(name = "productos")
public class ProductoEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false, length = 160)
    private String resumen;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    /** Un detalle por línea. */
    @Column(length = 2000)
    private String detalles;

    /** Un tono por línea: "Nombre|#rrggbb". */
    @Column(length = 1000)
    private String tonos;

    @Column(length = 200)
    private String imagen;

    @Column(length = 160)
    private String alt;

    private boolean nuevo;
    private boolean destacado;
    private boolean activo = true;

    private int stock;
    private int minimo;
    private int ideal;

    @Column(nullable = false)
    private LocalDateTime actualizado;

    protected ProductoEntidad() {}

    public ProductoEntidad(String slug, LocalDateTime ahora) {
        this.slug = slug;
        this.actualizado = ahora;
    }

    /** Copia los datos de un producto (al sembrar el catálogo inicial). */
    public static ProductoEntidad desde(Producto p, int stock, int minimo, int ideal, LocalDateTime ahora) {
        ProductoEntidad e = new ProductoEntidad(p.slug(), ahora);
        e.nombre = p.nombre();
        e.categoria = p.categoria();
        e.precio = p.precio();
        e.resumen = p.resumen();
        e.descripcion = p.descripcion();
        e.detalles = String.join("\n", p.detalles());
        e.tonos = String.join("\n", p.tonos().stream().map(t -> t.nombre() + "|" + t.hex()).toList());
        e.imagen = p.imagen();
        e.alt = p.alt();
        e.nuevo = p.nuevo();
        e.destacado = p.destacado();
        e.stock = stock;
        e.minimo = minimo;
        e.ideal = ideal;
        return e;
    }

    public Producto aProducto() {
        return new Producto(slug, nombre, categoria, precio, resumen, descripcion, lineas(detalles),
                lineas(tonos).stream().map(ProductoEntidad::tono).filter(t -> t != null).toList(),
                imagen, alt == null || alt.isBlank() ? nombre : alt, nuevo, destacado);
    }

    private static List<String> lineas(String texto) {
        if (texto == null || texto.isBlank()) return List.of();
        return Arrays.stream(texto.split("\\R")).map(String::trim).filter(l -> !l.isEmpty()).toList();
    }

    private static Tono tono(String linea) {
        String[] partes = linea.split("\\|", 2);
        String nombre = partes[0].trim();
        String hex = partes.length > 1 ? partes[1].trim() : "#cccccc";
        if (nombre.isEmpty() || !hex.matches("#[0-9a-fA-F]{6}")) return null;
        return new Tono(nombre, hex);
    }

    public void editar(String nombre, Categoria categoria, BigDecimal precio, String resumen, String descripcion,
                       String detalles, String tonos, String alt, boolean nuevo, boolean destacado, LocalDateTime ahora) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.resumen = resumen;
        this.descripcion = descripcion;
        this.detalles = detalles;
        this.tonos = tonos;
        this.alt = alt;
        this.nuevo = nuevo;
        this.destacado = destacado;
        this.actualizado = ahora;
    }

    public void cambiarStock(int stock, int minimo, int ideal, LocalDateTime ahora) {
        this.stock = Math.max(0, stock);
        this.minimo = Math.max(0, minimo);
        this.ideal = Math.max(this.minimo, ideal);
        this.actualizado = ahora;
    }

    public void setImagen(String imagen) { this.imagen = imagen; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getNombre() { return nombre; }
    public Categoria getCategoria() { return categoria; }
    public BigDecimal getPrecio() { return precio; }
    public String getResumen() { return resumen; }
    public String getDescripcion() { return descripcion; }
    public String getDetalles() { return detalles; }
    public String getTonos() { return tonos; }
    public String getImagen() { return imagen; }
    public String getAlt() { return alt; }
    public boolean isNuevo() { return nuevo; }
    public boolean isDestacado() { return destacado; }
    public boolean isActivo() { return activo; }
    public int getStock() { return stock; }
    public int getMinimo() { return minimo; }
    public int getIdeal() { return ideal; }
}
