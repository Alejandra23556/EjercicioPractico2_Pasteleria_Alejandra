package com.pasteleria.service;

import com.pasteleria.domain.Parametro;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ParametroService {

    // LISTAR TODOS LOS PARAMETROS

    List<Parametro> listarParametros();

    // BUSCAR PARAMETRO POR ID

    Optional<Parametro> buscarParametro(Integer idParametro);

    // BUSCAR PARAMETRO POR CLAVE

    Optional<Parametro> buscarPorClave(String clave);

    // GUARDAR O MODIFICAR PARAMETRO

    void guardarParametro(Parametro parametro);

    // ELIMINAR PARAMETRO

    void eliminarParametro(Integer idParametro);

    // OBTENER VALOR DE UN PARAMETRO

    String obtenerValor(String clave);

    // OBTENER VALOR NUMERICO

    BigDecimal obtenerValorDecimal(String clave);

    // OBTENER PORCENTAJE DE IVA

    BigDecimal obtenerPorcentajeIva();

    // OBTENER COSTO DE ENVIO

    BigDecimal obtenerCostoEnvio();
}