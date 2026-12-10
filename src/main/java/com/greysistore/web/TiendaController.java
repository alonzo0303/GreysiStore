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
import com.greysistore.inventario.InventarioService;
import com.greysistore.reservas.HorarioAtencion;
import com.greysistore.reservas.ServiciosService;

@Controller
public class TiendaController {

    private final CatalogoService catalogo;
    private final TiendaProperties tienda;
    private final ServiciosService servicios;
    private final HorarioAtencion horario;
    private final InventarioService inventario;

    public TiendaController(CatalogoService catalogo, TiendaProperties tienda,
                            ServiciosService servicios, HorarioAtencion horario, InventarioService inventario) {
        this.inventario = inventario;
        this.catalogo = catalogo;
        this.tienda = tienda;
        this.servicios = servicios;
        this.horario = horario;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("destacados", catalogo.destacados());
        model.addAttribute("catalogo", catalogo);
        model.addAttribute("serviciosPorTipo", servicios.porTipo());
        model.addAttribute("tablaHorario", horario.tabla());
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
        model.addAttribute("maxCantidad", Math.max(1, Math.min(20, inventario.stock(producto.slug()))));
        model.addAttribute("consultaWhatsApp",
                tienda.enlaceWhatsApp("Hola GreysiStore, quiero consultar por: " + producto.nombre()));
        return "producto";
    }
}
