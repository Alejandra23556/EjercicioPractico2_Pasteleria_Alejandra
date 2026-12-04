package com.pasteleria.controller;

import com.pasteleria.domain.Pedido;
import com.pasteleria.service.CarritoService;
import com.pasteleria.service.PedidoService;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

@Controller
public class PedidoController {

    private final PedidoService pedidoService;
    private final CarritoService carritoService;

    public PedidoController(
            PedidoService pedidoService,
            CarritoService carritoService) {

        this.pedidoService = pedidoService;
        this.carritoService = carritoService;
    }

    // CONFIRMAR PEDIDO DEL CARRITO

    @PostMapping("/carrito/confirmar")
    public String confirmarPedido(
            Principal principal,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        synchronized (WebUtils.getSessionMutex(session)) {

            try {

                // VALIDAR QUE EL CARRITO NO ESTE VACIO

                if (carritoService.estaVacio()) {

                    redirectAttributes.addFlashAttribute(
                            "error",
                            "El carrito esta vacio."
                    );

                    return "redirect:/carrito/listado";
                }

                // VALIDAR PRECIOS Y EXISTENCIAS

                carritoService.validarCarrito();

                // GUARDAR PEDIDO EN MYSQL

                Pedido pedido = pedidoService.confirmarPedido(
                        principal.getName(),
                        carritoService.listarItems()
                );

                // VACIAR CARRITO DESPUES DE GUARDAR

                carritoService.vaciarCarrito();

                redirectAttributes.addFlashAttribute(
                        "exito",
                        "Pedido registrado correctamente."
                );

                // MOSTRAR DETALLE DEL PEDIDO

                return "redirect:/pedidos/mis-pedidos/"
                        + pedido.getIdPedido();

            } catch (IllegalArgumentException
                    | IllegalStateException e) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        e.getMessage()
                );

            } catch (DataAccessException
                    | TransactionException e) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "No se pudo registrar el pedido. "
                        + "Intente nuevamente."
                );
            }

            return "redirect:/carrito/listado";
        }
    }

    // MOSTRAR HISTORIAL DE PEDIDOS

    @GetMapping("/pedidos/mis-pedidos")
    public String mostrarMisPedidos(
            Principal principal,
            Model model) {

        var pedidos = pedidoService.listarPedidosPorUsuario(
                principal.getName()
        );

        model.addAttribute("pedidos", pedidos);

        model.addAttribute(
                "totalPedidos",
                pedidos.size()
        );

        return "pedidos/listado";
    }

    // MOSTRAR DETALLE DE UN PEDIDO

    @GetMapping("/pedidos/mis-pedidos/{idPedido}")
    public String mostrarDetallePedido(
            @PathVariable Integer idPedido,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        var pedidoEncontrado =
                pedidoService.buscarPedidoPorUsuario(
                        idPedido,
                        principal.getName()
                );

        if (pedidoEncontrado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El pedido no existe o no tiene "
                    + "permisos para consultarlo."
            );

            return "redirect:/pedidos/mis-pedidos";
        }

        model.addAttribute(
                "pedido",
                pedidoEncontrado.get()
        );

        return "pedidos/detalle";
    }
}