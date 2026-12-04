package com.pasteleria.controller;

import com.pasteleria.domain.CategoriaPostre;
import com.pasteleria.service.CategoriaPostreService;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaPostreController {

    private final CategoriaPostreService categoriaPostreService;
    private final MessageSource messageSource;

    public CategoriaPostreController(CategoriaPostreService categoriaPostreService,
            MessageSource messageSource) {
        this.categoriaPostreService = categoriaPostreService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String mostrarCategorias(Model model) {
        var categoriasPostre = categoriaPostreService.listarCategoriasPostre(false);
        model.addAttribute("categoriasPostre", categoriasPostre);
        model.addAttribute("totalCategoriasPostre", categoriasPostre.size());
        model.addAttribute("categoriaPostre", new CategoriaPostre());
        return "categorias/listado";
    }

    @PostMapping("/guardar")
    public String guardarCategoria(@Valid CategoriaPostre categoriaPostre, BindingResult resultado,
            RedirectAttributes redirectAttributes, Locale locale) {
        if (resultado.hasErrors()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("categoria.error.datos", null, locale));
            return "redirect:/categorias/listado";
        }
        categoriaPostreService.guardarCategoriaPostre(categoriaPostre);
        redirectAttributes.addFlashAttribute("exito",
                messageSource.getMessage("categoria.guardada", null, locale));
        return "redirect:/categorias/listado";
    }

    @PostMapping("/eliminar/{idCategoria}")
    public String eliminarCategoria(@PathVariable Integer idCategoria,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            categoriaPostreService.eliminarCategoriaPostre(idCategoria);
            redirectAttributes.addFlashAttribute("exito",
                    messageSource.getMessage("categoria.eliminada", null, locale));
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("categoria.error.eliminar", null, locale));
        }
        return "redirect:/categorias/listado";
    }

    @GetMapping("/modificar/{idCategoria}")
    public String editarCategoria(@PathVariable Integer idCategoria, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        var categoriaEncontrada = categoriaPostreService.buscarCategoriaPostre(idCategoria);
        if (categoriaEncontrada.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("categoria.noEncontrada", null, locale));
            return "redirect:/categorias/listado";
        }
        model.addAttribute("categoriaPostre", categoriaEncontrada.get());
        return "categorias/modifica";
    }
}