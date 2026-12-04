package com.pasteleria.controller;

import com.pasteleria.domain.Parametro;
import com.pasteleria.service.ParametroService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/parametros")
public class ParametroController {

    private final ParametroService parametroService;

    public ParametroController(ParametroService parametroService) {
        this.parametroService = parametroService;
    }

    // LISTAR PARAMETROS

    @GetMapping("/listado")
    public String listarParametros(Model model) {

        var parametros = parametroService.listarParametros();

        model.addAttribute("parametros", parametros);
        model.addAttribute("totalParametros", parametros.size());

        return "parametros/listado";
    }

    // CREAR NUEVO PARAMETRO

    @GetMapping("/nuevo")
    public String nuevoParametro(Model model) {

        model.addAttribute("parametro", new Parametro());

        return "parametros/modifica";
    }

    // MODIFICAR PARAMETRO

    @GetMapping("/modificar/{idParametro}")
    public String modificarParametro(
            @PathVariable Integer idParametro,
            Model model,
            RedirectAttributes redirectAttributes) {

        var parametroEncontrado =
                parametroService.buscarParametro(idParametro);

        if (parametroEncontrado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El parametro no existe."
            );

            return "redirect:/parametros/listado";
        }

        model.addAttribute(
                "parametro",
                parametroEncontrado.get()
        );

        return "parametros/modifica";
    }

    // GUARDAR PARAMETRO

    @PostMapping("/guardar")
    public String guardarParametro(
            @Valid @ModelAttribute("parametro") Parametro parametro,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "parametros/modifica";
        }

        try {

            parametroService.guardarParametro(parametro);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Parametro guardado correctamente."
            );

            return "redirect:/parametros/listado";

        } catch (IllegalArgumentException e) {

            resultado.reject(
                    "parametro.error",
                    e.getMessage()
            );

        } catch (DataIntegrityViolationException e) {

            resultado.reject(
                    "parametro.error",
                    "No se pudo guardar el parametro. Verifique los datos."
            );
        }

        return "parametros/modifica";
    }

    // ELIMINAR PARAMETRO

    @PostMapping("/eliminar/{idParametro}")
    public String eliminarParametro(
            @PathVariable Integer idParametro,
            RedirectAttributes redirectAttributes) {

        try {

            parametroService.eliminarParametro(idParametro);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Parametro eliminado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se puede eliminar el parametro porque tiene registros asociados."
            );
        }

        return "redirect:/parametros/listado";
    }
}