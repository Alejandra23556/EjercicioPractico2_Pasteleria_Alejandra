package com.pasteleria.service.impl;

import com.pasteleria.domain.CategoriaPostre;
import com.pasteleria.repository.CategoriaPostreRepository;
import com.pasteleria.service.CategoriaPostreService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaPostreServiceImpl
        implements CategoriaPostreService {

    private final CategoriaPostreRepository categoriaPostreRepository;

    public CategoriaPostreServiceImpl(
            CategoriaPostreRepository categoriaPostreRepository) {

        this.categoriaPostreRepository = categoriaPostreRepository;
    }

    // LISTAR CATEGORIAS

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaPostre> listarCategoriasPostre(
            boolean soloActivas) {

        List<CategoriaPostre> categorias =
                categoriaPostreRepository.findAll();

        if (soloActivas) {

            categorias = categorias.stream()
                    .filter(CategoriaPostre::isActivo)
                    .toList();
        }

        return categorias;
    }

    // BUSCAR CATEGORIA POR ID

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoriaPostre> buscarCategoriaPostre(
            Integer idCategoria) {

        return categoriaPostreRepository.findById(
                idCategoria
        );
    }

    // GUARDAR O MODIFICAR CATEGORIA

    @Override
    @Transactional
    public void guardarCategoriaPostre(
            CategoriaPostre categoriaPostre) {

        categoriaPostreRepository.save(
                categoriaPostre
        );
    }

    // ELIMINAR CATEGORIA

    @Override
    @Transactional
    public void eliminarCategoriaPostre(
            Integer idCategoria) {

        categoriaPostreRepository.deleteById(
                idCategoria
        );
    }
}