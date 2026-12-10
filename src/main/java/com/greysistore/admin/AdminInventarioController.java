package com.greysistore.admin;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.greysistore.inventario.InventarioService;

/** Panel de inventario: stock de cada producto y cuánto comprar si está bajo. */
@Controller
@RequestMapping("/admin/inventario")
public class AdminInventarioController {

    private final InventarioService inventario;

    public AdminInventarioController(InventarioService inventario) {
        this.inventario = inventario;
    }

    @GetMapping
    public String lista(@RequestParam(defaultValue = "false") boolean soloBajos, Model model) {
        List<InventarioService.Fila> filas = inventario.filas();
        model.addAttribute("filas", soloBajos
                ? filas.stream().filter(f -> f.estado() != InventarioService.Estado.OK).toList()
                : filas);
        model.addAttribute("soloBajos", soloBajos);
        model.addAttribute("totalProductos", filas.size());
        model.addAttribute("agotados", filas.stream().filter(f -> f.estado() == InventarioService.Estado.AGOTADO).count());
        model.addAttribute("bajos", filas.stream().filter(f -> f.estado() == InventarioService.Estado.BAJO).count());
        model.addAttribute("unidadesAComprar", filas.stream().mapToInt(InventarioService.Fila::comprar).sum());
        model.addAttribute("seccion", "inventario");
        return "admin-inventario";
    }

    /** Botones − y +: venta o llegada de una unidad. */
    @PostMapping("/{slug}/sumar")
    public String sumar(@PathVariable String slug, @RequestParam int cantidad,
                        @RequestParam(defaultValue = "false") boolean soloBajos) {
        inventario.sumar(slug, Math.max(-1000, Math.min(1000, cantidad)));
        return "redirect:/admin/inventario" + (soloBajos ? "?soloBajos=true" : "");
    }

    /** Guardar stock, mínimo e ideal escritos a mano. */
    @PostMapping("/{slug}")
    public String guardar(@PathVariable String slug, @RequestParam int stock, @RequestParam int minimo,
                          @RequestParam int ideal, @RequestParam(defaultValue = "false") boolean soloBajos) {
        inventario.guardar(slug, Math.min(stock, 100000), Math.min(minimo, 100000), Math.min(ideal, 100000));
        return "redirect:/admin/inventario" + (soloBajos ? "?soloBajos=true" : "");
    }
}
