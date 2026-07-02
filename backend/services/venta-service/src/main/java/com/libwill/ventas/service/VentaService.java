package com.libwill.ventas.service;

import com.libwill.ventas.dto.*;
import com.libwill.ventas.entity.*;
import com.libwill.ventas.exception.*;
import com.libwill.ventas.repository.CompensacionPendienteRepository;
import com.libwill.ventas.repository.VentaRepository;
import com.libwill.ventas.security.UsuarioAutenticado;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class VentaService {
    private static final BigDecimal IGV_RATE = new BigDecimal("0.18");
    private static final long RESERVA_ONLINE_HORAS = 1L;
    private final VentaRepository ventaRepository;
    private final ExternalServiceFacade external;
    private final TransactionTemplate transactionTemplate;
    private final AuditoriaClientService auditoria;
    private final AsignacionVendedorService asignacionVendedorService;
    private final org.springframework.beans.factory.ObjectProvider<ComprobanteService> comprobanteServiceProvider;
    private final CompensacionPendienteRepository compensacionRepository;
    private final VentaOperationalMetrics metrics;
    private final OutboxService outbox;

    @Value("${libwill.ventas.compensaciones.max-intentos:5}")
    private int compensacionMaxIntentos = 5;
    @Value("${libwill.ventas.compensaciones.backoff-base-seconds:60}")
    private long compensacionBackoffBaseSeconds = 60;
    @Value("${libwill.ventas.compensaciones.backoff-max-seconds:900}")
    private long compensacionBackoffMaxSeconds = 900;

    public VentaResponse crear(CrearVentaRequest request) {
        return crear(request, null);
    }

    public VentaResponse crear(CrearVentaRequest request, Authentication authentication) {
        String operacionId = resolveOperacionId(request.operacionId());
        Optional<Venta> existente = transactionTemplate.execute(status -> ventaRepository.findByOperacionId(operacionId));
        if (existente.isPresent()) {
            return validarVentaExistenteParaIdempotencia(existente.get());
        }
        CanalVenta canalVenta = request.canalVenta() == null ? CanalVenta.FISICA : request.canalVenta();
        if (canalVenta == CanalVenta.ONLINE && authentication != null && authentication.getAuthorities().stream().anyMatch(a -> "ROLE_REPARTIDOR".equals(a.getAuthority()))) {
            throw new AccessDeniedException("Un repartidor no puede operar como comprador");
        }
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        validarRolParaCanal(canalVenta, usuario);
        if (request.tiendaId() == null) {
            throw new BusinessException("El tiendaId es obligatorio");
        }
        validarAlcanceCreacion(canalVenta, request, usuario);
        TiendaResumenResponse tienda = external.validarTiendaParaVenta(request.tiendaId());
        validarCanalYTienda(canalVenta, tienda, request.terminalId());
        if (request.clienteId() != null) {
            external.obtenerCliente(request.clienteId());
        }
        LocalDateTime now = LocalDateTime.now();
        Venta venta = Venta.builder()
                .operacionId(operacionId)
                .clienteId(request.clienteId())
                .tiendaId(request.tiendaId())
                .terminalId(request.terminalId())
                .vendedorId(canalVenta == CanalVenta.FISICA ? usuario.usuarioId() : null)
                .creadoPorUsuarioId(usuario.usuarioId())
                .tipoCliente(request.clienteId() == null ? TipoCliente.INVITADO : TipoCliente.REGISTRADO)
                .fechaVenta(now)
                .canalVenta(canalVenta)
                .estadoPago(EstadoPago.PENDIENTE)
                .fechaPago(null)
                .fechaExpiracionReserva(canalVenta == CanalVenta.ONLINE ? now.plusHours(RESERVA_ONLINE_HORAS) : null)
                .metodoPago(request.metodoPago())
                .estado(EstadoVenta.REGISTRADA)
                .observacion(request.observacion())
                .subtotal(BigDecimal.ZERO).igv(BigDecimal.ZERO).total(BigDecimal.ZERO)
                .build();
        BigDecimal subtotal = BigDecimal.ZERO;
        List<ItemVentaPreparado> itemsPreparados = prepararItems(request.items());
        for (ItemVentaPreparado itemRequest : itemsPreparados) {
            ProductoResumenResponse producto = external.obtenerProducto(itemRequest.productoId());
            validarProductoParaCanal(canalVenta, producto);
            StockResponse stock = external.obtenerStock(request.tiendaId(), itemRequest.productoId());
            if (stock.disponibilidadEfectiva() < itemRequest.cantidad()) {
                throw new BusinessException("Stock insuficiente para producto " + itemRequest.productoId() + " en tienda " + request.tiendaId());
            }
            BigDecimal itemSubtotal = producto.precioMinorista().multiply(BigDecimal.valueOf(itemRequest.cantidad())).setScale(2, RoundingMode.HALF_UP);
            venta.agregarItem(VentaItem.builder()
                    .lineaId(itemRequest.lineaId())
                    .productoId(producto.id()).nombreProductoSnapshot(producto.nombre())
                    .cantidad(itemRequest.cantidad()).precioUnitario(producto.precioMinorista()).subtotal(itemSubtotal)
                    .build());
            subtotal = subtotal.add(itemSubtotal);
        }
        BigDecimal igv = subtotal.multiply(IGV_RATE).setScale(2, RoundingMode.HALF_UP);
        venta.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        venta.setIgv(igv);
        venta.setTotal(subtotal.add(igv).setScale(2, RoundingMode.HALF_UP));

        Venta ventaRegistrada = transactionTemplate.execute(status -> ventaRepository.save(venta));
        auditarVenta("VENTA_REGISTRADA", ventaRegistrada, usuario, null, EstadoVenta.REGISTRADA.name(), "EXITOSO", null);
        List<VentaItem> lineasProcesadas = new ArrayList<>();
        try {
            procesarInventarioCreacion(ventaRegistrada, canalVenta, lineasProcesadas);
            Venta ventaFinal = transactionTemplate.execute(status -> {
                if (canalVenta == CanalVenta.ONLINE) {
                    Long vendedorAsignado = asignacionVendedorService.siguiente(ventaRegistrada.getTiendaId());
                    ventaRegistrada.setVendedorAsignadoId(vendedorAsignado);
                    ventaRegistrada.setFechaAsignacionVendedor(vendedorAsignado == null ? null : LocalDateTime.now());
                    ventaRegistrada.setEstado(EstadoVenta.PENDIENTE_PAGO);
                    ventaRegistrada.setEstadoPago(EstadoPago.PENDIENTE);
                    ventaRegistrada.setFechaPago(null);
                } else {
                    ventaRegistrada.setEstado(EstadoVenta.CONFIRMADA);
                    ventaRegistrada.setEstadoPago(EstadoPago.PAGADO);
                    ventaRegistrada.setFechaPago(LocalDateTime.now());
                }
                return ventaRepository.save(ventaRegistrada);
            });
            auditarVenta("VENTA_CREADA", ventaFinal, usuario, EstadoVenta.REGISTRADA.name(), ventaFinal.getEstado().name(), "EXITOSO", null);
            outbox.registrar("VENTA", ventaFinal.getId(), "VENTA_CREADA", DomainEventPayload.of(
                    "ventaId", ventaFinal.getId(),
                    "operacionId", ventaFinal.getOperacionId(),
                    "tiendaId", ventaFinal.getTiendaId(),
                    "canalVenta", ventaFinal.getCanalVenta(),
                    "estado", ventaFinal.getEstado()
            ));
            if (canalVenta == CanalVenta.FISICA) {
                generarComprobanteAutomatico(ventaFinal, TipoComprobante.TICKET, "COMPROBANTE-FISICA-" + ventaFinal.getOperacionId());
            }
            return toResponse(ventaFinal);
        } catch (RuntimeException ex) {
            boolean compensacionCompleta = compensarInventarioCreacion(ventaRegistrada, canalVenta, lineasProcesadas);
            transactionTemplate.executeWithoutResult(status -> {
                ventaRegistrada.setEstado(compensacionCompleta ? EstadoVenta.FALLIDA : EstadoVenta.COMPENSACION_PENDIENTE);
                ventaRegistrada.setEstadoPago(EstadoPago.FALLIDO);
                ventaRegistrada.setMotivoAnulacion("Error procesando inventario durante la creacion de venta");
                ventaRegistrada.setFechaAnulacion(LocalDateTime.now());
                ventaRepository.save(ventaRegistrada);
            });
            metrics.ventaFallida();
            auditarVenta("VENTA_FALLIDA_INVENTARIO", ventaRegistrada, usuario, EstadoVenta.REGISTRADA.name(), ventaRegistrada.getEstado().name(), "FALLIDO", ex.getMessage());
            throw new BusinessException("No se pudo registrar la venta porque fallo la operacion de inventario: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listar() {
        return ventaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CompensacionPendienteResponse> listarCompensacionesPendientes(Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (!usuario.admin() && !usuario.adminTienda()) {
            throw new AccessDeniedException("No tiene permisos para consultar compensaciones pendientes");
        }
        return compensacionRepository.findByEstado(EstadoCompensacion.PENDIENTE).stream()
                .filter(compensacion -> usuario.admin() || usuario.tieneTienda(compensacion.getTiendaId()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EstadoOperativoVentaResponse estadoOperativo(Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (!usuario.admin() && !usuario.adminTienda()) {
            throw new AccessDeniedException("No tiene permisos para consultar estado operativo");
        }
        return metrics.estadoOperativo();
    }

    @Transactional
    public ReintentoCompensacionesResponse reintentarCompensacionesPendientes(Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (!usuario.admin() && !usuario.adminTienda()) {
            throw new AccessDeniedException("No tiene permisos para reintentar compensaciones");
        }
        return reintentarCompensacionesPendientesAutomatico(usuario);
    }

    @Transactional
    public ReintentoCompensacionesResponse reintentarCompensacionesPendientesAutomatico() {
        return reintentarCompensacionesPendientesAutomatico(null);
    }

    private ReintentoCompensacionesResponse reintentarCompensacionesPendientesAutomatico(UsuarioAutenticado usuario) {
        List<CompensacionPendiente> pendientes = compensacionRepository.findByEstado(EstadoCompensacion.PENDIENTE);
        int reintentadas = 0;
        int resueltas = 0;
        int fallidas = 0;
        int omitidasPorBackoff = 0;
        int omitidasPorMaxIntentos = 0;
        LocalDateTime ahora = LocalDateTime.now();
        for (CompensacionPendiente compensacion : pendientes) {
            if (usuario != null && !usuario.admin() && !usuario.tieneTienda(compensacion.getTiendaId())) {
                continue;
            }
            if (compensacion.getIntentos() != null && compensacion.getIntentos() >= compensacionMaxIntentos) {
                omitidasPorMaxIntentos++;
                continue;
            }
            if (!compensacionEsElegible(compensacion, ahora)) {
                omitidasPorBackoff++;
                continue;
            }
            reintentadas++;
            try {
                reintentarCompensacionInterna(compensacion);
                resueltas++;
            } catch (RuntimeException ex) {
                fallidas++;
            }
        }
        return new ReintentoCompensacionesResponse(pendientes.size(), reintentadas, resueltas, fallidas, omitidasPorBackoff, omitidasPorMaxIntentos);
    }

    @Transactional
    public CompensacionPendienteResponse reintentarCompensacion(Long id, Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (!usuario.admin() && !usuario.adminTienda()) {
            throw new AccessDeniedException("No tiene permisos para reintentar compensaciones");
        }
        CompensacionPendiente compensacion = compensacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compensacion pendiente no encontrada con id " + id));
        if (!usuario.admin()) {
            validarTiendaEnAlcance(compensacion.getTiendaId(), usuario, "reintentar compensacion " + id);
        }
        if (compensacion.getEstado() == EstadoCompensacion.RESUELTA) {
            return toResponse(compensacion);
        }
        try {
            reintentarCompensacionInterna(compensacion);
        } catch (RuntimeException ignored) {
            // El endpoint manual conserva el contrato de devolver la compensacion actualizada.
        }
        return toResponse(compensacion);
    }

    private void reintentarCompensacionInterna(CompensacionPendiente compensacion) {
        compensacion.setIntentos(compensacion.getIntentos() + 1);
        compensacion.setFechaUltimoIntento(LocalDateTime.now());
        try {
            ejecutarCompensacion(compensacion);
            compensacion.setEstado(EstadoCompensacion.RESUELTA);
            compensacion.setErrorMensaje(null);
            compensacion.setFechaResolucion(LocalDateTime.now());
            CompensacionPendiente guardada = compensacionRepository.save(compensacion);
            cerrarVentaSiCompensacionesResueltas(guardada.getVentaId());
            metrics.compensacionExitosa();
            outbox.registrar("COMPENSACION", guardada.getId(), "COMPENSACION_RESUELTA", DomainEventPayload.of(
                    "compensacionId", guardada.getId(),
                    "ventaId", guardada.getVentaId(),
                    "operacionId", guardada.getOperacionId(),
                    "tiendaId", guardada.getTiendaId()
            ));
        } catch (RuntimeException ex) {
            compensacion.setEstado(EstadoCompensacion.PENDIENTE);
            compensacion.setErrorMensaje(limitar(ex.getMessage(), 500));
            compensacionRepository.save(compensacion);
            metrics.compensacionFallida();
            log.warn("Compensacion pendiente fallo correlationId={} operacionId={} ventaId={} tiendaId={} intento={} error={}",
                    MDC.get("correlationId"),
                    compensacion.getOperacionId(),
                    compensacion.getVentaId(),
                    compensacion.getTiendaId(),
                    compensacion.getIntentos(),
                    ex.getMessage());
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<VentaResponse> listar(Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (!usuario.autenticado() || usuario.admin()) {
            return listar();
        }
        if (usuario.adminTienda()) {
            if (usuario.tiendaIds().isEmpty()) {
                return List.of();
            }
            return ventaRepository.findByTiendaIdIn(usuario.tiendaIds()).stream().map(this::toResponse).toList();
        }
        if (usuario.vendedor()) {
            return ventaRepository.findByVendedorIdOrVendedorAsignadoId(usuario.usuarioId(), usuario.usuarioId()).stream().map(this::toResponse).toList();
        }
        if (usuario.cliente()) {
            if (usuario.clienteId() == null) {
                return List.of();
            }
            return ventaRepository.findByClienteId(usuario.clienteId()).stream().map(this::toResponse).toList();
        }
        throw new AccessDeniedException("No tiene permisos para consultar ventas");
    }

    @Transactional(readOnly = true)
    public VentaResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional(readOnly = true)
    public VentaResponse obtener(Long id, Authentication authentication) {
        Venta venta = buscar(id);
        validarPuedeVerVenta(venta, UsuarioAutenticado.from(authentication));
        return toResponse(venta);
    }

    @Transactional(readOnly = true)
    public VentaDetalleResponse detalle(Long id) {
        Venta venta = buscar(id);
        return detalle(venta);
    }

    @Transactional(readOnly = true)
    public VentaDetalleResponse detalle(Long id, Authentication authentication) {
        Venta venta = buscar(id);
        validarPuedeVerVenta(venta, UsuarioAutenticado.from(authentication));
        return detalle(venta);
    }

    private VentaDetalleResponse detalle(Venta venta) {
        List<String> advertencias = new ArrayList<>();
        ClienteResumenResponse cliente = null;
        List<ProductoResumenResponse> productos = new ArrayList<>();
        if (venta.getClienteId() != null) {
            try { cliente = external.obtenerCliente(venta.getClienteId()); } catch (RuntimeException ex) { advertencias.add(ex.getMessage()); }
        }
        for (VentaItem item : venta.getItems()) {
            try { productos.add(external.obtenerProducto(item.getProductoId())); } catch (RuntimeException ex) { advertencias.add(ex.getMessage()); }
        }
        return new VentaDetalleResponse(toResponse(venta), cliente, productos, advertencias);
    }

    @Transactional
    public VentaResponse anular(Long id) {
        Venta venta = buscar(id);
        return anular(venta);
    }

    @Transactional
    public VentaResponse anular(Long id, Authentication authentication) {
        Venta venta = buscar(id);
        validarPuedeAnular(venta, UsuarioAutenticado.from(authentication));
        return anular(venta);
    }

    private VentaResponse anular(Venta venta) {
        if (venta.getEstado() == EstadoVenta.ANULADA || venta.getEstado() == EstadoVenta.EXPIRADA) {
            return toResponse(venta);
        }
        if (venta.getEstado() == EstadoVenta.PENDIENTE_PAGO) {
            liberarReservas(venta, "ANULACION", "Anulacion de venta pendiente");
            venta.setEstadoPago(EstadoPago.FALLIDO);
        } else if (venta.getEstado() == EstadoVenta.CONFIRMADA) {
            reponerStockVentaConfirmada(venta);
            venta.setEstadoPago(EstadoPago.FALLIDO);
        } else {
            throw new BusinessException("La venta no puede anularse en estado " + venta.getEstado());
        }
        venta.setEstado(EstadoVenta.ANULADA);
        venta.setFechaAnulacion(LocalDateTime.now());
        venta.setMotivoAnulacion("Anulacion de venta");
        Venta guardada = ventaRepository.save(venta);
        auditarVenta("VENTA_ANULADA", guardada, null, null, EstadoVenta.ANULADA.name(), "EXITOSO", null);
        anularComprobanteAutomatico(guardada);
        return toResponse(guardada);
    }

    @Transactional
    public VentaResponse confirmarPago(Long id) {
        Venta venta = buscar(id);
        return confirmarPago(venta);
    }

    @Transactional
    public VentaResponse confirmarPago(Long id, Authentication authentication) {
        Venta venta = buscar(id);
        validarPuedeOperarVentaDeTienda(venta, UsuarioAutenticado.from(authentication), "confirmar pago");
        return confirmarPago(venta);
    }

    private VentaResponse confirmarPago(Venta venta) {
        if (venta.getEstado() == EstadoVenta.CONFIRMADA && venta.getEstadoPago() == EstadoPago.PAGADO) {
            return toResponse(venta);
        }
        if (venta.getEstado() != EstadoVenta.PENDIENTE_PAGO) {
            throw new BusinessException("Solo se puede confirmar pago de ventas pendientes de pago");
        }
        for (VentaItem item : venta.getItems()) {
            external.confirmarReserva(new ConfirmarReservaStockRequest(
                    operacionDerivadaId("PAGO", venta.getOperacionId(), item.getLineaId()),
                    venta.getOperacionId(),
                    item.getLineaId(),
                    item.getProductoId(),
                    venta.getTiendaId(),
                    item.getCantidad(),
                    "Pago confirmado",
                    "VENTA-" + venta.getId()
            ));
        }
        venta.setEstado(EstadoVenta.CONFIRMADA);
        venta.setEstadoPago(EstadoPago.PAGADO);
        venta.setFechaPago(LocalDateTime.now());
        Venta guardada = ventaRepository.save(venta);
        auditarVenta("VENTA_CONFIRMADA", guardada, null, EstadoVenta.PENDIENTE_PAGO.name(), EstadoVenta.CONFIRMADA.name(), "EXITOSO", null);
        outbox.registrar("VENTA", guardada.getId(), "VENTA_CONFIRMADA", DomainEventPayload.of(
                "ventaId", guardada.getId(),
                "operacionId", guardada.getOperacionId(),
                "tiendaId", guardada.getTiendaId(),
                "estadoPago", guardada.getEstadoPago()
        ));
        return toResponse(guardada);
    }

    @Transactional
    public VentaResponse expirarReserva(Long id) {
        Venta venta = buscar(id);
        return expirarReserva(venta);
    }

    @Transactional
    public VentaResponse expirarReserva(Long id, Authentication authentication) {
        Venta venta = buscar(id);
        validarPuedeExpirarReserva(venta, UsuarioAutenticado.from(authentication));
        return expirarReserva(venta);
    }

    private VentaResponse expirarReserva(Venta venta) {
        if (venta.getEstado() == EstadoVenta.EXPIRADA || venta.getEstado() == EstadoVenta.ANULADA) {
            return toResponse(venta);
        }
        if (venta.getEstado() != EstadoVenta.PENDIENTE_PAGO) {
            throw new BusinessException("Solo se puede expirar una venta pendiente de pago");
        }
        liberarReservas(venta, "EXPIRACION", "Reserva expirada");
        venta.setEstado(EstadoVenta.EXPIRADA);
        venta.setEstadoPago(EstadoPago.EXPIRADO);
        Venta guardada = ventaRepository.save(venta);
        auditarVenta("VENTA_RESERVA_EXPIRADA", guardada, null, EstadoVenta.PENDIENTE_PAGO.name(), EstadoVenta.EXPIRADA.name(), "EXITOSO", null);
        return toResponse(guardada);
    }

    @Transactional
    public ExpiracionReservasResponse expirarReservasVencidas() {
        List<Venta> vencidas = ventaRepository.findByCanalVentaAndEstadoAndEstadoPagoAndFechaExpiracionReservaBefore(
                CanalVenta.ONLINE,
                EstadoVenta.PENDIENTE_PAGO,
                EstadoPago.PENDIENTE,
                LocalDateTime.now()
        );
        int expiradas = 0;
        int errores = 0;
        for (Venta venta : vencidas) {
            if (venta.getEstado() != EstadoVenta.PENDIENTE_PAGO || venta.getEstadoPago() != EstadoPago.PENDIENTE) {
                continue;
            }
            try {
                liberarReservas(venta, "EXPIRACION", "Reserva expirada automaticamente");
                venta.setEstado(EstadoVenta.EXPIRADA);
                venta.setEstadoPago(EstadoPago.EXPIRADO);
                ventaRepository.save(venta);
                auditarVenta("VENTA_RESERVA_EXPIRADA_SCHEDULER", venta, null, EstadoVenta.PENDIENTE_PAGO.name(), EstadoVenta.EXPIRADA.name(), "EXITOSO", null);
                expiradas++;
            } catch (RuntimeException ex) {
                errores++;
            }
        }
        metrics.reservasExpiradas(expiradas);
        return new ExpiracionReservasResponse(vencidas.size(), expiradas, errores);
    }

    private Venta buscar(Long id) {
        return ventaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id " + id));
    }

    private VentaResponse toResponse(Venta venta) {
        return new VentaResponse(venta.getId(), venta.getOperacionId(), venta.getClienteId(), venta.getTiendaId(), venta.getTerminalId(), venta.getVendedorId(), venta.getVendedorAsignadoId(), venta.getCreadoPorUsuarioId(), venta.getTipoCliente(), venta.getCodigoSeguimiento(), venta.getFechaVenta(), venta.getCanalVenta(), venta.getEstadoPago(), venta.getFechaPago(), venta.getFechaExpiracionReserva(), venta.getSubtotal(), venta.getIgv(), venta.getTotal(), venta.getMetodoPago(), venta.getEstado(), venta.getObservacion(),
                venta.getItems().stream().map(i -> new VentaItemResponse(i.getId(), i.getLineaId(), i.getProductoId(), i.getNombreProductoSnapshot(), i.getCantidad(), i.getPrecioUnitario(), i.getSubtotal())).toList());
    }

    private VentaResponse validarVentaExistenteParaIdempotencia(Venta venta) {
        if (venta.getEstado() == EstadoVenta.FALLIDA || venta.getEstado() == EstadoVenta.COMPENSACION_PENDIENTE) {
            throw new BusinessException("La venta con operacionId " + venta.getOperacionId()
                    + " quedo en estado " + venta.getEstado()
                    + " por un fallo previo de inventario. No se crea una venta duplicada.");
        }
        return toResponse(venta);
    }

    private String resolveOperacionId(String operacionId) {
        if (operacionId == null || operacionId.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return operacionId;
    }

    private String operacionDerivadaId(String tipo, String operacionOrigenId, String lineaId) {
        String base = tipo + "-" + operacionOrigenId + "-" + lineaId;
        return UUID.nameUUIDFromBytes(base.getBytes(StandardCharsets.UTF_8)).toString();
    }

    private List<ItemVentaPreparado> prepararItems(List<CrearVentaItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException("La venta debe tener al menos un item");
        }
        List<ItemVentaPreparado> preparados = new ArrayList<>();
        Set<String> lineasUsadas = new HashSet<>();
        for (int index = 0; index < items.size(); index++) {
            CrearVentaItemRequest item = items.get(index);
            if (item.productoId() == null) {
                throw new BusinessException("El productoId es obligatorio");
            }
            if (item.cantidad() == null || item.cantidad() <= 0) {
                throw new BusinessException("La cantidad debe ser mayor a 0 para producto " + item.productoId());
            }
            String lineaId = item.lineaId() == null || item.lineaId().isBlank() ? "L" + (index + 1) : item.lineaId();
            if (!lineasUsadas.add(lineaId)) {
                throw new BusinessException("El lineaId " + lineaId + " esta repetido en la venta");
            }
            preparados.add(new ItemVentaPreparado(lineaId, item.productoId(), item.cantidad()));
        }
        return preparados;
    }

    private void validarCanalYTienda(CanalVenta canalVenta, TiendaResumenResponse tienda, Long terminalId) {
        if (canalVenta == CanalVenta.FISICA) {
            if (terminalId == null) {
                throw new BusinessException("El terminalId es obligatorio para ventas fisicas");
            }
            external.validarTerminalParaVenta(tienda.id(), terminalId);
            return;
        }
        if (canalVenta == CanalVenta.ONLINE) {
            if (terminalId != null) {
                throw new BusinessException("La venta online no debe incluir terminalId");
            }
            if (!"ACTIVA".equals(tienda.estado()) || Boolean.FALSE.equals(tienda.atiendeOnline())) {
                throw new BusinessException("La tienda " + tienda.id() + " no atiende ventas online");
            }
        }
    }

    private void validarRolParaCanal(CanalVenta canalVenta, UsuarioAutenticado usuario) {
        if (!usuario.autenticado()) {
            return;
        }
        if (canalVenta == CanalVenta.FISICA && !usuario.vendedor()) {
            throw new AccessDeniedException("Solo un vendedor puede registrar ventas fisicas");
        }
        if (canalVenta == CanalVenta.ONLINE && !usuario.cliente()) {
            throw new AccessDeniedException("Solo un cliente puede registrar ventas online");
        }
    }

    private void validarAlcanceCreacion(CanalVenta canalVenta, CrearVentaRequest request, UsuarioAutenticado usuario) {
        if (!usuario.autenticado()) return;
        if (canalVenta == CanalVenta.FISICA && usuario.vendedor()) {
            validarTiendaEnAlcance(request.tiendaId(), usuario, "registrar ventas en tienda " + request.tiendaId());
            return;
        }
        if (canalVenta == CanalVenta.ONLINE && usuario.cliente()) {
            if (usuario.clienteId() == null) {
                throw new AccessDeniedException("El usuario cliente no tiene clienteId asociado");
            }
            if (!Objects.equals(request.clienteId(), usuario.clienteId())) {
                throw new AccessDeniedException("El cliente autenticado solo puede registrar ventas para su propio clienteId");
            }
            return;
        }
        throw new AccessDeniedException("No tiene alcance para registrar la venta solicitada");
    }

    private void validarPuedeVerVenta(Venta venta, UsuarioAutenticado usuario) {
        if (!usuario.autenticado() || usuario.admin()) {
            return;
        }
        if (usuario.adminTienda()) {
            validarTiendaEnAlcance(venta.getTiendaId(), usuario, "consultar la venta " + venta.getId());
            return;
        }
        if (usuario.vendedor()) {
            if (!Objects.equals(venta.getVendedorId(), usuario.usuarioId()) && !Objects.equals(venta.getVendedorAsignadoId(), usuario.usuarioId())) throw new AccessDeniedException("El vendedor solo puede consultar ventas propias o asignadas");
            return;
        }
        if (usuario.cliente()) {
            validarClientePropio(venta, usuario, "consultar la venta " + venta.getId());
            return;
        }
        throw new AccessDeniedException("No tiene permisos para consultar la venta");
    }

    public VentaResponse crearRapida(CrearVentaRapidaRequest request) {
        ClienteInvitadoRequest invitado=request.clienteInvitado();
        CrearVentaRequest normal=new CrearVentaRequest(null,CanalVenta.ONLINE,request.tiendaId(),null,null,request.metodoPago(),"COMPRA_RAPIDA",request.items());
        VentaResponse creada=crearInvitada(normal,invitado);
        if(request.tipoComprobante()!=null) generarComprobanteAutomatico(buscar(creada.id()),request.tipoComprobante(),"INVITADO-"+creada.codigoSeguimiento());
        return creada;
    }

    private VentaResponse crearInvitada(CrearVentaRequest request, ClienteInvitadoRequest invitado) {
        String codigo=UUID.randomUUID().toString();
        VentaResponse base=crear(request,null);
        return transactionTemplate.execute(status->{ Venta v=buscar(base.id()); v.setTipoCliente(TipoCliente.INVITADO); v.setCodigoSeguimiento(codigo); v.setClienteInvitadoNombre(invitado.nombres()); v.setClienteInvitadoDocumento(invitado.documento()); v.setClienteInvitadoTelefono(invitado.telefono()); v.setClienteInvitadoEmail(invitado.email()); return toResponse(ventaRepository.save(v)); });
    }

    @Transactional(readOnly=true) public VentaResponse consultarRapida(String codigo){ Venta v=ventaRepository.findByCodigoSeguimiento(codigo).orElseThrow(()->new ResourceNotFoundException("Codigo de seguimiento no encontrado")); return toResponse(v); }

    private void validarPuedeOperarVentaDeTienda(Venta venta, UsuarioAutenticado usuario, String accion) {
        if (!usuario.autenticado() || usuario.admin()) {
            return;
        }
        if (usuario.adminTienda() || usuario.vendedor()) {
            validarTiendaEnAlcance(venta.getTiendaId(), usuario, accion + " de la venta " + venta.getId());
            return;
        }
        throw new AccessDeniedException("No tiene permisos para " + accion);
    }

    private void validarPuedeAnular(Venta venta, UsuarioAutenticado usuario) {
        if (!usuario.autenticado() || usuario.admin()) {
            return;
        }
        if (usuario.adminTienda() || usuario.vendedor()) {
            validarTiendaEnAlcance(venta.getTiendaId(), usuario, "anular la venta " + venta.getId());
            return;
        }
        if (usuario.cliente()) {
            validarClientePropio(venta, usuario, "anular la venta " + venta.getId());
            if (venta.getCanalVenta() != CanalVenta.ONLINE) {
                throw new AccessDeniedException("El cliente solo puede anular ventas online propias");
            }
            return;
        }
        throw new AccessDeniedException("No tiene permisos para anular la venta");
    }

    private void validarPuedeExpirarReserva(Venta venta, UsuarioAutenticado usuario) {
        if (!usuario.autenticado() || usuario.admin()) {
            return;
        }
        if (usuario.adminTienda()) {
            validarTiendaEnAlcance(venta.getTiendaId(), usuario, "expirar la reserva de la venta " + venta.getId());
            return;
        }
        throw new AccessDeniedException("No tiene permisos para expirar reservas manualmente");
    }

    private void validarTiendaEnAlcance(Long tiendaId, UsuarioAutenticado usuario, String accion) {
        if (!usuario.tieneTienda(tiendaId)) {
            throw new AccessDeniedException("No tiene alcance de tienda para " + accion);
        }
    }

    private void validarClientePropio(Venta venta, UsuarioAutenticado usuario, String accion) {
        if (usuario.clienteId() == null) {
            throw new AccessDeniedException("El usuario cliente no tiene clienteId asociado");
        }
        if (!Objects.equals(venta.getClienteId(), usuario.clienteId())) {
            throw new AccessDeniedException("El cliente autenticado no tiene alcance para " + accion);
        }
    }

    private void validarProductoParaCanal(CanalVenta canalVenta, ProductoResumenResponse producto) {
        if (canalVenta == CanalVenta.ONLINE && !Boolean.TRUE.equals(producto.visibleWeb())) {
            throw new BusinessException("El producto " + producto.id() + " no esta disponible para venta online");
        }
    }

    private void procesarInventarioCreacion(Venta venta, CanalVenta canalVenta, List<VentaItem> lineasProcesadas) {
        for (VentaItem item : venta.getItems()) {
            if (canalVenta == CanalVenta.ONLINE) {
                external.reservarStock(new ReservaStockRequest(
                        venta.getOperacionId(),
                        item.getLineaId(),
                        item.getProductoId(),
                        venta.getTiendaId(),
                        item.getCantidad(),
                        "Reserva venta online",
                        "VENTA-" + venta.getOperacionId()
                ));
            } else {
                external.descontarStock(new DescuentoStockRequest(
                        venta.getOperacionId(),
                        item.getLineaId(),
                        item.getProductoId(),
                        venta.getTiendaId(),
                        item.getCantidad(),
                        "Venta registrada",
                        "VENTA-" + venta.getOperacionId()
                ));
            }
            lineasProcesadas.add(item);
        }
    }

    private boolean compensarInventarioCreacion(Venta venta, CanalVenta canalVenta, List<VentaItem> lineasProcesadas) {
        boolean compensacionCompleta = true;
        for (VentaItem item : lineasProcesadas) {
            try {
                if (canalVenta == CanalVenta.ONLINE) {
                    external.liberarReserva(new ReservaStockRequest(
                            operacionDerivadaId("COMPENSACION", venta.getOperacionId(), item.getLineaId()),
                            item.getLineaId(),
                            item.getProductoId(),
                            venta.getTiendaId(),
                            item.getCantidad(),
                            "Compensacion por fallo al crear venta online",
                            "VENTA-" + venta.getId()
                    ));
                    auditarVenta("VENTA_COMPENSACION_RESERVA_LIBERADA", venta, null, null, null, "EXITOSO", null);
                } else {
                    external.reponerStock(new ReposicionStockRequest(
                            operacionDerivadaId("COMPENSACION", venta.getOperacionId(), item.getLineaId()),
                            venta.getOperacionId(),
                            item.getLineaId(),
                            item.getProductoId(),
                            venta.getTiendaId(),
                            item.getCantidad(),
                            "Compensacion por fallo al crear venta fisica",
                            "VENTA-" + venta.getId()
                    ));
                    auditarVenta("VENTA_COMPENSACION_STOCK_REPUESTO", venta, null, null, null, "EXITOSO", null);
                }
                metrics.compensacionExitosa();
            } catch (RuntimeException compensacionEx) {
                compensacionCompleta = false;
                registrarCompensacionPendiente(venta, canalVenta, item, compensacionEx);
                metrics.compensacionFallida();
                auditarVenta("VENTA_COMPENSACION_FALLIDA", venta, null, null, EstadoVenta.COMPENSACION_PENDIENTE.name(), "FALLIDO", compensacionEx.getMessage());
                log.error(
                        "Fallo compensando inventario correlationId={} operacionId={} ventaId={} lineaId={} productoId={} tiendaId={}",
                        MDC.get("correlationId"),
                        venta.getOperacionId(),
                        venta.getId(),
                        item.getLineaId(),
                        item.getProductoId(),
                        venta.getTiendaId(),
                        compensacionEx
                );
            }
        }
        return compensacionCompleta;
    }

    private void registrarCompensacionPendiente(Venta venta, CanalVenta canalVenta, VentaItem item, RuntimeException ex) {
        String operacionCompensacion = operacionDerivadaId("COMPENSACION", venta.getOperacionId(), item.getLineaId());
        Optional<CompensacionPendiente> existente = compensacionRepository.findByOperacionId(operacionCompensacion);
        if (existente != null && existente.isPresent()) {
            return;
        }
        CompensacionPendiente pendiente = CompensacionPendiente.builder()
                .ventaId(venta.getId())
                .operacionId(operacionCompensacion)
                .operacionOrigenId(venta.getOperacionId())
                .lineaId(item.getLineaId())
                .productoId(item.getProductoId())
                .tiendaId(venta.getTiendaId())
                .cantidad(item.getCantidad())
                .tipo(canalVenta == CanalVenta.ONLINE ? TipoCompensacion.LIBERAR_RESERVA : TipoCompensacion.REPONER_STOCK)
                .estado(EstadoCompensacion.PENDIENTE)
                .intentos(1)
                .errorMensaje(limitar(ex.getMessage(), 500))
                .fechaCreacion(LocalDateTime.now())
                .fechaUltimoIntento(LocalDateTime.now())
                .build();
        CompensacionPendiente guardada = compensacionRepository.save(pendiente);
        if (guardada == null) {
            guardada = pendiente;
        }
        outbox.registrar("COMPENSACION", guardada.getId(), "COMPENSACION_PENDIENTE", DomainEventPayload.of(
                "compensacionId", guardada.getId(),
                "ventaId", guardada.getVentaId(),
                "operacionId", guardada.getOperacionId(),
                "tiendaId", guardada.getTiendaId(),
                "tipo", guardada.getTipo()
        ));
    }

    private void ejecutarCompensacion(CompensacionPendiente compensacion) {
        if (compensacion.getTipo() == TipoCompensacion.LIBERAR_RESERVA) {
            external.liberarReserva(new ReservaStockRequest(
                    compensacion.getOperacionId(),
                    compensacion.getLineaId(),
                    compensacion.getProductoId(),
                    compensacion.getTiendaId(),
                    compensacion.getCantidad(),
                    "Reintento de compensacion pendiente",
                    "VENTA-" + compensacion.getVentaId()
            ));
            return;
        }
        external.reponerStock(new ReposicionStockRequest(
                compensacion.getOperacionId(),
                compensacion.getOperacionOrigenId(),
                compensacion.getLineaId(),
                compensacion.getProductoId(),
                compensacion.getTiendaId(),
                compensacion.getCantidad(),
                "Reintento de compensacion pendiente",
                "VENTA-" + compensacion.getVentaId()
        ));
    }

    private void cerrarVentaSiCompensacionesResueltas(Long ventaId) {
        if (compensacionRepository.existsByVentaIdAndEstado(ventaId, EstadoCompensacion.PENDIENTE)) {
            return;
        }
        Venta venta = buscar(ventaId);
        if (venta.getEstado() == EstadoVenta.COMPENSACION_PENDIENTE) {
            venta.setEstado(EstadoVenta.FALLIDA);
            ventaRepository.save(venta);
            auditarVenta("VENTA_COMPENSACION_RESUELTA", venta, null, EstadoVenta.COMPENSACION_PENDIENTE.name(), EstadoVenta.FALLIDA.name(), "EXITOSO", null);
        }
    }

    private CompensacionPendienteResponse toResponse(CompensacionPendiente compensacion) {
        return new CompensacionPendienteResponse(
                compensacion.getId(),
                compensacion.getVentaId(),
                compensacion.getOperacionId(),
                compensacion.getOperacionOrigenId(),
                compensacion.getLineaId(),
                compensacion.getProductoId(),
                compensacion.getTiendaId(),
                compensacion.getCantidad(),
                compensacion.getTipo(),
                compensacion.getEstado(),
                compensacion.getIntentos(),
                compensacion.getErrorMensaje(),
                compensacion.getFechaCreacion(),
                compensacion.getFechaUltimoIntento(),
                compensacion.getFechaResolucion()
        );
    }

    private String limitar(String valor, int max) {
        if (valor == null || valor.length() <= max) {
            return valor;
        }
        return valor.substring(0, max);
    }

    private void auditarVenta(String accion, Venta venta, UsuarioAutenticado usuario, String estadoAnterior, String estadoNuevo, String resultado, String errorMensaje) {
        Long usuarioId = usuario == null ? null : usuario.usuarioId();
        String roles = usuario == null ? null : roles(usuario);
        auditoria.registrar(new AuditoriaEventoRequest(
                "venta-service",
                accion,
                "VENTA",
                venta.getId() == null ? venta.getOperacionId() : venta.getId().toString(),
                usuarioId,
                null,
                roles,
                venta.getTiendaId(),
                venta.getTerminalId(),
                venta.getClienteId(),
                venta.getOperacionId(),
                venta.getCanalVenta() == null ? null : venta.getCanalVenta().name(),
                null,
                estadoAnterior,
                estadoNuevo,
                resultado,
                "{\"total\":\"" + venta.getTotal() + "\"}",
                errorMensaje
        ));
    }

    private boolean compensacionEsElegible(CompensacionPendiente compensacion, LocalDateTime ahora) {
        LocalDateTime ultimoIntento = compensacion.getFechaUltimoIntento() == null
                ? compensacion.getFechaCreacion()
                : compensacion.getFechaUltimoIntento();
        if (ultimoIntento == null) {
            return true;
        }
        int intentos = compensacion.getIntentos() == null ? 1 : Math.max(1, compensacion.getIntentos());
        long multiplicador = 1L << Math.min(intentos - 1, 10);
        long espera = Math.min(compensacionBackoffMaxSeconds, compensacionBackoffBaseSeconds * multiplicador);
        return !ultimoIntento.plusSeconds(espera).isAfter(ahora);
    }

    private String roles(UsuarioAutenticado usuario) {
        List<String> roles = new ArrayList<>();
        if (usuario.admin()) roles.add("ROLE_ADMIN");
        if (usuario.adminTienda()) roles.add("ROLE_ADMIN_TIENDA");
        if (usuario.vendedor()) roles.add("ROLE_VENDEDOR");
        if (usuario.cliente()) roles.add("ROLE_CLIENTE");
        return String.join(",", roles);
    }

    private void liberarReservas(Venta venta, String tipoOperacion, String motivo) {
        for (VentaItem item : venta.getItems()) {
            external.liberarReserva(new ReservaStockRequest(
                    operacionDerivadaId(tipoOperacion, venta.getOperacionId(), item.getLineaId()),
                    item.getLineaId(),
                    item.getProductoId(),
                    venta.getTiendaId(),
                    item.getCantidad(),
                    motivo,
                    "VENTA-" + venta.getId()
            ));
        }
    }

    private void reponerStockVentaConfirmada(Venta venta) {
        for (VentaItem item : venta.getItems()) {
            external.reponerStock(new ReposicionStockRequest(
                    operacionDerivadaId("ANULACION", venta.getOperacionId(), item.getLineaId()),
                    venta.getOperacionId(),
                    item.getLineaId(),
                    item.getProductoId(),
                    venta.getTiendaId(),
                    item.getCantidad(),
                    "Anulacion de venta",
                    "VENTA-" + venta.getId()
            ));
        }
    }

    private void generarComprobanteAutomatico(Venta venta, TipoComprobante tipo, String operacionId) {
        try {
            comprobanteServiceProvider.ifAvailable(service -> service.generarAutomaticoSiCorresponde(venta.getId(), tipo, operacionId));
        } catch (RuntimeException ex) {
            auditarVenta("COMPROBANTE_GENERACION_FALLIDA", venta, null, null, null, "FALLIDO", ex.getMessage());
            log.warn("No se pudo generar comprobante automatico de venta {}: {}", venta.getId(), ex.getMessage());
        }
    }

    private void anularComprobanteAutomatico(Venta venta) {
        try {
            comprobanteServiceProvider.ifAvailable(service -> service.anularPorVentaSiExiste(venta.getId(), venta.getMotivoAnulacion()));
        } catch (RuntimeException ex) {
            auditarVenta("COMPROBANTE_ANULACION_FALLIDA", venta, null, null, null, "FALLIDO", ex.getMessage());
            log.warn("No se pudo anular comprobante de venta {}: {}", venta.getId(), ex.getMessage());
        }
    }

    private record ItemVentaPreparado(String lineaId, Long productoId, Integer cantidad) {}
}
