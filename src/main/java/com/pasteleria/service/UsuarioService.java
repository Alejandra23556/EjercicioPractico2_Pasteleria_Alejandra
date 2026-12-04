package com.pasteleria.service;

import com.pasteleria.domain.Usuario;
import com.pasteleria.domain.Rol;
import com.pasteleria.dto.UsuarioAdminForm;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {

    // Consultas de usuarios

    List<Usuario> listarUsuarios();

    Optional<Usuario> buscarUsuario(Integer idUsuario);

    Optional<Usuario> buscarPorUsername(String username);

    // Administracion de usuarios

    void guardarUsuario(Usuario usuario);

    void eliminarUsuario(Integer idUsuario);

    void cambiarEstado(Integer idUsuario, boolean activo);

    // Registro y activacion

    void registrarUsuario(Usuario usuario);

    boolean activarCuenta(String token);

    // Validaciones

    boolean existeUsername(String username);

    boolean existeCorreo(String correo);

    // Administracion de roles y formularios

    List<Rol> listarRoles();

    UsuarioAdminForm obtenerFormulario(Integer idUsuario);

    void guardarUsuarioAdmin(
            UsuarioAdminForm formulario,
            String administradorActual
    );

    void eliminarUsuarioAdmin(
            Integer idUsuario,
            String administradorActual
    );

    void cambiarEstadoAdmin(
            Integer idUsuario,
            boolean activo,
            String administradorActual
    );

}