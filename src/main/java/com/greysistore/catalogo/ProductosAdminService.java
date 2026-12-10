package com.greysistore.catalogo;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.greysistore.reservas.HorarioAtencion;

/** Alta, edición y retiro de productos desde el panel. */
@Service
public class ProductosAdminService {

    private final ProductoRepository repo;
    private final FotosService fotos;

    public ProductosAdminService(ProductoRepository repo, FotosService fotos) {
        this.repo = repo;
        this.fotos = fotos;
    }

    @Transactional(readOnly = true)
    public Optional<ProductoEntidad> buscar(long id) {
        return repo.findById(id).filter(ProductoEntidad::isActivo);
    }

    /** Crea un producto nuevo con su foto y su stock inicial. */
    @Transactional
    public ProductoEntidad crear(ProductoForm f, MultipartFile foto) throws FotosService.FotoInvalidaException {
        String slug = slugLibre(FotosService.slugDe(f.getNombre()));
        String imagen = fotos.guardar(foto, slug);
        ProductoEntidad e = new ProductoEntidad(slug, ahora());
        aplicar(e, f);
        e.setImagen(imagen);
        e.cambiarStock(f.getStock(), f.getMinimo(), f.getIdeal(), ahora());
        return repo.save(e);
    }

    /** Guarda los cambios; si viene una foto nueva, reemplaza la anterior. */
    @Transactional
    public void editar(long id, ProductoForm f, MultipartFile foto) throws FotosService.FotoInvalidaException {
        ProductoEntidad e = repo.findById(id).orElseThrow();
        if (foto != null && !foto.isEmpty()) {
            String anterior = e.getImagen();
            e.setImagen(fotos.guardar(foto, e.getSlug()));
            fotos.borrar(anterior);
        }
        aplicar(e, f);
        e.cambiarStock(f.getStock(), f.getMinimo(), f.getIdeal(), ahora());
    }

    /** Saca el producto de la tienda. Queda guardado para los pedidos anteriores. */
    @Transactional
    public void sacar(long id) {
        repo.findById(id).ifPresent(e -> e.setActivo(false));
    }

    private static void aplicar(ProductoEntidad e, ProductoForm f) {
        e.editar(f.getNombre().trim(), f.getCategoria(), f.getPrecio(), f.getResumen().trim(),
                f.getDescripcion().trim(), f.getDetalles(), f.getTonos(), f.getNombre().trim(),
                f.isNuevo(), f.isDestacado(), ahora());
    }

    private String slugLibre(String base) {
        String slug = base;
        for (int n = 2; repo.existsBySlug(slug); n++) slug = base + "-" + n;
        return slug;
    }

    private static LocalDateTime ahora() {
        return LocalDateTime.now(HorarioAtencion.ZONA);
    }

    /** Valores del formulario a partir de un producto guardado. */
    public static ProductoForm formDe(ProductoEntidad e) {
        ProductoForm f = new ProductoForm();
        f.setNombre(e.getNombre());
        f.setCategoria(e.getCategoria());
        f.setPrecio(e.getPrecio());
        f.setResumen(e.getResumen());
        f.setDescripcion(e.getDescripcion());
        f.setDetalles(e.getDetalles());
        f.setTonos(e.getTonos());
        f.setNuevo(e.isNuevo());
        f.setDestacado(e.isDestacado());
        f.setStock(e.getStock());
        f.setMinimo(e.getMinimo());
        f.setIdeal(e.getIdeal());
        return f;
    }

}
