package com.greysistore.reservas;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos que llena la clienta para pedir una cita. */
public class ReservaForm {

    @NotBlank(message = "Elige un servicio.")
    private String servicio;

    @NotNull(message = "Elige una fecha.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotNull(message = "Elige una hora.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime hora;

    @NotBlank(message = "Escribe tu nombre.")
    @Size(max = 60, message = "El nombre es muy largo.")
    private String nombre;

    @NotBlank(message = "Escribe tu celular.")
    @Pattern(regexp = "^9\\d{8}$", message = "Escribe un celular de 9 dígitos que empiece con 9.")
    private String celular;

    @Size(max = 300, message = "La nota puede tener hasta 300 caracteres.")
    private String nota;

    public String getServicio() { return servicio; }
    public void setServicio(String servicio) { this.servicio = servicio; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre == null ? null : nombre.trim(); }
    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular == null ? null : celular.replaceAll("[\\s-]", ""); }
    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota == null ? null : nota.trim(); }
}
