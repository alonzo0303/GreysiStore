package com.greysistore.reservas;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

/** Lista de servicios del salón. Precios y duraciones se cambian aquí. */
@Service
public class ServiciosService {

    private final List<Servicio> servicios = List.of(
            new Servicio("manicure-clasica", "Manicure clásica", TipoServicio.UNAS, 45, soles("25"), false,
                    "Limado, cutícula, hidratación y esmaltado tradicional."),
            new Servicio("unas-gel", "Uñas en gel (semipermanente)", TipoServicio.UNAS, 60, soles("45"), false,
                    "Esmaltado en gel que dura de 2 a 3 semanas sin descascararse."),
            new Servicio("unas-acrilicas", "Uñas acrílicas esculpidas", TipoServicio.UNAS, 120, soles("90"), true,
                    "Extensión con acrílico, forma a elección: almendra, cuadrada o stiletto."),
            new Servicio("nail-art", "Diseño y nail art", TipoServicio.UNAS, 30, soles("10"), true,
                    "Francesa, piedras, glitter o dibujos sobre tu esmaltado."),
            new Servicio("pedicure-spa", "Pedicure spa", TipoServicio.UNAS, 60, soles("40"), false,
                    "Exfoliación, hidratación de pies y esmaltado."),
            new Servicio("laceado-plancha", "Laceado con plancha", TipoServicio.CABELLO, 60, soles("40"), true,
                    "Lavado, secado con brushing y planchado. Dura hasta el próximo lavado."),
            new Servicio("laceado-keratina", "Laceado con keratina", TipoServicio.CABELLO, 180, soles("180"), true,
                    "Alisado de larga duración que reduce el frizz por 3 a 4 meses. Precio según largo."),
            new Servicio("ondas-peinado", "Ondas o peinado para evento", TipoServicio.CABELLO, 60, soles("50"), false,
                    "Ondas sueltas, recogido o semirecogido para fiestas y matrimonios."),
            new Servicio("maquillaje-social", "Maquillaje social", TipoServicio.ROSTRO, 60, soles("80"), false,
                    "Maquillaje completo para evento, con pestañas postizas incluidas."),
            new Servicio("diseno-cejas", "Diseño de cejas", TipoServicio.ROSTRO, 30, soles("20"), false,
                    "Perfilado con pinza o hilo según la forma de tu rostro."),
            new Servicio("lifting-pestanas", "Lifting de pestañas", TipoServicio.ROSTRO, 60, soles("60"), false,
                    "Curva natural que dura de 6 a 8 semanas, con tinte incluido."));

    private static BigDecimal soles(String valor) {
        return new BigDecimal(valor);
    }

    public List<Servicio> todos() {
        return servicios;
    }

    public Map<TipoServicio, List<Servicio>> porTipo() {
        Map<TipoServicio, List<Servicio>> mapa = new LinkedHashMap<>();
        for (TipoServicio tipo : TipoServicio.values()) {
            mapa.put(tipo, servicios.stream().filter(s -> s.tipo() == tipo).toList());
        }
        return mapa;
    }

    public Optional<Servicio> buscar(String slug) {
        if (slug == null) return Optional.empty();
        return servicios.stream().filter(s -> s.slug().equals(slug)).findFirst();
    }
}
