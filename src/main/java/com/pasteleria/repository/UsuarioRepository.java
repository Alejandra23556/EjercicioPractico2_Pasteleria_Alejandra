package com.pasteleria.repository;

import com.pasteleria.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsername(String username);

    Optional<Usuario> findByCorreo(String correo);

    Optional<Usuario> findByTokenActivacion(String tokenActivacion);

    boolean existsByUsername(String username);

    boolean existsByCorreo(String correo);
}