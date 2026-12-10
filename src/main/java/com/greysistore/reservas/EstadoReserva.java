package com.greysistore.reservas;

/** Una cita pendiente o confirmada ocupa la agenda; una cancelada la libera. */
public enum EstadoReserva {
    PENDIENTE("Por confirmar"),
    CONFIRMADA("Confirmada"),
    CANCELADA("Cancelada");

    private final String texto;

    EstadoReserva(String texto) { this.texto = texto; }

    public String getTexto() { return texto; }
}
