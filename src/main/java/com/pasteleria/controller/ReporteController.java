
package com.pasteleria.controller;

import com.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final PostreService postreService;

    public ReporteController(PostreService postreService) {

        this.postreService = postreService;
    }

    @GetMapping("/ventas")
    public String mostrarReporteVentas(Model model) {

        List<Object[]> reporte =
                postreService.reporteVentasPorPostre();

        long totalUnidades = 0;

        BigDecimal totalIngresos = BigDecimal.ZERO;

        for (Object[] fila : reporte) {

            if (fila[1] != null) {

                totalUnidades +=
                        ((Number) fila[1]).longValue();
            }

            if (fila[2] != null) {

                totalIngresos = totalIngresos.add(
                        new BigDecimal(fila[2].toString()));
            }
        }

        model.addAttribute("reporte", reporte);

        model.addAttribute("totalUnidades", totalUnidades);

        model.addAttribute("totalIngresos", totalIngresos);

        model.addAttribute("totalPostresVendidos",
                reporte.size());

        return "reportes/ventas";
    }
}
