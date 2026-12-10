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
import com.greysistore.inventario.InventarioService;
import com.greysistore.pedidos.PedidosService;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final Carrito carrito;
    private final CatalogoService catalogo;
    private final TiendaProperties tienda;
    private final InventarioService inventario;
    private final PedidosService pedidos;

    public CarritoController(Carrito carrito, CatalogoService catalogo, TiendaProperties tienda,
                             InventarioService inventario, PedidosService pedidos) {
        this.pedidos = pedidos;
        this.carrito = carrito;
        this.catalogo = catalogo;
        this.tienda = tienda;
        this.inventario = inventario;
    }

    /** Cuántas unidades más se pueden agregar sin pasar el stock. */
    private int disponible(Producto producto) {
        return Math.max(0, inventario.stock(producto.slug()) - carrito.unidadesDe(producto.slug()));
    }

    private static String sinStock(Producto producto, int disponible) {
        return disponible == 0
                ? "No queda más stock de " + producto.nombre() + "."
                : "Solo quedan " + disponible + " unidades más de " + producto.nombre() + ".";
    }

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("carrito", carrito);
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
        int disponible = disponible(producto);
        if (cantidad > disponible) {
            redirect.addFlashAttribute("sinStock", sinStock(producto, disponible));
            return "redirect:" + destinoSeguro(volver);
        }
        carrito.agregar(producto, producto.tonoPorNombre(tono), cantidad);
        redirect.addFlashAttribute("agregado", producto.nombre());
        return "redirect:" + destinoSeguro(volver);
    }

    /** Igual que agregar, pero responde JSON para que la página no se recargue. */
    @PostMapping(value = "/agregar", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> agregarSinRecargar(@RequestParam String slug,
                                                                  @RequestParam(required = false) String tono,
                                                                  @RequestParam(defaultValue = "1") int cantidad) {
        Producto producto = catalogo.buscar(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        int disponible = disponible(producto);
        if (cantidad > disponible) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "error", sinStock(producto, disponible), "cantidadCarrito", carrito.getCantidadTotal()));
        }
        carrito.agregar(producto, producto.tonoPorNombre(tono), cantidad);
        return ResponseEntity.ok(Map.of("producto", producto.nombre(), "cantidadCarrito", carrito.getCantidadTotal()));
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam String clave, @RequestParam int cantidad, RedirectAttributes redirect) {
        int nueva = cantidad;
        var item = carrito.getItems().stream().filter(i -> i.getClave().equals(clave)).findFirst();
        if (nueva > 0 && item.isPresent()) {
            Producto producto = item.get().getProducto();
            // stock menos lo que ya hay en el carrito de este producto en otros tonos
            int maximo = inventario.stock(producto.slug()) - (carrito.unidadesDe(producto.slug()) - item.get().getCantidad());
            if (nueva > maximo) {
                redirect.addFlashAttribute("sinStock", sinStock(producto, Math.max(0, maximo)));
                nueva = Math.max(0, maximo);
            }
        }
        carrito.actualizar(clave, nueva);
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

    /**
     * Separa el stock del pedido y lleva a la página que lo envía por WhatsApp.
     * Si algo ya no tiene stock, vuelve al carrito con el aviso y no descuenta nada.
     */
    @PostMapping("/pedir")
    public String pedir(RedirectAttributes redirect) {
        if (carrito.isVacio()) return "redirect:/carrito";
        PedidosService.Resultado r = pedidos.crear(carrito);
        if (!r.ok()) {
            var f = r.faltan().get(0);
            redirect.addFlashAttribute("sinStock", f.disponible() == 0
                    ? "Se acabó " + f.nombre() + ". Quítalo del carrito para seguir."
                    : "Solo quedan " + f.disponible() + " de " + f.nombre() + ". Baja la cantidad para seguir.");
            return "redirect:/carrito";
        }
        redirect.addFlashAttribute("pedido", r.pedido());
        redirect.addFlashAttribute("enlace", carrito.enlaceWhatsApp(tienda.whatsapp(), r.pedido().getId()));
        carrito.vaciar();
        return "redirect:/carrito/enviar";
    }

    @GetMapping("/enviar")
    public String enviar(org.springframework.ui.Model model) {
        if (!model.containsAttribute("pedido")) return "redirect:/carrito";
        return "pedido-enviar";
    }
}
