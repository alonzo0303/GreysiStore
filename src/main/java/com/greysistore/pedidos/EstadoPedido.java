package com.greysistore.pedidos;

public enum EstadoPedido {
    PENDIENTE("Por entregar"), ENTREGADO("Entregado"), CANCELADO("Cancelado");

    private final String texto;
    EstadoPedido(String texto) { this.texto = texto; }
    public String getTexto() { return texto; }
}
