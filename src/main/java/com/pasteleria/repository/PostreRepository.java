
package com.pasteleria.repository;

import com.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostreRepository extends JpaRepository<Postre, Integer> {

    // Postres activos para el catálogo público
    List<Postre> findByActivoTrueOrderByNombreAsc();

    // 1. Consulta derivada: buscar por categoría
    List<Postre> findByCategoriaPostreIdCategoriaAndActivoTrueOrderByNombreAsc(
            Integer idCategoria);

    // 2. Consulta derivada: buscar por nombre
    List<Postre> findByNombreContainingIgnoreCaseAndActivoTrueOrderByNombreAsc(
            String nombre);

    // 3. Consulta JPQL: buscar por rango de precios
    @Query("SELECT p FROM Postre p "
            + "WHERE p.activo = true "
            + "AND p.existencias > 0 "
            + "AND p.precio BETWEEN :precioMin AND :precioMax "
            + "ORDER BY p.precio ASC, p.nombre ASC")
    List<Postre> buscarDisponiblesPorRangoPrecio(
            @Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax);

    // 4. Consulta JPQL: filtros combinados
    @Query("SELECT p FROM Postre p "
            + "WHERE p.activo = true "
            + "AND (:nombre IS NULL OR "
            + "LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) "
            + "AND (:idCategoria IS NULL OR "
            + "p.categoriaPostre.idCategoria = :idCategoria) "
            + "AND (:precioMin IS NULL OR p.precio >= :precioMin) "
            + "AND (:precioMax IS NULL OR p.precio <= :precioMax) "
            + "ORDER BY p.nombre ASC")
    List<Postre> buscarConFiltros(
            @Param("nombre") String nombre,
            @Param("idCategoria") Integer idCategoria,
            @Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax);

    // 5. Consulta SQL nativa: reporte de ventas por postre
    @Query(value = "SELECT p.nombre AS nombrePostre, "
            + "SUM(dp.cantidad) AS unidadesVendidas, "
            + "SUM(dp.cantidad * dp.precio_historico) AS montoTotal "
            + "FROM detalle_pedido dp "
            + "INNER JOIN postre p ON dp.id_postre = p.id_postre "
            + "INNER JOIN pedido pe ON dp.id_pedido = pe.id_pedido "
            + "GROUP BY p.id_postre, p.nombre "
            + "ORDER BY unidadesVendidas DESC",
            nativeQuery = true)
    List<Object[]> reporteVentasPorPostre();
}
