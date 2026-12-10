package com.greysistore.pedidos;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greysistore.carrito.Carrito;
import com.greysistore.carrito.ItemCarrito;
import com.greysistore.inventario.InventarioService;
import com.greysistore.reservas.HorarioAtencion;

/** Crea pedidos descontando el stock, y los entrega o cancela desde el panel. */
@Service
public class PedidosService {

    /** Resultado de pedir: el pedido creado, o lo que falta en stock. */
    public record Resultado(Pedido pedido, List<InventarioService.Faltante> faltan) {
        public boolean ok() { return pedido != null; }
    }

    private final PedidoRepository repo;
    private final InventarioService inventario;

    public PedidosService(PedidoRepository repo, InventarioService inventario) {
        this.repo = repo;
        this.inventario = inventario;
    }

    @Transactional
    public Resultado crear(Carrito carrito) {
        Map<String, Integer> unidades = new LinkedHashMap<>();
        for (ItemCarrito item : carrito.getItems()) {
            unidades.merge(item.getProducto().slug(), item.getCantidad(), Integer::sum);
        }
        List<InventarioService.Faltante> faltan = inventario.descontar(unidades);
        if (!faltan.isEmpty()) return new Resultado(null, faltan);

        List<LineaPedido> lineas = carrito.getItems().stream()
                .map(i -> new LineaPedido(i.getProducto().slug(), i.getProducto().nombre(),
                        i.getTono() == null ? null : i.getTono().nombre(), i.getCantidad(), i.getSubtotal()))
                .toList();
        Pedido pedido = repo.save(new Pedido(LocalDateTime.now(HorarioAtencion.ZONA), carrito.getTotal(), lineas));
        return new Resultado(pedido, List.of());
    }

    /** Pedidos de los últimos 60 días, los más nuevos primero. */
    @Transactional(readOnly = true)
    public List<Pedido> recientes() {
        return repo.findByCreadoAfterOrderByCreadoDesc(LocalDateTime.now(HorarioAtencion.ZONA).minusDays(60));
    }

    /** Cambia el estado. Cancelar devuelve las unidades al stock (una sola vez). */
    @Transactional
    public void cambiarEstado(long id, EstadoPedido nuevo) {
        repo.findById(id).ifPresent(p -> {
            if (p.getEstado() == EstadoPedido.CANCELADO || p.getEstado() == nuevo) return;
            if (nuevo == EstadoPedido.CANCELADO) {
                p.getLineas().forEach(l -> inventario.sumar(l.getSlug(), l.getCantidad()));
            }
            p.setEstado(nuevo);
        });
    }
}
