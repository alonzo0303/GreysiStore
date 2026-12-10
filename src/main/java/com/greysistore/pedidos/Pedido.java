package com.greysistore.pedidos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/** Pedido enviado desde el carrito. Al crearlo se descuenta el stock; al cancelarlo vuelve. */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime creado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pedido_lineas", joinColumns = @JoinColumn(name = "pedido_id"))
    private List<LineaPedido> lineas = new ArrayList<>();

    protected Pedido() {}

    public Pedido(LocalDateTime creado, BigDecimal total, List<LineaPedido> lineas) {
        this.creado = creado;
        this.total = total;
        this.lineas = new ArrayList<>(lineas);
    }

    public Long getId() { return id; }
    public LocalDateTime getCreado() { return creado; }
    public EstadoPedido getEstado() { return estado; }
    public BigDecimal getTotal() { return total; }
    public List<LineaPedido> getLineas() { return lineas; }

    public int getUnidades() {
        return lineas.stream().mapToInt(LineaPedido::getCantidad).sum();
    }

    void setEstado(EstadoPedido estado) { this.estado = estado; }
}
