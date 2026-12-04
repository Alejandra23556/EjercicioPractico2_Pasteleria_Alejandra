package com.pasteleria.repository;

import com.pasteleria.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository
        extends JpaRepository<Pedido, Integer> {

    // LISTAR PEDIDOS DEL CLIENTE

    List<Pedido> findByUsuarioUsernameOrderByFechaDesc(
            String username
    );

    // BUSCAR PEDIDO PERTENECIENTE AL CLIENTE

    @Query("""
        SELECT DISTINCT p FROM Pedido p
        LEFT JOIN FETCH p.detalles d
        LEFT JOIN FETCH d.postre
        WHERE p.idPedido = :idPedido
        AND p.usuario.username = :username
        """)
    Optional<Pedido> buscarPedidoPorUsuario(
            @Param("idPedido") Integer idPedido,
            @Param("username") String username
    );
}