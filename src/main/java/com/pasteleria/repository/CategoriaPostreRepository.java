package com.pasteleria.repository;

import com.pasteleria.domain.CategoriaPostre;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaPostreRepository
        extends JpaRepository<CategoriaPostre, Integer> {

    List<CategoriaPostre> findByActivoTrueOrderByNombreAsc();
}