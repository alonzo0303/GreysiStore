package com.greysistore.web;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Datos de contacto de la tienda, configurables en application.properties. */
@ConfigurationProperties(prefix = "tienda")
public record TiendaProperties(String whatsapp, String instagram) {

    public String enlaceWhatsApp(String mensaje) {
        return "https://wa.me/" + whatsapp + "?text="
                + java.net.URLEncoder.encode(mensaje, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
    }
}
