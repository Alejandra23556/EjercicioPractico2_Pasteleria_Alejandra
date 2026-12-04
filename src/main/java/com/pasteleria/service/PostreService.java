
package com.pasteleria.service;

import com.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PostreService {

    // Operaciones CRUD

    List<Postre> listarPostres(boolean activos);

    Optional<Postre> buscarPostre(Integer idPostre);

    void guardarPostre(Postre postre);

    void eliminarPostre(Integer idPostre);

    // Consulta derivada: buscar por categoría

    List<Postre> buscarPorCategoria(Integer idCategoria);

    // Consulta derivada: buscar por nombre

    List<Postre> buscarPorNombre(String nombre);

    // Consulta JPQL: rango de precios

    List<Postre> buscarDisponiblesPorRangoPrecio(
            BigDecimal precioMin,
            BigDecimal precioMax);

    // Consulta JPQL: filtros combinados

    List<Postre> buscarConFiltros(
            String nombre,
            Integer idCategoria,
            BigDecimal precioMin,
            BigDecimal precioMax);

    // Consulta SQL nativa: reporte de ventas

    List<Object[]> reporteVentasPorPostre();
}
