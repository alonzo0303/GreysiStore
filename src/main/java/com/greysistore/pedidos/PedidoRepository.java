package com.greysistore.pedidos;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByCreadoAfterOrderByCreadoDesc(LocalDateTime desde);
}
