package com.pasteleria.controller;

import com.pasteleria.dto.UsuarioAdminForm;
import com.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // LISTAR USUARIOS

    @GetMapping("/listado")
    public String listarUsuarios(Model model) {

        var usuarios = usuarioService.listarUsuarios();

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());

        return "usuarios/listado";
    }

    // FORMULARIO PARA NUEVO USUARIO

    @GetMapping("/nuevo")
    public String nuevoUsuario(Model model) {

        model.addAttribute(
                "usuarioForm",
                new UsuarioAdminForm()
        );

        model.addAttribute(
                "roles",
                usuarioService.listarRoles()
        );

        return "usuarios/modifica";
    }

    // MODIFICAR USUARIO

    @GetMapping("/modificar/{idUsuario}")
    public String modificarUsuario(
            @PathVariable Integer idUsuario,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            model.addAttribute(
                    "usuarioForm",
                    usuarioService.obtenerFormulario(idUsuario)
            );

            model.addAttribute(
                    "roles",
                    usuarioService.listarRoles()
            );

            return "usuarios/modifica";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage()
            );

            return "redirect:/usuarios/listado";
        }
    }

    // GUARDAR USUARIO

    @PostMapping("/guardar")
    public String guardarUsuario(
            @Valid @ModelAttribute("usuarioForm")
            UsuarioAdminForm formulario,
            BindingResult resultado,
            Model model,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {

            model.addAttribute(
                    "roles",
                    usuarioService.listarRoles()
            );

            return "usuarios/modifica";
        }

        try {

            usuarioService.guardarUsuarioAdmin(
                    formulario,
                    principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Usuario guardado correctamente."
            );

            return "redirect:/usuarios/listado";

        } catch (IllegalArgumentException e) {

            resultado.reject(
                    "usuario.error",
                    e.getMessage()
            );

        } catch (DataIntegrityViolationException e) {

            resultado.reject(
                    "usuario.error",
                    "No se pudo guardar el usuario. Verifique los datos."
            );
        }

        model.addAttribute(
                "roles",
                usuarioService.listarRoles()
        );

        return "usuarios/modifica";
    }

    // ELIMINAR USUARIO

    @PostMapping("/eliminar/{idUsuario}")
    public String eliminarUsuario(
            @PathVariable Integer idUsuario,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.eliminarUsuarioAdmin(
                    idUsuario,
                    principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Usuario eliminado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se puede eliminar el usuario porque tiene registros asociados."
            );
        }

        return "redirect:/usuarios/listado";
    }

    // ACTIVAR O DESACTIVAR USUARIO

    @PostMapping("/estado/{idUsuario}")
    public String cambiarEstado(
            @PathVariable Integer idUsuario,
            @RequestParam boolean activo,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.cambiarEstadoAdmin(
                    idUsuario,
                    activo,
                    principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "exito",
                    activo
                            ? "Usuario activado correctamente."
                            : "Usuario desactivado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/usuarios/listado";
    }
}