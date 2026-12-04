package com.pasteleria.repository;

import com.pasteleria.domain.Postre;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostreRepository
        extends JpaRepository<Postre, Integer> {

    // LISTAR POSTRES ACTIVOS

    List<Postre> findByActivoTrueOrderByNombreAsc();

    // BUSCAR POR CATEGORIA

    List<Postre> findByCategoriaPostreIdCategoriaAndActivoTrueOrderByNombreAsc(
            Integer idCategoria
    );

    // BUSCAR POR NOMBRE

    List<Postre> findByNombreContainingIgnoreCaseAndActivoTrueOrderByNombreAsc(
            String nombre
    );

    // CONSULTA JPQL POR RANGO DE PRECIOS

    @Query("""
        SELECT p FROM Postre p
        WHERE p.activo = true
        AND p.existencias > 0
        AND p.precio BETWEEN :precioMin AND :precioMax
        ORDER BY p.precio ASC, p.nombre ASC
        """)
    List<Postre> buscarDisponiblesPorRangoPrecio(
            @Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax
    );

    // CONSULTA CON FILTROS COMBINADOS

    @Query("""
        SELECT p FROM Postre p
        WHERE p.activo = true
        AND (:nombre IS NULL
            OR LOWER(p.nombre) LIKE
            LOWER(CONCAT('%', :nombre, '%')))
        AND (:idCategoria IS NULL
            OR p.categoriaPostre.idCategoria = :idCategoria)
        AND (:precioMin IS NULL
            OR p.precio >= :precioMin)
        AND (:precioMax IS NULL
            OR p.precio <= :precioMax)
        ORDER BY p.nombre ASC
        """)
    List<Postre> buscarConFiltros(
            @Param("nombre") String nombre,
            @Param("idCategoria") Integer idCategoria,
            @Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax
    );

    // CONSULTA NATIVA PARA REPORTE DE VENTAS

    @Query(value = """
        SELECT
            p.nombre AS nombrePostre,
            SUM(dp.cantidad) AS unidadesVendidas,
            SUM(dp.cantidad * dp.precio_historico) AS montoTotal
        FROM detalle_pedido dp
        INNER JOIN postre p
            ON dp.id_postre = p.id_postre
        INNER JOIN pedido pe
            ON dp.id_pedido = pe.id_pedido
        GROUP BY p.id_postre, p.nombre
        ORDER BY unidadesVendidas DESC
        """, nativeQuery = true)
    List<Object[]> reporteVentasPorPostre();

    // BLOQUEAR POSTRE DURANTE LA CONFIRMACION DEL PEDIDO

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p FROM Postre p
        WHERE p.idPostre = :idPostre
        """)
    Optional<Postre> buscarParaPedido(
            @Param("idPostre") Integer idPostre
    );
}