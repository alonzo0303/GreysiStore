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
        for (Reserva r : agenda.proximas()) {
            porDia.computeIfAbsent(HorarioAtencion.fechaLarga(r.getFecha()), k -> new java.util.ArrayList<>()).add(r);
        }
        model.addAttribute("porDia", porDia);
        model.addAttribute("hoy", HorarioAtencion.fechaLarga(LocalDate.now(HorarioAtencion.ZONA)));
        model.addAttribute("seccion", "citas");
        return "admin-reservas";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam EstadoReserva estado) {
        agenda.cambiarEstado(id, estado);
        return "redirect:/admin/reservas";
    }
}
