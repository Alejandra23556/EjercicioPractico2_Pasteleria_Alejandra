package com.pasteleria.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemCarrito implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer idPostre;

    private String nombre;

    private String descripcion;

    private BigDecimal precio = BigDecimal.ZERO;

    private Integer cantidad = 1;

    private Integer existencias = 0;

    // CONSTRUCTOR VACIO

    public ItemCarrito() {
    }

    // CONSTRUCTOR CON DATOS

    public ItemCarrito(
            Integer idPostre,
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer cantidad,
            Integer existencias) {

        this.idPostre = idPostre;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.cantidad = cantidad;
        this.existencias = existencias;
    }

    // CALCULAR SUBTOTAL DEL PRODUCTO

    public BigDecimal getSubtotal() {

        if (precio == null || cantidad == null) {
            return BigDecimal.ZERO;
        }

        return precio.multiply(
                BigDecimal.valueOf(cantidad)
        );
    }
}