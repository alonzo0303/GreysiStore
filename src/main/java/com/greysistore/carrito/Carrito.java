package com.greysistore.carrito;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import com.greysistore.catalogo.Producto;
import com.greysistore.catalogo.Tono;

/** Carrito de compras guardado en la sesión de cada visitante. */
@Component
@SessionScope
public class Carrito implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final int MAXIMO_POR_PRODUCTO = 20;
    public static final BigDecimal ENVIO_GRATIS_DESDE = new BigDecimal("99.00");

    private final Map<String, ItemCarrito> items = new LinkedHashMap<>();

    public void agregar(Producto producto, Tono tono, int cantidad) {
        String clave = ItemCarrito.clave(producto.slug(), tono == null ? null : tono.nombre());
        ItemCarrito item = items.get(clave);
        if (item == null) {
            items.put(clave, new ItemCarrito(producto, tono, limitar(cantidad)));
        } else {
            item.setCantidad(limitar(item.getCantidad() + cantidad));
        }
    }

    public void actualizar(String clave, int cantidad) {
        ItemCarrito item = items.get(clave);
        if (item == null) return;
        if (cantidad <= 0) {
            items.remove(clave);
        } else {
            item.setCantidad(limitar(cantidad));
        }
    }

    /** Unidades de un producto ya en el carrito, sumando todos sus tonos. */
    public int unidadesDe(String slug) {
        return items.values().stream()
                .filter(i -> i.getProducto().slug().equals(slug))
                .mapToInt(ItemCarrito::getCantidad)
                .sum();
    }

    public void quitar(String clave) {
        items.remove(clave);
    }

    public void vaciar() {
        items.clear();
    }

    private static int limitar(int cantidad) {
        return Math.max(1, Math.min(MAXIMO_POR_PRODUCTO, cantidad));
    }

    public List<ItemCarrito> getItems() {
        return new ArrayList<>(items.values());
    }

    public boolean isVacio() {
        return items.isEmpty();
    }

    public int getCantidadTotal() {
        return items.values().stream().mapToInt(ItemCarrito::getCantidad).sum();
    }

    public BigDecimal getTotal() {
        return items.values().stream().map(ItemCarrito::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEnvioGratis() {
        return getTotal().compareTo(ENVIO_GRATIS_DESDE) >= 0;
    }

    public BigDecimal getFaltaParaEnvioGratis() {
        BigDecimal falta = ENVIO_GRATIS_DESDE.subtract(getTotal());
        return falta.signum() > 0 ? falta : BigDecimal.ZERO;
    }

    /** Enlace de WhatsApp con el pedido ya escrito, listo para enviar a la tienda. */
    public String enlaceWhatsApp(String numero, Long numeroPedido) {
        StringBuilder texto = new StringBuilder("Hola GreysiStore, quiero hacer este pedido");
        if (numeroPedido != null) texto.append(" (N° ").append(numeroPedido).append(")");
        texto.append(":\n\n");
        for (ItemCarrito item : items.values()) {
            texto.append("• ").append(item.getCantidad()).append(" x ").append(item.getProducto().nombre());
            if (item.getTono() != null) texto.append(" (tono ").append(item.getTono().nombre()).append(")");
            texto.append(" — S/ ").append(formato(item.getSubtotal())).append("\n");
        }
        texto.append("\nTotal: S/ ").append(formato(getTotal()));
        texto.append(isEnvioGratis() ? " (envío gratis)" : " + envío");
        texto.append("\n\nMi nombre y distrito de entrega: ");
        return "https://wa.me/" + numero + "?text=" + URLEncoder.encode(texto.toString(), StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String formato(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
