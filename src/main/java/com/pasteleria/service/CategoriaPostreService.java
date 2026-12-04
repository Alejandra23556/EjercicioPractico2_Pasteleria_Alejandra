package com.pasteleria.service;

import com.pasteleria.domain.CategoriaPostre;
import java.util.List;
import java.util.Optional;

public interface CategoriaPostreService {

    List<CategoriaPostre> listarCategoriasPostre(boolean soloActivas);

    Optional<CategoriaPostre> buscarCategoriaPostre(Integer idCategoria);

    void guardarCategoriaPostre(CategoriaPostre categoriaPostre);

    void eliminarCategoriaPostre(Integer idCategoria);
}