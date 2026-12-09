package com.greysistore.reservas;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.greysistore.web.TiendaProperties;

import jakarta.validation.Valid;

/**
 * Reserva de citas: la clienta elige servicio, día y hora, y envía la solicitud
 * por WhatsApp. La cita queda confirmada cuando la tienda responde.
 */
@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    /** Un día para elegir con un botón: "Lun", "15", fecha ISO. */
    public record DiaOpcion(String iso, String dia, int numero, String mes) {}

    private final ServiciosService servicios;
    private final HorarioAtencion horario;
    private final TiendaProperties tienda;

    public ReservaController(ServiciosService servicios, HorarioAtencion horario, TiendaProperties tienda) {
        this.servicios = servicios;
        this.horario = horario;
        this.tienda = tienda;
    }

    @GetMapping
    public String formulario(@RequestParam(required = false) String servicio,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                             Model model) {
        ReservaForm form = new ReservaForm();
        form.setServicio(servicio);
        form.setFecha(fecha);
        prepararPagina(form, model);
        model.addAttribute("reserva", form);
        return "reservas";
    }

    @PostMapping
    public String enviar(@Valid @ModelAttribute("reserva") ReservaForm form, BindingResult errores, Model model) {
        Servicio servicio = servicios.buscar(form.getServicio()).orElse(null);
        if (form.getServicio() != null && servicio == null) {
            errores.rejectValue("servicio", "invalido", "Elige un servicio de la lista.");
        }
        if (form.getFecha() != null && !horario.fechaValida(form.getFecha())) {
            errores.rejectValue("fecha", "invalida", "Elige un día de atención dentro de los próximos 30 días.");
        }
        if (servicio != null && form.getHora() != null && horario.fechaValida(form.getFecha())
                && !horario.horasLibres(form.getFecha(), servicio).contains(form.getHora())) {
            errores.rejectValue("hora", "invalida", "Esa hora ya no está disponible. Elige otra.");
        }
        if (errores.hasErrors()) {
            prepararPagina(form, model);
            return "reservas";
        }

        model.addAttribute("servicio", servicio);
        model.addAttribute("reserva", form);
        model.addAttribute("fechaTexto", HorarioAtencion.fechaLarga(form.getFecha()));
        model.addAttribute("horaTexto", form.getHora().format(HH_MM));
        model.addAttribute("enlace", tienda.enlaceWhatsApp(mensaje(form, servicio)));
        return "reserva-enviar";
    }

    private void prepararPagina(ReservaForm form, Model model) {
        Servicio elegido = servicios.buscar(form.getServicio()).orElse(null);
        LocalDate fecha = form.getFecha();
        List<LocalTime> horas = elegido != null && fecha != null ? horario.horasLibres(fecha, elegido) : List.of();

        model.addAttribute("serviciosPorTipo", servicios.porTipo());
        model.addAttribute("tiposServicio", TipoServicio.values());
        model.addAttribute("elegido", elegido);
        model.addAttribute("dias", horario.proximosDiasAbiertos(12).stream()
                .map(d -> new DiaOpcion(d.toString(), HorarioAtencion.diaCorto(d), d.getDayOfMonth(),
                        HorarioAtencion.mesCorto(d)))
                .toList());
        model.addAttribute("fechaIso", fecha == null ? null : fecha.toString());
        model.addAttribute("hoy", horario.hoy());
        model.addAttribute("ultimoDia", horario.ultimoDiaReservable());
        model.addAttribute("fechaCerrada", fecha != null && !horario.abre(fecha));
        model.addAttribute("fechaTexto", fecha == null ? null : HorarioAtencion.fechaLarga(fecha));
        model.addAttribute("horas", horas.stream().map(h -> h.format(HH_MM)).toList());
        model.addAttribute("horaElegida", form.getHora() == null ? null : form.getHora().format(HH_MM));
        model.addAttribute("tablaHorario", horario.tabla());
    }

    private static String mensaje(ReservaForm form, Servicio servicio) {
        StringBuilder texto = new StringBuilder("Hola GreysiStore, quiero reservar una cita:\n\n");
        texto.append("• Servicio: ").append(servicio.nombre()).append(" (").append(servicio.getDuracionTexto()).append(")\n");
        texto.append("• Día: ").append(HorarioAtencion.fechaLarga(form.getFecha())).append("\n");
        texto.append("• Hora: ").append(form.getHora().format(HH_MM)).append("\n");
        texto.append("• Nombre: ").append(form.getNombre()).append("\n");
        texto.append("• Celular: ").append(form.getCelular()).append("\n");
        if (form.getNota() != null && !form.getNota().isBlank()) {
            texto.append("• Nota: ").append(form.getNota()).append("\n");
        }
        texto.append("\n¿Me confirman si está disponible?");
        return texto.toString();
    }
}
