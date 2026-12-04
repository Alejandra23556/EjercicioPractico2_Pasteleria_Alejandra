package com.pasteleria.service.impl;

import com.pasteleria.domain.Rol;
import com.pasteleria.domain.Usuario;
import com.pasteleria.dto.UsuarioAdminForm;
import com.pasteleria.repository.RolRepository;
import com.pasteleria.repository.UsuarioRepository;
import com.pasteleria.service.UsuarioService;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // LISTAR USUARIOS

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // BUSCAR USUARIO POR ID

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    // BUSCAR POR NOMBRE DE USUARIO

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    // GUARDAR USUARIO

    @Override
    @Transactional
    public void guardarUsuario(Usuario usuario) {

        if (usuario.getIdUsuario() == null) {

            validarPassword(usuario.getPassword());

            usuario.setPassword(
                    passwordEncoder.encode(usuario.getPassword())
            );

        } else {

            Usuario existente = obtenerUsuario(usuario.getIdUsuario());

            if (usuario.getPassword() == null
                    || usuario.getPassword().isBlank()) {

                usuario.setPassword(existente.getPassword());

            } else {

                validarPassword(usuario.getPassword());

                usuario.setPassword(
                        passwordEncoder.encode(usuario.getPassword())
                );
            }

            usuario.setTokenActivacion(
                    existente.getTokenActivacion()
            );
        }

        usuarioRepository.save(usuario);
    }

    // ELIMINAR USUARIO

    @Override
    @Transactional
    public void eliminarUsuario(Integer idUsuario) {
        usuarioRepository.deleteById(idUsuario);
    }

    // REGISTRO PUBLICO

    @Override
    @Transactional
    public void registrarUsuario(Usuario usuario) {

        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya existe."
            );
        }

        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo electronico ya existe."
            );
        }

        validarPassword(usuario.getPassword());

        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el rol CLIENTE."
                ));

        usuario.setIdUsuario(null);

        usuario.setPassword(
                passwordEncoder.encode(usuario.getPassword())
        );

        usuario.setActivo(false);

        usuario.setTokenActivacion(
                UUID.randomUUID().toString()
        );

        usuario.setRoles(new HashSet<>());
        usuario.getRoles().add(rolCliente);

        usuarioRepository.save(usuario);
    }

    // ACTIVACION MEDIANTE TOKEN

    @Override
    @Transactional
    public boolean activarCuenta(String token) {

        if (token == null || token.isBlank()) {
            return false;
        }

        Optional<Usuario> resultado =
                usuarioRepository.findByTokenActivacion(token);

        if (resultado.isEmpty()) {
            return false;
        }

        Usuario usuario = resultado.get();

        usuario.setActivo(true);
        usuario.setTokenActivacion(null);

        usuarioRepository.save(usuario);

        return true;
    }

    // VALIDAR USUARIO EXISTENTE

    @Override
    @Transactional(readOnly = true)
    public boolean existeUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    // VALIDAR CORREO EXISTENTE

    @Override
    @Transactional(readOnly = true)
    public boolean existeCorreo(String correo) {
        return usuarioRepository.existsByCorreo(correo);
    }

    // CAMBIAR ESTADO

    @Override
    @Transactional
    public void cambiarEstado(Integer idUsuario, boolean activo) {

        Usuario usuario = obtenerUsuario(idUsuario);

        usuario.setActivo(activo);
        usuario.setTokenActivacion(null);

        usuarioRepository.save(usuario);
    }

    // LISTAR ROLES

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    // OBTENER FORMULARIO DE EDICION

    @Override
    @Transactional(readOnly = true)
    public UsuarioAdminForm obtenerFormulario(Integer idUsuario) {

        Usuario usuario = obtenerUsuario(idUsuario);

        UsuarioAdminForm formulario = new UsuarioAdminForm();

        formulario.setIdUsuario(usuario.getIdUsuario());
        formulario.setUsername(usuario.getUsername());
        formulario.setNombre(usuario.getNombre());
        formulario.setApellidos(usuario.getApellidos());
        formulario.setCorreo(usuario.getCorreo());
        formulario.setActivo(usuario.isActivo());

        Set<Integer> roles = new HashSet<>();

        for (Rol rol : usuario.getRoles()) {
            roles.add(rol.getIdRol());
        }

        formulario.setRoles(roles);

        return formulario;
    }

    // GUARDAR USUARIO DESDE ADMINISTRACION

    @Override
    @Transactional
    public void guardarUsuarioAdmin(
            UsuarioAdminForm formulario,
            String administradorActual) {

        Usuario usuario;

        boolean nuevo = formulario.getIdUsuario() == null;

        if (nuevo) {
            usuario = new Usuario();
        } else {
            usuario = obtenerUsuario(formulario.getIdUsuario());
        }

        String username = formulario.getUsername().trim();
        String correo = formulario.getCorreo().trim();

        Optional<Usuario> usuarioDuplicado =
                usuarioRepository.findByUsername(username);

        if (usuarioDuplicado.isPresent()
                && !usuarioDuplicado.get().getIdUsuario()
                        .equals(formulario.getIdUsuario())) {

            throw new IllegalArgumentException(
                    "El nombre de usuario ya existe."
            );
        }

        if (nuevo || !correo.equalsIgnoreCase(usuario.getCorreo())) {

            if (usuarioRepository.existsByCorreo(correo)) {
                throw new IllegalArgumentException(
                        "El correo electronico ya existe."
                );
            }
        }

        if (formulario.getRoles() == null
                || formulario.getRoles().isEmpty()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar al menos un rol."
            );
        }

        Set<Rol> roles = new HashSet<>(
                rolRepository.findAllById(formulario.getRoles())
        );

        if (roles.size() != formulario.getRoles().size()) {
            throw new IllegalArgumentException(
                    "Uno de los roles seleccionados no existe."
            );
        }

        // PROTEGER LA CUENTA DEL ADMINISTRADOR ACTUAL

        if (!nuevo
                && usuario.getUsername()
                        .equalsIgnoreCase(administradorActual)) {

            if (!formulario.isActivo()) {
                throw new IllegalArgumentException(
                        "No puede desactivar su propia cuenta."
                );
            }

            boolean conservaAdmin = roles.stream()
                    .anyMatch(rol -> "ADMIN".equals(rol.getNombre()));

            if (!conservaAdmin) {
                throw new IllegalArgumentException(
                        "No puede quitar su propio rol ADMIN."
                );
            }

            if (!usuario.getUsername().equals(username)) {
                throw new IllegalArgumentException(
                        "No puede cambiar su propio nombre de usuario."
                );
            }
        }

        // VALIDAR Y CIFRAR CONTRASENA

        String password = formulario.getPassword();

        if (nuevo || (password != null && !password.isBlank())) {

            validarPassword(password);

            usuario.setPassword(
                    passwordEncoder.encode(password)
            );
        }

        // ACTUALIZAR DATOS

        usuario.setUsername(username);
        usuario.setNombre(formulario.getNombre().trim());
        usuario.setApellidos(formulario.getApellidos().trim());
        usuario.setCorreo(correo);
        usuario.setActivo(formulario.isActivo());
        usuario.setRoles(roles);

        // INVALIDAR TOKEN SI LA CUENTA ES ACTIVADA
        // O SI EL CORREO REGISTRADO CAMBIA

        usuario.setTokenActivacion(null);

        usuarioRepository.save(usuario);
    }

    // ELIMINAR USUARIO DESDE ADMINISTRACION

    @Override
    @Transactional
    public void eliminarUsuarioAdmin(
            Integer idUsuario,
            String administradorActual) {

        Usuario usuario = obtenerUsuario(idUsuario);

        if (usuario.getUsername()
                .equalsIgnoreCase(administradorActual)) {

            throw new IllegalArgumentException(
                    "No puede eliminar su propia cuenta."
            );
        }

        usuarioRepository.delete(usuario);
    }

    // ACTIVAR O DESACTIVAR DESDE ADMINISTRACION

    @Override
    @Transactional
    public void cambiarEstadoAdmin(
            Integer idUsuario,
            boolean activo,
            String administradorActual) {

        Usuario usuario = obtenerUsuario(idUsuario);

        if (!activo && usuario.getUsername()
                .equalsIgnoreCase(administradorActual)) {

            throw new IllegalArgumentException(
                    "No puede desactivar su propia cuenta."
            );
        }

        usuario.setActivo(activo);
        usuario.setTokenActivacion(null);

        usuarioRepository.save(usuario);
    }

    // METODOS AUXILIARES

    private Usuario obtenerUsuario(Integer idUsuario) {

        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe."
                ));
    }

    private void validarPassword(String password) {

        if (password == null
                || password.isBlank()
                || password.length() < 8) {

            throw new IllegalArgumentException(
                    "La contrasena debe tener al menos 8 caracteres."
            );
        }

        if (password.length() > 64
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "La contrasena supera la longitud permitida."
            );
        }
    }
}