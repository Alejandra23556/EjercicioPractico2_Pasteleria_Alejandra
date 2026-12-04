
package com.pasteleria.controller;

import com.pasteleria.domain.Postre;
import com.pasteleria.service.CategoriaPostreService;
import com.pasteleria.service.PostreService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/postres")
public class PostreController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaPostreService;
    private final MessageSource messageSource;

    public PostreController(
            PostreService postreService,
            CategoriaPostreService categoriaPostreService,
            MessageSource messageSource) {

        this.postreService = postreService;
        this.categoriaPostreService = categoriaPostreService;
        this.messageSource = messageSource;
    }

    // CATALOGO PUBLICO CON FILTROS

    @GetMapping("/catalogo")
    public String mostrarCatalogo(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            Model model) {

        if (nombre != null) {
            nombre = nombre.trim();

            if (nombre.isEmpty()) {
                nombre = null;
            }
        }

        List<Postre> postres;

        boolean rangoInvalido =
                (precioMin != null && precioMin.signum() < 0)
                || (precioMax != null && precioMax.signum() < 0)
                || (precioMin != null && precioMax != null
                && precioMin.compareTo(precioMax) > 0);

        if (rangoInvalido) {

            model.addAttribute("error",
                    "Ingrese un rango de precios válido.");

            postres = List.of();

        } else if (nombre == null
                && idCategoria == null
                && precioMin == null
                && precioMax == null) {

            postres = postreService.listarPostres(true);

        } else if (nombre != null
                && idCategoria == null
                && precioMin == null
                && precioMax == null) {

            postres = postreService.buscarPorNombre(nombre);

        } else if (nombre == null
                && idCategoria != null
                && precioMin == null
                && precioMax == null) {

            postres = postreService.buscarPorCategoria(
                    idCategoria);

        } else if (nombre == null
                && idCategoria == null
                && precioMin != null
                && precioMax != null) {

            postres = postreService
                    .buscarDisponiblesPorRangoPrecio(
                            precioMin, precioMax);

        } else {

            postres = postreService.buscarConFiltros(
                    nombre,
                    idCategoria,
                    precioMin,
                    precioMax);
        }

        model.addAttribute("postres", postres);
        model.addAttribute("totalPostres", postres.size());

        model.addAttribute("categoriasPostre",
                categoriaPostreService
                        .listarCategoriasPostre(true));

        model.addAttribute("nombre", nombre);
        model.addAttribute("idCategoria", idCategoria);
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);

        return "postres/catalogo";
    }

    // LISTADO ADMINISTRATIVO

    @GetMapping("/listado")
    public String mostrarPostres(Model model) {

        var postres = postreService.listarPostres(false);

        model.addAttribute("postres", postres);
        model.addAttribute("totalPostres", postres.size());

        model.addAttribute("categoriasPostre",
                categoriaPostreService
                        .listarCategoriasPostre(true));

        model.addAttribute("postre", new Postre());

        return "postres/listado";
    }

    // GUARDAR POSTRE

    @PostMapping("/guardar")
    public String guardarPostre(
            @Valid Postre postre,
            BindingResult resultado,
            RedirectAttributes redirectAttributes,
            Locale locale) {

        if (resultado.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    messageSource.getMessage(
                            "postre.error.datos",
                            null,
                            locale));

            return "redirect:/postres/listado";
        }

        postreService.guardarPostre(postre);

        redirectAttributes.addFlashAttribute(
                "exito",
                messageSource.getMessage(
                        "postre.guardado",
                        null,
                        locale));

        return "redirect:/postres/listado";
    }

    // ELIMINAR POSTRE

    @PostMapping("/eliminar/{idPostre}")
    public String eliminarPostre(
            @PathVariable Integer idPostre,
            RedirectAttributes redirectAttributes,
            Locale locale) {

        try {

            postreService.eliminarPostre(idPostre);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    messageSource.getMessage(
                            "postre.eliminado",
                            null,
                            locale));

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    messageSource.getMessage(
                            "postre.error.eliminar",
                            null,
                            locale));
        }

        return "redirect:/postres/listado";
    }

    // MODIFICAR POSTRE

    @GetMapping("/modificar/{idPostre}")
    public String editarPostre(
            @PathVariable Integer idPostre,
            Model model,
            RedirectAttributes redirectAttributes,
            Locale locale) {

        var postreEncontrado =
                postreService.buscarPostre(idPostre);

        if (postreEncontrado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    messageSource.getMessage(
                            "postre.noEncontrado",
                            null,
                            locale));

            return "redirect:/postres/listado";
        }

        model.addAttribute(
                "postre",
                postreEncontrado.get());

        model.addAttribute(
                "categoriasPostre",
                categoriaPostreService
                        .listarCategoriasPostre(true));

        return "postres/modifica";
    }
}
