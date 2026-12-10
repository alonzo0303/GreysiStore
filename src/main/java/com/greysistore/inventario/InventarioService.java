package com.greysistore.inventario;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greysistore.catalogo.Producto;
import com.greysistore.catalogo.ProductoEntidad;
import com.greysistore.catalogo.ProductoRepository;
import com.greysistore.reservas.HorarioAtencion;

/** Stock de cada producto y cuánto hay que comprar cuando está bajo. */
@Service
public class InventarioService {

    public enum Estado {
        AGOTADO("Agotado"), BAJO("Stock bajo"), OK("Bien");

        private final String texto;
        Estado(String texto) { this.texto = texto; }
        public String getTexto() { return texto; }
    }

    /** Una fila del panel de inventario. */
    public record Fila(long id, Producto producto, int stock, int minimo, int ideal, Estado estado, int comprar) {}

    /** Resultado de intentar descontar varias cosas a la vez. */
    public record Faltante(String nombre, int pedido, int disponible) {}

    private final ProductoRepository repo;

    public InventarioService(ProductoRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Fila> filas() {
        return repo.findByActivoTrueOrderByIdAsc().stream()
                .map(InventarioService::fila)
                .sorted(Comparator.comparing((Fila f) -> f.estado().ordinal())
                        .thenComparing(f -> f.producto().categoria().ordinal()))
                .toList();
    }

    private static Fila fila(ProductoEntidad e) {
        Estado estado = e.getStock() == 0 ? Estado.AGOTADO : e.getStock() <= e.getMinimo() ? Estado.BAJO : Estado.OK;
        int comprar = estado == Estado.OK ? 0 : Math.max(0, e.getIdeal() - e.getStock());
        return new Fila(e.getId(), e.aProducto(), e.getStock(), e.getMinimo(), e.getIdeal(), estado, comprar);
    }

    /** Stock disponible por producto, para la tienda. */
    @Transactional(readOnly = true)
    public Map<String, Integer> stockPorProducto() {
        return repo.findByActivoTrueOrderByIdAsc().stream()
                .collect(Collectors.toMap(ProductoEntidad::getSlug, ProductoEntidad::getStock));
    }

    @Transactional(readOnly = true)
    public int stock(String slug) {
        return repo.findBySlugAndActivoTrue(slug).map(ProductoEntidad::getStock).orElse(0);
    }

    @Transactional
    public void sumar(String slug, int cantidad) {
        repo.findBySlug(slug).ifPresent(e -> e.cambiarStock(e.getStock() + cantidad, e.getMinimo(), e.getIdeal(), ahora()));
    }

    @Transactional
    public void guardar(String slug, int stock, int minimo, int ideal) {
        repo.findBySlug(slug).ifPresent(e -> e.cambiarStock(stock, minimo, ideal, ahora()));
    }

    /**
     * Descuenta todas las unidades o ninguna. Devuelve lo que falta; vacío si se descontó.
     * Sincronizado para que dos pedidos no se lleven la misma última unidad.
     */
    @Transactional
    public synchronized List<Faltante> descontar(Map<String, Integer> unidadesPorSlug) {
        List<Faltante> faltan = unidadesPorSlug.entrySet().stream()
                .map(en -> {
                    var e = repo.findBySlugAndActivoTrue(en.getKey());
                    int hay = e.map(ProductoEntidad::getStock).orElse(0);
                    String nombre = e.map(ProductoEntidad::getNombre).orElse(en.getKey());
                    return hay < en.getValue() ? new Faltante(nombre, en.getValue(), hay) : null;
                })
                .filter(f -> f != null)
                .toList();
        if (!faltan.isEmpty()) return faltan;
        unidadesPorSlug.forEach((slug, unidades) -> sumar(slug, -unidades));
        repo.flush();
        return List.of();
    }

    private static LocalDateTime ahora() {
        return LocalDateTime.now(HorarioAtencion.ZONA);
    }
}
