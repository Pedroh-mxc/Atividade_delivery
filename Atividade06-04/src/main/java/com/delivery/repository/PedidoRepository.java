package com.delivery.repository;

import com.delivery.model.Pedido;
import com.delivery.model.StatusPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByStatus(StatusPedido status);
    List<Pedido> findByNomeClienteContainingIgnoreCase(String nomeCliente);
}
