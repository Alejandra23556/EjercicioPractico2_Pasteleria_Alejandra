
package com.pasteleria.service.impl;

import com.pasteleria.domain.Postre;
import com.pasteleria.repository.PostreRepository;
import com.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostreServiceImpl implements PostreService {

    private final PostreRepository postreRepository;

    public PostreServiceImpl(PostreRepository postreRepository) {
        this.postreRepository = postreRepository;
    }

    // OPERACIONES CRUD

    @Override
    @Transactional(readOnly = true)
    public List<Postre> listarPostres(boolean activos) {

        if (activos) {
            return postreRepository
                    .findByActivoTrueOrderByNombreAsc();
        }

        return postreRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Postre> buscarPostre(Integer idPostre) {

        return postreRepository.findById(idPostre);
    }

    @Override
    @Transactional
    public void guardarPostre(Postre postre) {

        postreRepository.save(postre);
    }

    @Override
    @Transactional
    public void eliminarPostre(Integer idPostre) {

        postreRepository.deleteById(idPostre);
    }

    // CONSULTA DERIVADA: BUSCAR POR CATEGORIA

    @Override
    @Transactional(readOnly = true)
    public List<Postre> buscarPorCategoria(Integer idCategoria) {

        return postreRepository
                .findByCategoriaPostreIdCategoriaAndActivoTrueOrderByNombreAsc(
                        idCategoria);
    }

    // CONSULTA DERIVADA: BUSCAR POR NOMBRE

    @Override
    @Transactional(readOnly = true)
    public List<Postre> buscarPorNombre(String nombre) {

        return postreRepository
                .findByNombreContainingIgnoreCaseAndActivoTrueOrderByNombreAsc(
                        nombre);
    }

    // CONSULTA JPQL: RANGO DE PRECIOS

    @Override
    @Transactional(readOnly = true)
    public List<Postre> buscarDisponiblesPorRangoPrecio(
            BigDecimal precioMin,
            BigDecimal precioMax) {

        return postreRepository.buscarDisponiblesPorRangoPrecio(
                precioMin,
                precioMax);
    }

    // CONSULTA JPQL: FILTROS COMBINADOS

    @Override
    @Transactional(readOnly = true)
    public List<Postre> buscarConFiltros(
            String nombre,
            Integer idCategoria,
            BigDecimal precioMin,
            BigDecimal precioMax) {

        if (nombre != null) {

            nombre = nombre.trim();

            if (nombre.isEmpty()) {
                nombre = null;
            }
        }

        return postreRepository.buscarConFiltros(
                nombre,
                idCategoria,
                precioMin,
                precioMax);
    }

    // CONSULTA SQL NATIVA: REPORTE DE VENTAS

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> reporteVentasPorPostre() {

        return postreRepository.reporteVentasPorPostre();
    }
}
