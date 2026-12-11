package com.greysistore.reservas;

/** Solo una cita confirmada (con adelanto) ocupa la agenda; pendiente o cancelada no. */
public enum EstadoReserva {
    PENDIENTE("Por confirmar"),
    CONFIRMADA("Confirmada"),
    CANCELADA("Cancelada");

    private final String texto;

    EstadoReserva(String texto) { this.texto = texto; }

    public String getTexto() { return texto; }
}
