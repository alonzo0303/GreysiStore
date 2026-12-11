package com.greysistore.admin;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.greysistore.reservas.AgendaService;
import com.greysistore.reservas.EstadoReserva;
import com.greysistore.reservas.HorarioAtencion;
import com.greysistore.reservas.Reserva;

/** Panel para ver las próximas citas y confirmarlas o cancelarlas. */
@Controller
@RequestMapping("/admin/reservas")
public class AdminReservasController {

    private final AgendaService agenda;

    public AdminReservasController(AgendaService agenda) {
        this.agenda = agenda;
    }

    @GetMapping
    public String lista(Model model) {
        Map<String, List<Reserva>> porDia = new LinkedHashMap<>();
        java.util.Set<Long> chocan = new java.util.HashSet<>();
        for (Reserva r : agenda.proximas()) {
            if (r.getEstado() == EstadoReserva.PENDIENTE && agenda.chocaConConfirmada(r) != null) chocan.add(r.getId());
            porDia.computeIfAbsent(HorarioAtencion.fechaLarga(r.getFecha()), k -> new java.util.ArrayList<>()).add(r);
        }
        model.addAttribute("porDia", porDia);
        model.addAttribute("chocan", chocan);
        model.addAttribute("hoy", HorarioAtencion.fechaLarga(LocalDate.now(HorarioAtencion.ZONA)));
        model.addAttribute("seccion", "citas");
        return "admin-reservas";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam EstadoReserva estado,
                                org.springframework.web.servlet.mvc.support.RedirectAttributes redirect) {
        Reserva choque = agenda.cambiarEstado(id, estado);
        if (choque != null) {
            redirect.addFlashAttribute("error", "No se puede confirmar: ese horario ya es de " + choque.getNombre()
                    + " (" + choque.getServicioNombre() + ", " + choque.getInicio() + "–" + choque.getFin()
                    + ", confirmada). Cancela una de las dos o cambia la hora por WhatsApp.");
        }
        return "redirect:/admin/reservas";
    }
}
