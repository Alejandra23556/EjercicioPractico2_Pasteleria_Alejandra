package com.pasteleria.service;

import com.pasteleria.dto.ItemCarrito;
import java.math.BigDecimal;
import java.util.List;

public interface CarritoService {

    // LISTAR PRODUCTOS DEL CARRITO

    List<ItemCarrito> listarItems();

    // AGREGAR PRODUCTO AL CARRITO

    void agregarPostre(Integer idPostre, Integer cantidad);

    // ACTUALIZAR CANTIDAD DE UN PRODUCTO

    void actualizarCantidad(Integer idPostre, Integer cantidad);

    // ELIMINAR PRODUCTO DEL CARRITO

    void eliminarPostre(Integer idPostre);

    // VACIAR CARRITO

    void vaciarCarrito();

    // OBTENER CANTIDAD TOTAL DE PRODUCTOS

    int obtenerCantidadTotal();

    // CALCULAR SUBTOTAL

    BigDecimal calcularSubtotal();

    // OBTENER PORCENTAJE DE IVA

    BigDecimal obtenerPorcentajeIva();

    // CALCULAR IMPUESTO

    BigDecimal calcularImpuesto();

    // CALCULAR COSTO DE ENVIO

    BigDecimal calcularEnvio();

    // CALCULAR TOTAL DEL PEDIDO

    BigDecimal calcularTotal();

    // VERIFICAR SI EL CARRITO ESTA VACIO

    boolean estaVacio();

    // VALIDAR EXISTENCIAS Y ACTUALIZAR PRECIOS

    void validarCarrito();
}