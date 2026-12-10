package com.greysistore.reservas;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByFechaAndEstadoNot(LocalDate fecha, EstadoReserva estado);

    List<Reserva> findByFechaGreaterThanEqualOrderByFechaAscInicioAsc(LocalDate desde);
}
