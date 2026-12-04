package com.pasteleria.controller;

import com.pasteleria.service.CarritoService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    // MOSTRAR CARRITO

    @GetMapping({"", "/listado"})
    public String mostrarCarrito(Model model) {

        boolean carritoValido = true;

        BigDecimal porcentajeIva = BigDecimal.ZERO;
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal impuesto = BigDecimal.ZERO;
        BigDecimal envio = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;

        try {

            carritoService.validarCarrito();

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorCarrito", e.getMessage());

            carritoValido = false;
        }

        try {

            subtotal = carritoService.calcularSubtotal();

            porcentajeIva =
                    carritoService.obtenerPorcentajeIva();

            impuesto = carritoService.calcularImpuesto();

            envio = carritoService.calcularEnvio();

            total = subtotal.add(impuesto).add(envio);

        } catch (IllegalArgumentException | IllegalStateException e) {

            model.addAttribute(
                    "errorConfiguracion",
                    "No se pudieron calcular los importes del carrito."
            );

            carritoValido = false;
        }

        model.addAttribute(
                "items",
                carritoService.listarItems()
        );

        model.addAttribute(
                "cantidadTotal",
                carritoService.obtenerCantidadTotal()
        );

        model.addAttribute(
                "carritoVacio",
                carritoService.estaVacio()
        );

        model.addAttribute("carritoValido", carritoValido);
        model.addAttribute("porcentajeIva", porcentajeIva);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("impuesto", impuesto);
        model.addAttribute("envio", envio);
        model.addAttribute("total", total);

        return "carrito/listado";
    }

    // AGREGAR POSTRE AL CARRITO

    @PostMapping("/agregar/{idPostre}")
    public String agregarPostre(
            @PathVariable Integer idPostre,
            @RequestParam(defaultValue = "1") Integer cantidad,
            RedirectAttributes redirectAttributes) {

        try {

            carritoService.agregarPostre(
                    idPostre,
                    cantidad
            );

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Postre agregado correctamente al carrito."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/postres/catalogo";
    }

    // ACTUALIZAR CANTIDAD

    @PostMapping("/actualizar/{idPostre}")
    public String actualizarCantidad(
            @PathVariable Integer idPostre,
            @RequestParam Integer cantidad,
            RedirectAttributes redirectAttributes) {

        try {

            carritoService.actualizarCantidad(
                    idPostre,
                    cantidad
            );

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Cantidad actualizada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/carrito/listado";
    }

    // ELIMINAR POSTRE DEL CARRITO

    @PostMapping("/eliminar/{idPostre}")
    public String eliminarPostre(
            @PathVariable Integer idPostre,
            RedirectAttributes redirectAttributes) {

        carritoService.eliminarPostre(idPostre);

        redirectAttributes.addFlashAttribute(
                "exito",
                "Postre eliminado del carrito."
        );

        return "redirect:/carrito/listado";
    }

    // VACIAR CARRITO

    @PostMapping("/vaciar")
    public String vaciarCarrito(
            RedirectAttributes redirectAttributes) {

        carritoService.vaciarCarrito();

        redirectAttributes.addFlashAttribute(
                "exito",
                "El carrito se ha vaciado correctamente."
        );

        return "redirect:/carrito/listado";
    }
}