package com.greysistore.reservas;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * La agenda del salón: qué horas están libres u ocupadas para un servicio,
 * según su duración y las citas ya guardadas.
 */
@Service
public class AgendaService {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    public enum EstadoHora { LIBRE, OCUPADA, NO_ALCANZA }

    /** Una hora de inicio con su estado, para pintar la grilla. */
    public record Hora(String texto, EstadoHora estado) {
        public boolean isLibre() { return estado == EstadoHora.LIBRE; }
    }

    private final HorarioAtencion horario;
    private final ReservaRepository reservas;

    public AgendaService(HorarioAtencion horario, ReservaRepository reservas) {
        this.horario = horario;
        this.reservas = reservas;
    }

    /**
     * Todas las horas de inicio del día para el servicio. OCUPADA: ya hay una cita a esa hora.
     * NO_ALCANZA: a esa hora está libre, pero el servicio chocaría con la cita siguiente.
     */
    @Transactional(readOnly = true)
    public List<Hora> horas(LocalDate fecha, Servicio servicio) {
        if (fecha == null || servicio == null) return List.of();
        List<Reserva> delDia = reservas.findByFechaAndEstadoNot(fecha, EstadoReserva.CANCELADA);
        return horario.horasDeInicio(fecha, servicio).stream()
                .map(inicio -> new Hora(inicio.format(HH_MM), estado(inicio, servicio, delDia)))
                .toList();
    }

    private static EstadoHora estado(LocalTime inicio, Servicio servicio, List<Reserva> delDia) {
        LocalTime fin = inicio.plusMinutes(servicio.duracionMinutos());
        boolean ocupada = delDia.stream()
                .anyMatch(r -> !inicio.isBefore(r.getInicio()) && inicio.isBefore(r.getFin()));
        if (ocupada) return EstadoHora.OCUPADA;
        boolean choca = delDia.stream().anyMatch(r -> r.seCruzaCon(inicio, fin));
        return choca ? EstadoHora.NO_ALCANZA : EstadoHora.LIBRE;
    }

    /**
     * Guarda la cita si el horario sigue libre. Sincronizado para que dos personas
     * no se queden con la misma hora al mismo tiempo (cada consulta y el guardado
     * se confirman dentro del bloqueo).
     */
    public synchronized Reserva reservar(Servicio servicio, ReservaForm form) {
        boolean libre = horas(form.getFecha(), servicio).stream()
                .anyMatch(h -> h.isLibre() && h.texto().equals(form.getHora().format(HH_MM)));
        if (!libre) return null;
        Reserva reserva = new Reserva(servicio, form.getFecha(), form.getHora(), form.getNombre(),
                form.getCelular(), form.getNota(), LocalDateTime.now(HorarioAtencion.ZONA));
        return reservas.save(reserva);
    }

    @Transactional(readOnly = true)
    public List<Reserva> proximas() {
        return reservas.findByFechaGreaterThanEqualOrderByFechaAscInicioAsc(horario.hoy());
    }

    @Transactional
    public void cambiarEstado(Long id, EstadoReserva estado) {
        reservas.findById(id).ifPresent(r -> r.setEstado(estado));
    }
}
