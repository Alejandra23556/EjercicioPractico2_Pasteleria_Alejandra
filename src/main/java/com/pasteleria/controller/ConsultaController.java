package com.pasteleria.controller;

import com.pasteleria.domain.Postre;
import com.pasteleria.service.CategoriaPostreService;
import com.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaPostreService;

    public ConsultaController(
            PostreService postreService,
            CategoriaPostreService categoriaPostreService) {

        this.postreService = postreService;
        this.categoriaPostreService = categoriaPostreService;
    }

    // PAGINA PRINCIPAL DE CONSULTAS

    @GetMapping("/postres")
    public String mostrarConsultas(
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(required = false) String consulta,
            Model model) {

        // CARGAR CATEGORIAS ACTIVAS

        model.addAttribute(
                "categoriasPostre",
                categoriaPostreService.listarCategoriasPostre(true)
        );

        // VARIABLES PARA LOS RESULTADOS

        List<Postre> resultadosCategoria = List.of();

        List<Postre> resultadosPrecio = List.of();

        boolean consultaCategoriaRealizada = false;

        boolean consultaPrecioRealizada = false;

        // CONSULTA DERIVADA POR CATEGORIA

        if ("categoria".equals(consulta)) {

            consultaCategoriaRealizada = true;

            if (idCategoria == null || idCategoria <= 0) {

                model.addAttribute(
                        "errorCategoria",
                        "Debe seleccionar una categoria."
                );

            } else {

                resultadosCategoria =
                        postreService.buscarPorCategoria(
                                idCategoria
                        );
            }
        }

        // CONSULTA JPQL POR RANGO DE PRECIOS

        if ("precio".equals(consulta)) {

            consultaPrecioRealizada = true;

            if (precioMin == null || precioMax == null) {

                model.addAttribute(
                        "errorPrecio",
                        "Debe indicar ambos precios."
                );

            } else if (precioMin.signum() < 0
                    || precioMax.signum() < 0) {

                model.addAttribute(
                        "errorPrecio",
                        "Los precios no pueden ser negativos."
                );

            } else if (precioMin.compareTo(precioMax) > 0) {

                model.addAttribute(
                        "errorPrecio",
                        "El precio minimo no puede ser mayor "
                        + "que el precio maximo."
                );

            } else {

                resultadosPrecio =
                        postreService
                                .buscarDisponiblesPorRangoPrecio(
                                        precioMin,
                                        precioMax
                                );
            }
        }

        // RESULTADOS DE LA CONSULTA POR CATEGORIA

        model.addAttribute(
                "resultadosCategoria",
                resultadosCategoria
        );

        model.addAttribute(
                "totalCategoria",
                resultadosCategoria.size()
        );

        model.addAttribute(
                "consultaCategoriaRealizada",
                consultaCategoriaRealizada
        );

        // RESULTADOS DE LA CONSULTA POR PRECIO

        model.addAttribute(
                "resultadosPrecio",
                resultadosPrecio
        );

        model.addAttribute(
                "totalPrecio",
                resultadosPrecio.size()
        );

        model.addAttribute(
                "consultaPrecioRealizada",
                consultaPrecioRealizada
        );

        // CONSERVAR LOS VALORES DE LOS FORMULARIOS

        model.addAttribute("idCategoria", idCategoria);

        model.addAttribute("precioMin", precioMin);

        model.addAttribute("precioMax", precioMax);

        return "consultas/postres";
    }

    // CONSULTA SQL NATIVA - REPORTE ADMINISTRATIVO

    @GetMapping("/reporte")
    public String mostrarReporteVentas(Model model) {

        List<Object[]> ventas =
                postreService.reporteVentasPorPostre();

        long totalUnidades = 0;

        BigDecimal totalIngresos = BigDecimal.ZERO;

        for (Object[] fila : ventas) {

            if (fila[1] != null) {

                totalUnidades +=
                        ((Number) fila[1]).longValue();
            }

            if (fila[2] != null) {

                totalIngresos = totalIngresos.add(
                        new BigDecimal(fila[2].toString())
                );
            }
        }

        model.addAttribute("ventas", ventas);

        model.addAttribute(
                "totalUnidades",
                totalUnidades
        );

        model.addAttribute(
                "totalIngresos",
                totalIngresos
        );

        return "reportes/ventas";
    }
}