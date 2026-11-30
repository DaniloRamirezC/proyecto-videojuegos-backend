package com.retrogaming.service_pedidos.repository;

import com.retrogaming.service_pedidos.entities.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
}
