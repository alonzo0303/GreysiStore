package com.greysistore.reservas;

import java.math.BigDecimal;

/**
 * Un servicio que se puede reservar. {@code desde} indica que el precio puede
 * subir según el largo del cabello o el diseño elegido.
 */
public record Servicio(
        String slug,
        String nombre,
        TipoServicio tipo,
        int duracionMinutos,
        BigDecimal precio,
        boolean desde,
        String descripcion) {

    public String getDuracionTexto() {
        int h = duracionMinutos / 60;
        int m = duracionMinutos % 60;
        if (h == 0) return m + " min";
        return m == 0 ? h + " h" : h + " h " + m + " min";
    }
}
