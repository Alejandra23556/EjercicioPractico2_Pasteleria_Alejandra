package com.pasteleria.service.impl;

import com.pasteleria.domain.Postre;
import com.pasteleria.dto.ItemCarrito;
import com.pasteleria.service.CarritoService;
import com.pasteleria.service.ParametroService;
import com.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

@Service
@SessionScope
public class CarritoServiceImpl implements CarritoService {

    private final PostreService postreService;
    private final ParametroService parametroService;

    private final Map<Integer, ItemCarrito> items =
            new LinkedHashMap<>();

    public CarritoServiceImpl(
            PostreService postreService,
            ParametroService parametroService) {

        this.postreService = postreService;
        this.parametroService = parametroService;
    }

    // LISTAR PRODUCTOS DEL CARRITO

    @Override
    public synchronized List<ItemCarrito> listarItems() {

        List<ItemCarrito> resultado = new ArrayList<>();

        for (ItemCarrito item : items.values()) {

            resultado.add(new ItemCarrito(
                    item.getIdPostre(),
                    item.getNombre(),
                    item.getDescripcion(),
                    item.getPrecio(),
                    item.getCantidad(),
                    item.getExistencias()
            ));
        }

        return resultado;
    }

    // AGREGAR PRODUCTO AL CARRITO

    @Override
    public synchronized void agregarPostre(
            Integer idPostre,
            Integer cantidad) {

        validarCantidad(cantidad);

        Postre postre = obtenerPostreDisponible(idPostre);

        ItemCarrito itemExistente = items.get(idPostre);

        long cantidadActual = itemExistente != null
                ? itemExistente.getCantidad()
                : 0;

        long nuevaCantidad = cantidadActual + cantidad;

        if (nuevaCantidad > postre.getExistencias()) {

            throw new IllegalArgumentException(
                    "No hay suficientes existencias de "
                    + postre.getNombre()
            );
        }

        ItemCarrito item = crearItem(
                postre,
                (int) nuevaCantidad
        );

        items.put(idPostre, item);
    }

    // ACTUALIZAR CANTIDAD DE UN PRODUCTO

    @Override
    public synchronized void actualizarCantidad(
            Integer idPostre,
            Integer cantidad) {

        validarCantidad(cantidad);

        if (!items.containsKey(idPostre)) {

            throw new IllegalArgumentException(
                    "El postre no se encuentra en el carrito."
            );
        }

        Postre postre = obtenerPostreDisponible(idPostre);

        if (cantidad > postre.getExistencias()) {

            throw new IllegalArgumentException(
                    "No hay suficientes existencias de "
                    + postre.getNombre()
            );
        }

        items.put(
                idPostre,
                crearItem(postre, cantidad)
        );
    }

    // ELIMINAR PRODUCTO DEL CARRITO

    @Override
    public synchronized void eliminarPostre(
            Integer idPostre) {

        items.remove(idPostre);
    }

    // VACIAR CARRITO

    @Override
    public synchronized void vaciarCarrito() {

        items.clear();
    }

    // OBTENER CANTIDAD TOTAL DE PRODUCTOS

    @Override
    public synchronized int obtenerCantidadTotal() {

        return items.values()
                .stream()
                .mapToInt(ItemCarrito::getCantidad)
                .sum();
    }

    // CALCULAR SUBTOTAL

    @Override
    public synchronized BigDecimal calcularSubtotal() {

        BigDecimal subtotal = BigDecimal.ZERO;

        for (ItemCarrito item : items.values()) {

            subtotal = subtotal.add(
                    item.getSubtotal()
            );
        }

        return subtotal.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }

    // OBTENER PORCENTAJE DE IVA

    @Override
    public BigDecimal obtenerPorcentajeIva() {

        return parametroService.obtenerPorcentajeIva();
    }

    // CALCULAR IMPUESTO

    @Override
    public synchronized BigDecimal calcularImpuesto() {

        if (items.isEmpty()) {

            return BigDecimal.ZERO.setScale(2);
        }

        BigDecimal subtotal = calcularSubtotal();

        BigDecimal porcentajeIva = obtenerPorcentajeIva();

        return subtotal
                .multiply(porcentajeIva)
                .divide(
                        new BigDecimal("100"),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    // CALCULAR COSTO DE ENVIO

    @Override
    public synchronized BigDecimal calcularEnvio() {

        if (items.isEmpty()) {

            return BigDecimal.ZERO.setScale(2);
        }

        return parametroService
                .obtenerCostoEnvio()
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    // CALCULAR TOTAL DEL CARRITO

    @Override
    public synchronized BigDecimal calcularTotal() {

        return calcularSubtotal()
                .add(calcularImpuesto())
                .add(calcularEnvio())
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    // VERIFICAR SI EL CARRITO ESTA VACIO

    @Override
    public synchronized boolean estaVacio() {

        return items.isEmpty();
    }

    // VALIDAR TODOS LOS PRODUCTOS DEL CARRITO

    @Override
    public synchronized void validarCarrito() {

        Map<Integer, ItemCarrito> itemsActualizados =
                new LinkedHashMap<>();

        for (ItemCarrito item : items.values()) {

            validarCantidad(item.getCantidad());

            Postre postre = obtenerPostreDisponible(
                    item.getIdPostre()
            );

            if (item.getCantidad()
                    > postre.getExistencias()) {

                throw new IllegalArgumentException(
                        "No hay suficientes existencias de "
                        + postre.getNombre()
                        + ". Disponibles: "
                        + postre.getExistencias()
                );
            }

            ItemCarrito itemActualizado = crearItem(
                    postre,
                    item.getCantidad()
            );

            itemsActualizados.put(
                    postre.getIdPostre(),
                    itemActualizado
            );
        }

        items.clear();

        items.putAll(itemsActualizados);
    }

    // VALIDAR CANTIDAD

    private void validarCantidad(Integer cantidad) {

        if (cantidad == null || cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }
    }

    // BUSCAR POSTRE DISPONIBLE

    private Postre obtenerPostreDisponible(
            Integer idPostre) {

        if (idPostre == null || idPostre <= 0) {

            throw new IllegalArgumentException(
                    "El identificador del postre no es valido."
            );
        }

        Postre postre = postreService
                .buscarPostre(idPostre)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El postre no existe."
                ));

        if (!postre.isActivo()) {

            throw new IllegalArgumentException(
                    "El postre "
                    + postre.getNombre()
                    + " no esta disponible."
            );
        }

        // CORREGIDO: EXISTENCIAS ES DE TIPO INT

        if (postre.getExistencias() <= 0) {

            throw new IllegalArgumentException(
                    "El postre "
                    + postre.getNombre()
                    + " no tiene existencias."
            );
        }

        if (postre.getPrecio() == null
                || postre.getPrecio().signum() < 0) {

            throw new IllegalArgumentException(
                    "El precio del postre no es valido."
            );
        }

        return postre;
    }

    // CREAR ITEM DEL CARRITO

    private ItemCarrito crearItem(
            Postre postre,
            Integer cantidad) {

        return new ItemCarrito(
                postre.getIdPostre(),
                postre.getNombre(),
                postre.getDescripcion(),
                postre.getPrecio(),
                cantidad,
                postre.getExistencias()
        );
    }
}