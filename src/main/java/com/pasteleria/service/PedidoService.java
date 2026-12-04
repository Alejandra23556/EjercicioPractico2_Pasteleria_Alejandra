package com.pasteleria.service;

import com.pasteleria.domain.Pedido;
import com.pasteleria.dto.ItemCarrito;
import java.util.List;
import java.util.Optional;

public interface PedidoService {

    // CONFIRMAR PEDIDO DEL CLIENTE

    Pedido confirmarPedido(
            String username,
            List<ItemCarrito> items
    );

    // LISTAR PEDIDOS DEL CLIENTE

    List<Pedido> listarPedidosPorUsuario(
            String username
    );

    // CONSULTAR UN PEDIDO DEL CLIENTE

    Optional<Pedido> buscarPedidoPorUsuario(
            Integer idPedido,
            String username
    );
}