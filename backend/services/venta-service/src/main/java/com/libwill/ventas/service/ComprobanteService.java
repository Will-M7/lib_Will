package com.libwill.ventas.service;

import com.libwill.ventas.dto.*;
import com.libwill.ventas.entity.*;
import com.libwill.ventas.exception.BusinessException;
import com.libwill.ventas.exception.ResourceNotFoundException;
import com.libwill.ventas.repository.ComprobanteVentaRepository;
import com.libwill.ventas.repository.SerieComprobanteRepository;
import com.libwill.ventas.repository.VentaRepository;
import com.libwill.ventas.security.UsuarioAutenticado;
import jakarta.persistence.criteria.Predicate;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComprobanteService {
    private static final BigDecimal IGV_RATE = new BigDecimal("0.18");
    private static final BigDecimal IGV_FACTOR = new BigDecimal("1.18");
    private static final String RUC_EMPRESA = "20600000001";
    private static final String RAZON_SOCIAL_EMPRESA = "LibWill Libreria y Papeleria SAC";
    private static final String DIRECCION_EMPRESA = "Av. Demo 123, Lima";

    private final ComprobanteVentaRepository comprobanteRepository;
    private final SerieComprobanteRepository serieRepository;
    private final VentaRepository ventaRepository;
    private final ExternalServiceFacade external;
    private final AuditoriaClientService auditoria;
    private final OutboxService outbox;

    @Transactional
    public ComprobanteResponse generar(Long ventaId, GenerarComprobanteRequest request, Authentication authentication) {
        Venta venta = buscarVenta(ventaId);
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        validarPuedeGenerar(venta, usuario);
        return toResponse(generarInterno(venta, resolveTipo(request, venta), usuario, request == null ? null : request.operacionId(), false));
    }

    @Transactional
    public Optional<ComprobanteResponse> generarAutomaticoSiCorresponde(Long ventaId, TipoComprobante tipoComprobante, String operacionId) {
        Venta venta = buscarVenta(ventaId);
        try {
            return Optional.of(toResponse(generarInterno(venta, tipoComprobante, null, operacionId, true)));
        } catch (RuntimeException ex) {
            auditar("COMPROBANTE_GENERACION_FALLIDA", venta, null, null, null, "FALLIDO", ex.getMessage());
            log.warn("No se pudo generar comprobante automatico de venta {}: {}", ventaId, ex.getMessage());
            return Optional.empty();
        }
    }

    @Transactional
    public void anularPorVentaSiExiste(Long ventaId, String motivo) {
        comprobanteRepository.findByVentaIdAndActivoTrue(ventaId).ifPresent(comprobante -> {
            if (comprobante.getEstadoComprobante() == EstadoComprobante.ANULADO) {
                return;
            }
            comprobante.setEstadoComprobante(EstadoComprobante.ANULADO);
            comprobante.setFechaAnulacion(LocalDateTime.now());
            comprobante.setMotivoAnulacion(limpiar(motivo));
            comprobanteRepository.save(comprobante);
            auditar("COMPROBANTE_ANULADO", comprobante, null, EstadoComprobante.GENERADO.name(), EstadoComprobante.ANULADO.name(), "EXITOSO", null);
        });
    }

    @Transactional
    public ComprobanteResponse anular(Long id, AnularComprobanteRequest request, Authentication authentication) {
        ComprobanteVenta comprobante = buscarComprobante(id);
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        validarPuedeAnular(comprobante, usuario);
        if (comprobante.getEstadoComprobante() == EstadoComprobante.ANULADO) {
            return toResponse(comprobante);
        }
        comprobante.setEstadoComprobante(EstadoComprobante.ANULADO);
        comprobante.setFechaAnulacion(LocalDateTime.now());
        comprobante.setMotivoAnulacion(limpiar(request == null ? null : request.motivoAnulacion()));
        ComprobanteVenta guardado = comprobanteRepository.save(comprobante);
        auditar("COMPROBANTE_ANULADO", guardado, usuario, EstadoComprobante.GENERADO.name(), EstadoComprobante.ANULADO.name(), "EXITOSO", null);
        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public ComprobanteResponse obtener(Long id, Authentication authentication) {
        ComprobanteVenta comprobante = buscarComprobante(id);
        validarPuedeVer(comprobante, UsuarioAutenticado.from(authentication));
        return toResponse(comprobante);
    }

    @Transactional(readOnly = true)
    public ComprobanteResponse obtenerPorVenta(Long ventaId, Authentication authentication) {
        ComprobanteVenta comprobante = comprobanteRepository.findByVentaIdAndActivoTrue(ventaId)
                .orElseThrow(() -> new ResourceNotFoundException("Comprobante no encontrado para venta " + ventaId));
        validarPuedeVer(comprobante, UsuarioAutenticado.from(authentication));
        return toResponse(comprobante);
    }

    @Transactional(readOnly = true)
    public Page<ComprobanteResponse> listar(ComprobanteFiltro filtro, Pageable pageable, Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        return comprobanteRepository.findAll(specification(filtro, usuario), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public String representacion(Long id, Authentication authentication) {
        ComprobanteVenta comprobante = buscarComprobante(id);
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        validarPuedeVer(comprobante, usuario);
        auditar("COMPROBANTE_REPRESENTACION_DESCARGADA", comprobante, usuario, null, null, "EXITOSO", null);
        StringBuilder out = new StringBuilder();
        out.append(comprobante.getTipoComprobante()).append(" ").append(comprobante.getSerie()).append("-").append(comprobante.getNumero()).append("\n");
        out.append(comprobante.getRazonSocialEmpresa()).append(" RUC ").append(comprobante.getRucEmpresa()).append("\n");
        out.append("Cliente: ").append(nullSafe(comprobante.getClienteNombre())).append(" ").append(nullSafe(comprobante.getClienteNumeroDocumento())).append("\n");
        out.append("Fecha: ").append(comprobante.getFechaEmision()).append("\n");
        out.append("Estado: ").append(comprobante.getEstadoComprobante()).append("\n");
        for (ComprobanteVentaDetalle detalle : comprobante.getDetalles()) {
            out.append("- ").append(detalle.getNombreProducto())
                    .append(" x").append(detalle.getCantidad())
                    .append(" total ").append(detalle.getTotal()).append("\n");
        }
        out.append("Subtotal: ").append(comprobante.getSubtotal()).append("\n");
        out.append("IGV: ").append(comprobante.getIgv()).append("\n");
        out.append("Total: ").append(comprobante.getTotal()).append("\n");
        out.append("Codigo DEV: ").append(comprobante.getHashInterno()).append("\n");
        return out.toString();
    }

    private ComprobanteVenta generarInterno(Venta venta, TipoComprobante tipo, UsuarioAutenticado usuario, String operacionId, boolean automatico) {
        validarVentaComprobable(venta);
        if (StringUtils.hasText(operacionId)) {
            Optional<ComprobanteVenta> existentePorOperacion = comprobanteRepository.findByOperacionId(operacionId);
            if (existentePorOperacion != null && existentePorOperacion.isPresent()) {
                if (usuario != null) {
                    validarPuedeVer(existentePorOperacion.get(), usuario);
                }
                return existentePorOperacion.get();
            }
        }
        Optional<ComprobanteVenta> existente = comprobanteRepository.findByVentaIdAndActivoTrue(venta.getId());
        if (existente.isPresent()) {
            return existente.get();
        }
        String serie = serie(tipo);
        SerieComprobante serieComprobante = serieRepository.findByTipoComprobanteAndSerie(tipo, serie)
                .orElseThrow(() -> new BusinessException("Serie no configurada para " + tipo));
        long correlativo = serieComprobante.getUltimoNumero() + 1;
        serieComprobante.setUltimoNumero(correlativo);
        serieRepository.save(serieComprobante);

        ClienteResumenResponse cliente = obtenerClienteSeguro(venta.getClienteId());
        ComprobanteVenta comprobante = ComprobanteVenta.builder()
                .ventaId(venta.getId())
                .clienteId(venta.getClienteId())
                .tiendaId(venta.getTiendaId())
                .terminalId(venta.getTerminalId())
                .tipoComprobante(tipo)
                .estadoComprobante(EstadoComprobante.GENERADO)
                .serie(serie)
                .numero(String.format("%08d", correlativo))
                .correlativo(correlativo)
                .moneda("PEN")
                .subtotal(venta.getSubtotal().setScale(2, RoundingMode.HALF_UP))
                .igv(venta.getIgv() == null ? calcularIgvDesdeTotal(venta.getTotal()) : venta.getIgv().setScale(2, RoundingMode.HALF_UP))
                .total(venta.getTotal().setScale(2, RoundingMode.HALF_UP))
                .fechaEmision(LocalDateTime.now())
                .clienteTipoDocumento(cliente == null ? null : cliente.tipoDocumento())
                .clienteNumeroDocumento(cliente == null ? null : cliente.numeroDocumento())
                .clienteNombre(clienteNombre(cliente))
                .clienteDireccion(null)
                .rucEmpresa(RUC_EMPRESA)
                .razonSocialEmpresa(RAZON_SOCIAL_EMPRESA)
                .direccionEmpresa(DIRECCION_EMPRESA)
                .operacionId(StringUtils.hasText(operacionId) ? operacionId : UUID.randomUUID().toString())
                .activo(true)
                .build();
        comprobante.setHashInterno(hash(comprobante));
        for (VentaItem item : venta.getItems()) {
            ProductoResumenResponse producto = obtenerProductoSeguro(item.getProductoId());
            BigDecimal totalLinea = item.getSubtotal().setScale(2, RoundingMode.HALF_UP);
            BigDecimal subtotalLinea = totalLinea.divide(IGV_FACTOR, 2, RoundingMode.HALF_UP);
            comprobante.agregarDetalle(ComprobanteVentaDetalle.builder()
                    .productoId(item.getProductoId())
                    .sku(producto == null ? null : producto.sku())
                    .nombreProducto(item.getNombreProductoSnapshot())
                    .cantidad(item.getCantidad())
                    .precioUnitario(item.getPrecioUnitario())
                    .subtotal(subtotalLinea)
                    .igv(totalLinea.subtract(subtotalLinea).setScale(2, RoundingMode.HALF_UP))
                    .total(totalLinea)
                    .build());
        }
        ComprobanteVenta guardado = comprobanteRepository.save(comprobante);
        auditar("COMPROBANTE_GENERADO", guardado, usuario, null, EstadoComprobante.GENERADO.name(), "EXITOSO", automatico ? "Generado automaticamente" : null);
        outbox.registrar("COMPROBANTE", guardado.getId(), "COMPROBANTE_GENERADO", DomainEventPayload.of(
                "comprobanteId", guardado.getId(),
                "ventaId", guardado.getVentaId(),
                "operacionId", guardado.getOperacionId(),
                "tiendaId", guardado.getTiendaId(),
                "tipoComprobante", guardado.getTipoComprobante()
        ));
        return guardado;
    }

    private void validarVentaComprobable(Venta venta) {
        if (venta.getEstado() != EstadoVenta.CONFIRMADA || venta.getEstadoPago() != EstadoPago.PAGADO) {
            throw new BusinessException("Solo se genera comprobante para ventas confirmadas y pagadas");
        }
    }

    private void validarPuedeGenerar(Venta venta, UsuarioAutenticado usuario) {
        if (!usuario.autenticado() || usuario.admin()) return;
        if (usuario.adminTienda() || usuario.vendedor()) {
            validarTiendaEnAlcance(venta.getTiendaId(), usuario, "generar comprobante de venta " + venta.getId());
            return;
        }
        if (usuario.cliente()) {
            validarClientePropio(venta.getClienteId(), usuario, "generar comprobante de venta " + venta.getId());
            return;
        }
        throw new AccessDeniedException("No tiene permisos para generar comprobantes");
    }

    private void validarPuedeVer(ComprobanteVenta comprobante, UsuarioAutenticado usuario) {
        if (!usuario.autenticado() || usuario.admin()) return;
        if (usuario.adminTienda() || usuario.vendedor()) {
            validarTiendaEnAlcance(comprobante.getTiendaId(), usuario, "consultar comprobante " + comprobante.getId());
            return;
        }
        if (usuario.cliente()) {
            validarClientePropio(comprobante.getClienteId(), usuario, "consultar comprobante " + comprobante.getId());
            return;
        }
        auditar("COMPROBANTE_CONSULTA_RECHAZADA", comprobante, usuario, null, null, "RECHAZADO", "Sin permisos");
        throw new AccessDeniedException("No tiene permisos para consultar comprobantes");
    }

    private void validarPuedeAnular(ComprobanteVenta comprobante, UsuarioAutenticado usuario) {
        if (usuario.admin()) return;
        if (usuario.adminTienda() || usuario.vendedor()) {
            validarTiendaEnAlcance(comprobante.getTiendaId(), usuario, "anular comprobante " + comprobante.getId());
            return;
        }
        throw new AccessDeniedException("No tiene permisos para anular comprobantes");
    }

    private Specification<ComprobanteVenta> specification(ComprobanteFiltro filtro, UsuarioAutenticado usuario) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filtro.tipoComprobante() != null) predicates.add(cb.equal(root.get("tipoComprobante"), filtro.tipoComprobante()));
            if (filtro.estadoComprobante() != null) predicates.add(cb.equal(root.get("estadoComprobante"), filtro.estadoComprobante()));
            if (filtro.tiendaId() != null) predicates.add(cb.equal(root.get("tiendaId"), filtro.tiendaId()));
            if (filtro.clienteId() != null) predicates.add(cb.equal(root.get("clienteId"), filtro.clienteId()));
            if (filtro.fechaDesde() != null) predicates.add(cb.greaterThanOrEqualTo(root.get("fechaEmision"), filtro.fechaDesde()));
            if (filtro.fechaHasta() != null) predicates.add(cb.lessThanOrEqualTo(root.get("fechaEmision"), filtro.fechaHasta()));
            if (StringUtils.hasText(filtro.serie())) predicates.add(cb.equal(root.get("serie"), filtro.serie()));
            if (StringUtils.hasText(filtro.numero())) predicates.add(cb.equal(root.get("numero"), filtro.numero()));
            if (!usuario.admin()) {
                if (usuario.adminTienda() || usuario.vendedor()) predicates.add(root.get("tiendaId").in(usuario.tiendaIds()));
                else if (usuario.cliente() && usuario.clienteId() != null) predicates.add(cb.equal(root.get("clienteId"), usuario.clienteId()));
                else predicates.add(cb.disjunction());
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private TipoComprobante resolveTipo(GenerarComprobanteRequest request, Venta venta) {
        if (request != null && request.tipoComprobante() != null) return request.tipoComprobante();
        return venta.getCanalVenta() == CanalVenta.ONLINE ? TipoComprobante.BOLETA : TipoComprobante.TICKET;
    }

    private String serie(TipoComprobante tipo) {
        return switch (tipo) {
            case TICKET -> "T001";
            case BOLETA -> "B001";
            case FACTURA -> "F001";
        };
    }

    private BigDecimal calcularIgvDesdeTotal(BigDecimal total) {
        BigDecimal subtotal = total.divide(IGV_FACTOR, 2, RoundingMode.HALF_UP);
        return total.subtract(subtotal).setScale(2, RoundingMode.HALF_UP);
    }

    private Venta buscarVenta(Long id) {
        return ventaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id " + id));
    }

    private ComprobanteVenta buscarComprobante(Long id) {
        return comprobanteRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Comprobante no encontrado con id " + id));
    }

    private ClienteResumenResponse obtenerClienteSeguro(Long clienteId) {
        if (clienteId == null) return null;
        try { return external.obtenerCliente(clienteId); } catch (RuntimeException ex) { return null; }
    }

    private ProductoResumenResponse obtenerProductoSeguro(Long productoId) {
        try { return external.obtenerProducto(productoId); } catch (RuntimeException ex) { return null; }
    }

    private String clienteNombre(ClienteResumenResponse cliente) {
        if (cliente == null) return "Cliente varios";
        if (StringUtils.hasText(cliente.razonSocial())) return cliente.razonSocial();
        return (nullSafe(cliente.nombres()) + " " + nullSafe(cliente.apellidos())).trim();
    }

    private ComprobanteResponse toResponse(ComprobanteVenta c) {
        return new ComprobanteResponse(c.getId(), c.getVentaId(), c.getClienteId(), c.getTiendaId(), c.getTerminalId(),
                c.getTipoComprobante(), c.getEstadoComprobante(), c.getSerie(), c.getNumero(), c.getCorrelativo(),
                c.getMoneda(), c.getSubtotal(), c.getIgv(), c.getTotal(), c.getFechaEmision(), c.getFechaAnulacion(),
                c.getMotivoAnulacion(), c.getClienteTipoDocumento(), c.getClienteNumeroDocumento(), c.getClienteNombre(),
                c.getClienteDireccion(), c.getRucEmpresa(), c.getRazonSocialEmpresa(), c.getDireccionEmpresa(),
                c.getHashInterno(), c.getOperacionId(), c.getActivo(),
                c.getDetalles().stream().map(d -> new ComprobanteDetalleResponse(d.getId(), d.getProductoId(), d.getSku(),
                        d.getNombreProducto(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal(), d.getIgv(), d.getTotal())).toList());
    }

    private String hash(ComprobanteVenta c) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String raw = c.getVentaId() + "|" + c.getSerie() + "|" + c.getNumero() + "|" + c.getTotal() + "|" + c.getFechaEmision();
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception ex) {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }

    private void auditar(String accion, Venta venta, UsuarioAutenticado usuario, String anterior, String nuevo, String resultado, String error) {
        auditoria.registrar(new AuditoriaEventoRequest("venta-service", accion, "COMPROBANTE", String.valueOf(venta.getId()),
                usuario == null ? null : usuario.usuarioId(), null, roles(usuario), venta.getTiendaId(), venta.getTerminalId(),
                venta.getClienteId(), venta.getOperacionId(), venta.getCanalVenta().name(), null, anterior, nuevo, resultado,
                "{\"ventaId\":" + venta.getId() + "}", error));
    }

    private void auditar(String accion, ComprobanteVenta c, UsuarioAutenticado usuario, String anterior, String nuevo, String resultado, String error) {
        auditoria.registrar(new AuditoriaEventoRequest("venta-service", accion, "COMPROBANTE", c.getId() == null ? c.getOperacionId() : c.getId().toString(),
                usuario == null ? null : usuario.usuarioId(), null, roles(usuario), c.getTiendaId(), c.getTerminalId(),
                c.getClienteId(), c.getOperacionId(), null, null, anterior, nuevo, resultado,
                "{\"serie\":\"" + c.getSerie() + "\",\"numero\":\"" + c.getNumero() + "\",\"total\":\"" + c.getTotal() + "\"}", error));
    }

    private String roles(UsuarioAutenticado usuario) {
        if (usuario == null) return null;
        List<String> roles = new ArrayList<>();
        if (usuario.admin()) roles.add("ROLE_ADMIN");
        if (usuario.adminTienda()) roles.add("ROLE_ADMIN_TIENDA");
        if (usuario.vendedor()) roles.add("ROLE_VENDEDOR");
        if (usuario.cliente()) roles.add("ROLE_CLIENTE");
        return String.join(",", roles);
    }

    private void validarTiendaEnAlcance(Long tiendaId, UsuarioAutenticado usuario, String accion) {
        if (!usuario.tieneTienda(tiendaId)) throw new AccessDeniedException("No tiene alcance de tienda para " + accion);
    }

    private void validarClientePropio(Long clienteId, UsuarioAutenticado usuario, String accion) {
        if (usuario.clienteId() == null || !Objects.equals(clienteId, usuario.clienteId())) throw new AccessDeniedException("El cliente autenticado no tiene alcance para " + accion);
    }

    private String limpiar(String value) { return StringUtils.hasText(value) ? value.trim() : null; }
    private String nullSafe(String value) { return value == null ? "" : value; }
}
