package com.greysistore.reservas;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/** Una cita guardada. Ocupa la agenda desde {@code inicio} hasta {@code fin}. */
@Entity
@Table(name = "reservas", indexes = @Index(name = "idx_reservas_fecha", columnList = "fecha"))
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String servicioSlug;

    @Column(nullable = false, length = 80)
    private String servicioNombre;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime inicio;

    @Column(nullable = false)
    private LocalTime fin;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 12)
    private String celular;

    @Column(length = 300)
    private String nota;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoReserva estado = EstadoReserva.PENDIENTE;

    @Column(nullable = false)
    private LocalDateTime creadaEn;

    protected Reserva() {}

    public Reserva(Servicio servicio, LocalDate fecha, LocalTime inicio, String nombre, String celular, String nota,
                   LocalDateTime creadaEn) {
        this.servicioSlug = servicio.slug();
        this.servicioNombre = servicio.nombre();
        this.fecha = fecha;
        this.inicio = inicio;
        this.fin = inicio.plusMinutes(servicio.duracionMinutos());
        this.nombre = nombre;
        this.celular = celular;
        this.nota = nota;
        this.creadaEn = creadaEn;
    }

    /** ¿Se cruza con el tramo [desde, hasta)? */
    public boolean seCruzaCon(LocalTime desde, LocalTime hasta) {
        return desde.isBefore(fin) && inicio.isBefore(hasta);
    }

    public Long getId() { return id; }
    public String getServicioSlug() { return servicioSlug; }
    public String getServicioNombre() { return servicioNombre; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getInicio() { return inicio; }
    public LocalTime getFin() { return fin; }
    public String getNombre() { return nombre; }
    public String getCelular() { return celular; }
    public String getNota() { return nota; }
    public EstadoReserva getEstado() { return estado; }
    public LocalDateTime getCreadaEn() { return creadaEn; }

    public void setEstado(EstadoReserva estado) { this.estado = estado; }
}
