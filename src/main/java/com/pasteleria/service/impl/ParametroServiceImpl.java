package com.pasteleria.service.impl;

import com.pasteleria.domain.Parametro;
import com.pasteleria.repository.ParametroRepository;
import com.pasteleria.service.ParametroService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParametroServiceImpl implements ParametroService {

    private final ParametroRepository parametroRepository;

    public ParametroServiceImpl(
            ParametroRepository parametroRepository) {

        this.parametroRepository = parametroRepository;
    }

    // LISTAR PARAMETROS

    @Override
    @Transactional(readOnly = true)
    public List<Parametro> listarParametros() {
        return parametroRepository.findAll();
    }

    // BUSCAR PARAMETRO POR ID

    @Override
    @Transactional(readOnly = true)
    public Optional<Parametro> buscarParametro(Integer idParametro) {
        return parametroRepository.findById(idParametro);
    }

    // BUSCAR PARAMETRO POR CLAVE

    @Override
    @Transactional(readOnly = true)
    public Optional<Parametro> buscarPorClave(String clave) {
        return parametroRepository.findByClave(clave);
    }

    // GUARDAR O MODIFICAR PARAMETRO

    @Override
    @Transactional
    public void guardarParametro(Parametro parametro) {

        if (parametro.getClave() == null
                || parametro.getClave().isBlank()) {

            throw new IllegalArgumentException(
                    "La clave es obligatoria."
            );
        }

        if (parametro.getValor() == null
                || parametro.getValor().isBlank()) {

            throw new IllegalArgumentException(
                    "El valor es obligatorio."
            );
        }

        String clave = parametro.getClave()
                .trim()
                .toUpperCase(Locale.ROOT);

        String valor = parametro.getValor().trim();

        // PROTEGER CLAVES ESENCIALES

        if (parametro.getIdParametro() != null) {

            Parametro existente = parametroRepository
                    .findById(parametro.getIdParametro())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El parametro no existe."
                    ));

            if (esParametroEsencial(existente.getClave())
                    && !existente.getClave().equals(clave)) {

                throw new IllegalArgumentException(
                        "No puede cambiar la clave de un parametro esencial."
                );
            }
        }

        // VALIDAR CLAVES DUPLICADAS

        Optional<Parametro> duplicado =
                parametroRepository.findByClave(clave);

        if (duplicado.isPresent()
                && !duplicado.get().getIdParametro()
                        .equals(parametro.getIdParametro())) {

            throw new IllegalArgumentException(
                    "Ya existe un parametro con esa clave."
            );
        }

        // VALIDAR PORCENTAJE DE IVA

        if ("IVA_PORCENTAJE".equals(clave)) {

            BigDecimal iva = convertirDecimal(valor);

            if (iva.compareTo(BigDecimal.ZERO) < 0
                    || iva.compareTo(new BigDecimal("100")) > 0) {

                throw new IllegalArgumentException(
                        "El IVA debe estar entre 0 y 100."
                );
            }
        }

        // VALIDAR COSTO DE ENVIO

        if ("COSTO_ENVIO".equals(clave)) {

            BigDecimal envio = convertirDecimal(valor);

            if (envio.compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "El costo de envio no puede ser negativo."
                );
            }
        }

        parametro.setClave(clave);
        parametro.setValor(valor);

        parametroRepository.save(parametro);
    }

    // ELIMINAR PARAMETRO

    @Override
    @Transactional
    public void eliminarParametro(Integer idParametro) {

        Parametro parametro = parametroRepository
                .findById(idParametro)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El parametro no existe."
                ));

        if (esParametroEsencial(parametro.getClave())) {

            throw new IllegalArgumentException(
                    "No puede eliminar un parametro esencial del sistema."
            );
        }

        parametroRepository.delete(parametro);
    }

    // OBTENER VALOR DE TEXTO

    @Override
    @Transactional(readOnly = true)
    public String obtenerValor(String clave) {

        return parametroRepository.findByClave(clave)
                .map(Parametro::getValor)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el parametro: " + clave
                ));
    }

    // OBTENER VALOR DECIMAL

    @Override
    @Transactional(readOnly = true)
    public BigDecimal obtenerValorDecimal(String clave) {

        return convertirDecimal(obtenerValor(clave));
    }

    // OBTENER PORCENTAJE DE IVA

    @Override
    @Transactional(readOnly = true)
    public BigDecimal obtenerPorcentajeIva() {

        BigDecimal iva = obtenerValorDecimal("IVA_PORCENTAJE");

        if (iva.compareTo(BigDecimal.ZERO) < 0
                || iva.compareTo(new BigDecimal("100")) > 0) {

            throw new IllegalStateException(
                    "El porcentaje de IVA configurado no es valido."
            );
        }

        return iva;
    }

    // OBTENER COSTO DE ENVIO

    @Override
    @Transactional(readOnly = true)
    public BigDecimal obtenerCostoEnvio() {

        BigDecimal envio = obtenerValorDecimal("COSTO_ENVIO");

        if (envio.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalStateException(
                    "El costo de envio configurado no es valido."
            );
        }

        return envio;
    }

    // METODOS AUXILIARES

    private boolean esParametroEsencial(String clave) {

        return "IVA_PORCENTAJE".equals(clave)
                || "COSTO_ENVIO".equals(clave);
    }

    private BigDecimal convertirDecimal(String valor) {

        try {

            return new BigDecimal(valor.trim());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "El valor debe ser un numero valido."
            );
        }
    }
}