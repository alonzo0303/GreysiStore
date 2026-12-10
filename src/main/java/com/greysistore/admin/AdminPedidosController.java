package com.greysistore.admin;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.greysistore.pedidos.EstadoPedido;
import com.greysistore.pedidos.Pedido;
import com.greysistore.pedidos.PedidosService;

/** Panel de pedidos: marcar entregado o cancelar (cancelar devuelve el stock). */
@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidosController {

    private final PedidosService pedidos;

    public AdminPedidosController(PedidosService pedidos) {
        this.pedidos = pedidos;
    }

    @GetMapping
    public String lista(Model model) {
        List<Pedido> lista = pedidos.recientes();
        model.addAttribute("pedidos", lista);
        model.addAttribute("pendientes", lista.stream().filter(p -> p.getEstado() == EstadoPedido.PENDIENTE).count());
        model.addAttribute("seccion", "pedidos");
        return "admin-pedidos";
    }

    @PostMapping("/{id}/estado")
    public String estado(@PathVariable long id, @RequestParam EstadoPedido estado) {
        pedidos.cambiarEstado(id, estado);
        return "redirect:/admin/pedidos";
    }
}
