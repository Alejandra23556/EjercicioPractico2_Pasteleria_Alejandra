package com.pasteleria.controller;

import com.pasteleria.domain.Usuario;
import com.pasteleria.dto.RegistroForm;
import com.pasteleria.service.CorreoService;
import com.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;
    private final CorreoService correoService;

    public RegistroController(
            UsuarioService usuarioService,
            CorreoService correoService) {

        this.usuarioService = usuarioService;
        this.correoService = correoService;
    }

    @GetMapping
    public String mostrarRegistro(Model model) {

        model.addAttribute(
                "registroForm", new RegistroForm());

        return "registro";
    }

    @PostMapping
    public String registrarUsuario(
            @Valid @ModelAttribute("registroForm")
            RegistroForm formulario,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "registro";
        }

        if (!formulario.getPassword().equals(
                formulario.getConfirmarPassword())) {

            resultado.rejectValue(
                    "confirmarPassword",
                    "password.noCoincide",
                    "Las contraseñas no coinciden");

            return "registro";
        }

        if (formulario.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            resultado.rejectValue(
                    "password",
                    "password.longitud",
                    "La contraseña supera el límite permitido");

            return "registro";
        }

        String username = formulario.getUsername().trim();
        String correo = formulario.getCorreo().trim();

        if (usuarioService.existeUsername(username)) {

            resultado.rejectValue(
                    "username",
                    "username.duplicado",
                    "El nombre de usuario ya está registrado");
        }

        if (usuarioService.existeCorreo(correo)) {

            resultado.rejectValue(
                    "correo",
                    "correo.duplicado",
                    "El correo electrónico ya está registrado");
        }

        if (resultado.hasErrors()) {
            return "registro";
        }

        Usuario usuario = new Usuario();

        usuario.setUsername(username);
        usuario.setNombre(formulario.getNombre().trim());
        usuario.setApellidos(formulario.getApellidos().trim());
        usuario.setCorreo(correo);
        usuario.setPassword(formulario.getPassword());

        try {

            usuarioService.registrarUsuario(usuario);

        } catch (IllegalArgumentException e) {

            resultado.reject(
                    "registro.error",
                    e.getMessage());

            return "registro";

        } catch (org.springframework.dao.DataIntegrityViolationException e) {

            resultado.reject(
                    "registro.duplicado",
                    "No se pudo registrar. Verifique sus datos.");

            return "registro";
        }

        try {

            correoService.enviarCorreoActivacion(
                    usuario.getCorreo(),
                    usuario.getNombre(),
                    usuario.getTokenActivacion());

        } catch (MailException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La cuenta fue creada, pero no se pudo "
                    + "enviar el correo de activación. "
                    + "Contacte al administrador.");

            return "redirect:/login";
        }

        redirectAttributes.addFlashAttribute(
                "exito",
                "Registro exitoso. Revise su correo "
                + "electrónico para activar su cuenta.");

        return "redirect:/login";
    }

    @GetMapping("/activar")
    public String activarCuenta(
            @RequestParam("token") String token,
            RedirectAttributes redirectAttributes) {

        boolean activada =
                usuarioService.activarCuenta(token);

        if (activada) {

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Su cuenta fue activada correctamente. "
                    + "Ya puede iniciar sesión.");

        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El enlace de activación no es válido "
                    + "o ya fue utilizado.");
        }

        return "redirect:/login";
    }
}