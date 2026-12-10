package com.greysistore.web;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.greysistore.carrito.Carrito;
import com.greysistore.catalogo.CatalogoService;
import com.greysistore.catalogo.Producto;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final Carrito carrito;
    private final CatalogoService catalogo;
    private final TiendaProperties tienda;

    public CarritoController(Carrito carrito, CatalogoService catalogo, TiendaProperties tienda) {
        this.carrito = carrito;
        this.catalogo = catalogo;
        this.tienda = tienda;
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("carrito", carrito);
        model.addAttribute("pedidoWhatsApp", carrito.isVacio() ? null : carrito.enlaceWhatsApp(tienda.whatsapp()));
        return "carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam String slug,
                          @RequestParam(required = false) String tono,
                          @RequestParam(defaultValue = "1") int cantidad,
                          @RequestParam(defaultValue = "/carrito") String volver,
                          RedirectAttributes redirect) {
        Producto producto = catalogo.buscar(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        carrito.agregar(producto, producto.tonoPorNombre(tono), cantidad);
        redirect.addFlashAttribute("agregado", producto.nombre());
        return "redirect:" + destinoSeguro(volver);
    }

    /** Igual que agregar, pero responde JSON para que la página no se recargue. */
    @PostMapping(value = "/agregar", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Object> agregarSinRecargar(@RequestParam String slug,
                                                  @RequestParam(required = false) String tono,
                                                  @RequestParam(defaultValue = "1") int cantidad) {
        Producto producto = catalogo.buscar(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        carrito.agregar(producto, producto.tonoPorNombre(tono), cantidad);
        return Map.of("producto", producto.nombre(), "cantidadCarrito", carrito.getCantidadTotal());
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam String clave, @RequestParam int cantidad) {
        carrito.actualizar(clave, cantidad);
        return "redirect:/carrito";
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam String clave) {
        carrito.quitar(clave);
        return "redirect:/carrito";
    }

    @PostMapping("/vaciar")
    public String vaciar() {
        carrito.vaciar();
        return "redirect:/carrito";
    }

    /** Solo se permite volver a una ruta interna de la tienda. */
    private static String destinoSeguro(String volver) {
        if (volver == null || !volver.startsWith("/") || volver.startsWith("//") || volver.contains("\\")) return "/carrito";
        return volver;
    }
}
