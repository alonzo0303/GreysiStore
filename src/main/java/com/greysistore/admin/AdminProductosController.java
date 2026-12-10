package com.greysistore.admin;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.greysistore.catalogo.Categoria;
import com.greysistore.catalogo.FotosService;
import com.greysistore.catalogo.ProductoEntidad;
import com.greysistore.catalogo.ProductoForm;
import com.greysistore.catalogo.ProductosAdminService;

import jakarta.validation.Valid;

/** Panel: agregar productos nuevos con foto, editarlos o sacarlos de la tienda. */
@Controller
@RequestMapping("/admin/productos")
public class AdminProductosController {

    private final ProductosAdminService productos;

    public AdminProductosController(ProductosAdminService productos) {
        this.productos = productos;
    }

    @ModelAttribute
    public void comunes(Model model) {
        model.addAttribute("seccion", "inventario");
        model.addAttribute("categoriasProducto", Categoria.values());
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ProductoForm());
        return "admin-producto";
    }

    @PostMapping("/nuevo")
    public String crear(@Valid @ModelAttribute("form") ProductoForm form, BindingResult errores,
                        @RequestParam(required = false) MultipartFile foto, Model model, RedirectAttributes redirect) {
        if (foto == null || foto.isEmpty()) model.addAttribute("errorFoto", "Sube una foto del producto.");
        if (errores.hasErrors() || model.containsAttribute("errorFoto")) return "admin-producto";
        try {
            ProductoEntidad e = productos.crear(form, foto);
            redirect.addFlashAttribute("mensaje", "Se agregó " + e.getNombre() + " a la tienda.");
            return "redirect:/admin/inventario";
        } catch (FotosService.FotoInvalidaException ex) {
            model.addAttribute("errorFoto", ex.getMessage());
            return "admin-producto";
        }
    }

    @GetMapping("/{id}")
    public String editar(@PathVariable long id, Model model) {
        ProductoEntidad e = buscar(id);
        model.addAttribute("form", ProductosAdminService.formDe(e));
        model.addAttribute("producto", e.aProducto());
        model.addAttribute("productoId", id);
        return "admin-producto";
    }

    @PostMapping("/{id}")
    public String guardar(@PathVariable long id, @Valid @ModelAttribute("form") ProductoForm form, BindingResult errores,
                          @RequestParam(required = false) MultipartFile foto, Model model, RedirectAttributes redirect) {
        ProductoEntidad e = buscar(id);
        model.addAttribute("producto", e.aProducto());
        model.addAttribute("productoId", id);
        if (errores.hasErrors()) return "admin-producto";
        try {
            productos.editar(id, form, foto);
            redirect.addFlashAttribute("mensaje", "Se guardaron los cambios de " + form.getNombre() + ".");
            return "redirect:/admin/inventario";
        } catch (FotosService.FotoInvalidaException ex) {
            model.addAttribute("errorFoto", ex.getMessage());
            return "admin-producto";
        }
    }

    @PostMapping("/{id}/sacar")
    public String sacar(@PathVariable long id, RedirectAttributes redirect) {
        ProductoEntidad e = buscar(id);
        productos.sacar(id);
        redirect.addFlashAttribute("mensaje", "Se sacó " + e.getNombre() + " de la tienda.");
        return "redirect:/admin/inventario";
    }

    private ProductoEntidad buscar(long id) {
        return productos.buscar(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
