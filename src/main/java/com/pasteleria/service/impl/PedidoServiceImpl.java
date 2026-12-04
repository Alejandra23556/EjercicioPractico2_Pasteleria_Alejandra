package com.pasteleria.service.impl;

import com.pasteleria.domain.DetallePedido;
import com.pasteleria.domain.Pedido;
import com.pasteleria.domain.Postre;
import com.pasteleria.domain.Usuario;
import com.pasteleria.dto.ItemCarrito;
import com.pasteleria.repository.PedidoRepository;
import com.pasteleria.repository.PostreRepository;
import com.pasteleria.repository.UsuarioRepository;
import com.pasteleria.service.ParametroService;
import com.pasteleria.service.PedidoService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PostreRepository postreRepository;
    private final UsuarioRepository usuarioRepository;
    private final ParametroService parametroService;

    public PedidoServiceImpl(
            PedidoRepository pedidoRepository,
            PostreRepository postreRepository,
            UsuarioRepository usuarioRepository,
            ParametroService parametroService) {

        this.pedidoRepository = pedidoRepository;
        this.postreRepository = postreRepository;
        this.usuarioRepository = usuarioRepository;
        this.parametroService = parametroService;
    }

    // CONFIRMAR PEDIDO

    @Override
    @Transactional
    public Pedido confirmarPedido(
            String username,
            List<ItemCarrito> items) {

        // VALIDAR CARRITO

        if (items == null || items.isEmpty()) {

            throw new IllegalArgumentException(
                    "El carrito esta vacio."
            );
        }

        // VALIDAR USUARIO

        if (username == null || username.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe iniciar sesion para realizar un pedido."
            );
        }

        // BUSCAR USUARIO

        Usuario usuario = usuarioRepository
                .findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe."
                ));

        // VALIDAR ESTADO DEL USUARIO

        if (!usuario.isActivo()) {

            throw new IllegalArgumentException(
                    "La cuenta no esta activa."
            );
        }

        // VALIDAR ROL DEL USUARIO

        boolean esCliente = usuario.getRoles()
                .stream()
                .anyMatch(rol ->
                        "CLIENTE".equals(rol.getNombre())
                );

        if (!esCliente) {

            throw new IllegalArgumentException(
                    "El usuario no tiene permisos para comprar."
            );
        }

        // AGRUPAR Y ORDENAR PRODUCTOS

        Map<Integer, Integer> cantidades = new TreeMap<>();

        for (ItemCarrito item : items) {

            if (item == null
                    || item.getIdPostre() == null
                    || item.getIdPostre() <= 0
                    || item.getCantidad() == null
                    || item.getCantidad() <= 0) {

                throw new IllegalArgumentException(
                        "El carrito contiene datos invalidos."
                );
            }

            try {

                cantidades.merge(
                        item.getIdPostre(),
                        item.getCantidad(),
                        Math::addExact
                );

            } catch (ArithmeticException e) {

                throw new IllegalArgumentException(
                        "La cantidad de productos es demasiado alta."
                );
            }
        }

        // CREAR PEDIDO

        Pedido pedido = new Pedido();

        pedido.setUsuario(usuario);

        pedido.setFecha(LocalDateTime.now());

        pedido.setEstado(Pedido.Estado.Activo);

        BigDecimal subtotal = BigDecimal.ZERO;

        // PROCESAR PRODUCTOS DEL CARRITO

        for (Map.Entry<Integer, Integer> entrada
                : cantidades.entrySet()) {

            Integer idPostre = entrada.getKey();

            Integer cantidad = entrada.getValue();

            // BLOQUEAR REGISTRO DEL POSTRE

            Postre postre = postreRepository
                    .buscarParaPedido(idPostre)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Uno de los postres ya no existe."
                    ));

            // VALIDAR DISPONIBILIDAD

            if (!postre.isActivo()) {

                throw new IllegalArgumentException(
                        "El postre "
                        + postre.getNombre()
                        + " no esta disponible."
                );
            }

            // VALIDAR EXISTENCIAS
            // CORREGIDO: EXISTENCIAS ES DE TIPO INT

            if (postre.getExistencias() < cantidad) {

                throw new IllegalArgumentException(
                        "No hay suficientes existencias de "
                        + postre.getNombre()
                        + ". Disponibles: "
                        + postre.getExistencias()
                );
            }

            // OBTENER PRECIO ACTUAL DESDE MYSQL

            BigDecimal precio = postre.getPrecio();

            if (precio == null || precio.signum() < 0) {

                throw new IllegalArgumentException(
                        "El precio del postre no es valido."
                );
            }

            // CALCULAR SUBTOTAL DEL PRODUCTO

            BigDecimal subtotalProducto = precio.multiply(
                    BigDecimal.valueOf(cantidad)
            );

            subtotal = subtotal.add(subtotalProducto);

            // CREAR DETALLE DEL PEDIDO

            DetallePedido detalle = new DetallePedido();

            detalle.setPedido(pedido);

            detalle.setPostre(postre);

            detalle.setCantidad(cantidad);

            detalle.setPrecioHistorico(precio);

            pedido.getDetalles().add(detalle);

            // DESCONTAR EXISTENCIAS

            postre.setExistencias(
                    postre.getExistencias() - cantidad
            );

            postreRepository.save(postre);
        }

        // CALCULAR SUBTOTAL

        subtotal = subtotal.setScale(
                2,
                RoundingMode.HALF_UP
        );

        // OBTENER IVA DESDE PARAMETROS

        BigDecimal porcentajeIva =
                parametroService.obtenerPorcentajeIva();

        // CALCULAR IMPUESTO

        BigDecimal impuesto = subtotal
                .multiply(porcentajeIva)
                .divide(
                        new BigDecimal("100"),
                        2,
                        RoundingMode.HALF_UP
                );

        // OBTENER COSTO DE ENVIO DESDE PARAMETROS

        BigDecimal envio =
                parametroService.obtenerCostoEnvio()
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        );

        // CALCULAR TOTAL

        BigDecimal total = subtotal
                .add(impuesto)
                .add(envio)
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );

        // ASIGNAR IMPORTES AL PEDIDO

        pedido.setSubtotal(subtotal);

        pedido.setImpuesto(impuesto);

        pedido.setEnvio(envio);

        pedido.setTotal(total);

        // GUARDAR PEDIDO Y DETALLES

        return pedidoRepository.save(pedido);
    }

    // LISTAR PEDIDOS DEL CLIENTE

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosPorUsuario(
            String username) {

        return pedidoRepository
                .findByUsuarioUsernameOrderByFechaDesc(
                        username
                );
    }

    // CONSULTAR DETALLE DE UN PEDIDO DEL CLIENTE

    @Override
    @Transactional(readOnly = true)
    public Optional<Pedido> buscarPedidoPorUsuario(
            Integer idPedido,
            String username) {

        return pedidoRepository.buscarPedidoPorUsuario(
                idPedido,
                username
        );
    }
}