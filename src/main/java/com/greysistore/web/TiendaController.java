package com.greysistore.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.greysistore.catalogo.CatalogoService;
import com.greysistore.catalogo.Categoria;
import com.greysistore.catalogo.Producto;

@Controller
public class TiendaController {

    private final CatalogoService catalogo;
    private final TiendaProperties tienda;

    public TiendaController(CatalogoService catalogo, TiendaProperties tienda) {
        this.catalogo = catalogo;
        this.tienda = tienda;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("destacados", catalogo.destacados());
        model.addAttribute("catalogo", catalogo);
        return "inicio";
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(name = "categoria", required = false) String slug, Model model) {
        Categoria activa = Categoria.desdeSlug(slug).orElse(null);
        model.addAttribute("activa", activa);
        model.addAttribute("productos", activa == null ? catalogo.todos() : catalogo.porCategoria(activa));
        return "catalogo";
    }

    @GetMapping("/producto/{slug}")
    public String producto(@PathVariable String slug, Model model) {
        Producto producto = catalogo.buscar(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        model.addAttribute("producto", producto);
        model.addAttribute("relacionados", catalogo.relacionados(producto, 3));
        model.addAttribute("consultaWhatsApp",
                tienda.enlaceWhatsApp("Hola GreysiStore, quiero consultar por: " + producto.nombre()));
        return "producto";
    }
}
