package com.greysistore.reservas;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * Horario del salón y cálculo de las horas libres para reservar.
 * Las citas empiezan cada 30 minutos y deben terminar antes del cierre.
 */
@Component
public class HorarioAtencion {

    public static final ZoneId ZONA = ZoneId.of("America/Lima");
    public static final int DIAS_PARA_RESERVAR = 30;
    private static final int INTERVALO_MINUTOS = 30;
    private static final Locale ES = Locale.forLanguageTag("es-PE");

    /** Un tramo de apertura. Un día sin tramo está cerrado. */
    public record Tramo(LocalTime abre, LocalTime cierra) {}

    /** Una fila de la tabla de horario que se muestra en la web. */
    public record FilaHorario(String dia, String horas, boolean cerrado) {}

    private final Map<DayOfWeek, Tramo> semana = new EnumMap<>(DayOfWeek.class);

    public HorarioAtencion() {
        Tramo entreSemana = new Tramo(LocalTime.of(9, 0), LocalTime.of(20, 0));
        for (DayOfWeek d : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)) {
            semana.put(d, entreSemana);
        }
        semana.put(DayOfWeek.SATURDAY, new Tramo(LocalTime.of(9, 0), LocalTime.of(18, 0)));
        // Domingo: cerrado.
    }

    public LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    public LocalDate ultimoDiaReservable() {
        return hoy().plusDays(DIAS_PARA_RESERVAR);
    }

    public boolean abre(LocalDate fecha) {
        return semana.containsKey(fecha.getDayOfWeek());
    }

    public boolean fechaValida(LocalDate fecha) {
        return fecha != null && !fecha.isBefore(hoy()) && !fecha.isAfter(ultimoDiaReservable()) && abre(fecha);
    }

    /**
     * Horas de inicio posibles para un servicio en una fecha, sin mirar las citas:
     * cada 30 minutos, terminando antes del cierre y, si es hoy, con una hora de anticipación.
     */
    public List<LocalTime> horasDeInicio(LocalDate fecha, Servicio servicio) {
        List<LocalTime> horas = new ArrayList<>();
        if (!fechaValida(fecha) || servicio == null) return horas;
        Tramo tramo = semana.get(fecha.getDayOfWeek());
        LocalDateTime ahora = LocalDateTime.now(ZONA);
        LocalTime hora = tramo.abre();
        while (!hora.plusMinutes(servicio.duracionMinutos()).isAfter(tramo.cierra())) {
            if (fecha.atTime(hora).isAfter(ahora.plusHours(1))) {
                horas.add(hora);
            }
            LocalTime siguiente = hora.plusMinutes(INTERVALO_MINUTOS);
            if (siguiente.isBefore(hora)) break; // pasó la medianoche
            hora = siguiente;
        }
        return horas;
    }

    public List<FilaHorario> tabla() {
        List<FilaHorario> filas = new ArrayList<>();
        filas.add(new FilaHorario("Lunes a viernes", "9:00 a 20:00", false));
        filas.add(new FilaHorario("Sábado", "9:00 a 18:00", false));
        filas.add(new FilaHorario("Domingo", "Cerrado", true));
        return filas;
    }

    /** Los próximos días con atención, para elegir fecha con botones. */
    public List<LocalDate> proximosDiasAbiertos(int cantidad) {
        List<LocalDate> dias = new ArrayList<>();
        LocalDate d = hoy();
        while (dias.size() < cantidad && !d.isAfter(ultimoDiaReservable())) {
            if (abre(d)) dias.add(d);
            d = d.plusDays(1);
        }
        return dias;
    }

    public static String diaCorto(LocalDate fecha) {
        String dia = fecha.getDayOfWeek().getDisplayName(TextStyle.SHORT, ES).replace(".", "");
        return Character.toUpperCase(dia.charAt(0)) + dia.substring(1);
    }

    public static String mesCorto(LocalDate fecha) {
        return fecha.getMonth().getDisplayName(TextStyle.SHORT, ES).replace(".", "");
    }

    public static String fechaLarga(LocalDate fecha) {
        String dia = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, ES);
        String mes = fecha.getMonth().getDisplayName(TextStyle.FULL, ES);
        return Character.toUpperCase(dia.charAt(0)) + dia.substring(1) + " " + fecha.getDayOfMonth() + " de " + mes;
    }
}
