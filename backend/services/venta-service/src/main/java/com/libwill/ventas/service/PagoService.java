package com.libwill.ventas.service;

import com.libwill.ventas.config.PagosStorageProperties;
import com.libwill.ventas.dto.*;
import com.libwill.ventas.entity.*;
import com.libwill.ventas.exception.BusinessException;
import com.libwill.ventas.exception.ResourceNotFoundException;
import com.libwill.ventas.repository.PagoVentaRepository;
import com.libwill.ventas.repository.VentaRepository;
import com.libwill.ventas.security.UsuarioAutenticado;
import jakarta.persistence.criteria.Predicate;
import java.io.IOException;
import java.math.RoundingMode;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.MediaType;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class PagoService {
    private static final Set<MediaType> CONTENT_TYPES_PERMITIDOS = Set.of(
            MediaType.IMAGE_JPEG,
            MediaType.IMAGE_PNG,
            MediaType.valueOf("image/webp"),
            MediaType.APPLICATION_PDF
    );
    private static final Set<EstadoPago> PAGOS_ACTIVOS = Set.of(EstadoPago.PENDIENTE, EstadoPago.EN_REVISION, EstadoPago.APROBADO);

    private final PagoVentaRepository pagoRepository;
    private final VentaRepository ventaRepository;
    private final VentaService ventaService;
    private final AuditoriaClientService auditoria;
    private final PagosStorageProperties storageProperties;
    private final org.springframework.beans.factory.ObjectProvider<ComprobanteService> comprobanteServiceProvider;
    private final DeliveryIntegrationService deliveryIntegration;
    private final OutboxService outbox;

    @Transactional
    public PagoResponse registrar(Long ventaId, RegistrarPagoRequest request, Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        String operacionId = StringUtils.hasText(request.operacionId()) ? request.operacionId().trim() : UUID.randomUUID().toString();
        Optional<PagoVenta> existente = pagoRepository.findByOperacionId(operacionId);
        if (existente.isPresent()) {
            validarPuedeVerPago(existente.get(), usuario);
            return toResponse(existente.get());
        }

        Venta venta = buscarVenta(ventaId);
        validarRegistroPago(venta, request, usuario);
        if (pagoRepository.existsByVentaIdAndActivoTrueAndEstadoPagoIn(ventaId, PAGOS_ACTIVOS)) {
            throw new BusinessException("Ya existe un pago activo para la venta " + ventaId);
        }

        PagoVenta pago = PagoVenta.builder()
                .ventaId(venta.getId())
                .clienteId(venta.getClienteId())
                .tiendaId(venta.getTiendaId())
                .metodoPago(request.metodoPago())
                .estadoPago(EstadoPago.PENDIENTE)
                .monto(request.monto().setScale(2, RoundingMode.HALF_UP))
                .moneda(StringUtils.hasText(request.moneda()) ? request.moneda().trim().toUpperCase(Locale.ROOT) : "PEN")
                .referenciaOperacion(limpiar(request.referenciaOperacion()))
                .observacionCliente(limpiar(request.observacionCliente()))
                .fechaRegistro(LocalDateTime.now())
                .operacionId(operacionId)
                .activo(true)
                .build();
        PagoVenta guardado = pagoRepository.save(pago);
        auditar("PAGO_REGISTRADO", guardado, usuario, null, EstadoPago.PENDIENTE.name(), "EXITOSO", null);
        return toResponse(guardado);
    }

    public PagoResponse registrarInvitado(String codigoSeguimiento, RegistrarPagoRequest request) {
        Venta venta = ventaRepository.findByCodigoSeguimiento(codigoSeguimiento)
                .orElseThrow(() -> new ResourceNotFoundException("Codigo de seguimiento no encontrado"));
        if (venta.getTipoCliente() != TipoCliente.INVITADO) throw new AccessDeniedException("La venta no es invitada");
        return registrar(venta.getId(), request, null);
    }

    public PagoResponse subirComprobanteInvitado(String codigoSeguimiento, Long pagoId, MultipartFile archivo) {
        Venta venta = ventaRepository.findByCodigoSeguimiento(codigoSeguimiento)
                .orElseThrow(() -> new ResourceNotFoundException("Codigo de seguimiento no encontrado"));
        PagoVenta pago = buscarPago(pagoId);
        if (!Objects.equals(pago.getVentaId(), venta.getId()) || venta.getTipoCliente() != TipoCliente.INVITADO) throw new AccessDeniedException("Pago fuera de alcance");
        return subirComprobante(pagoId, archivo, null);
    }

    @Transactional
    public PagoResponse subirComprobante(Long pagoId, MultipartFile archivo, Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        PagoVenta pago = buscarPago(pagoId);
        validarPuedeRegistrarComprobante(pago, usuario);
        validarArchivo(archivo, pago, usuario);

        String contentType = archivo.getContentType();
        String original = archivo.getOriginalFilename();
        String extension = extensionSegura(original, contentType);
        String nombreFisico = "pago-" + pago.getId() + "-" + UUID.randomUUID() + extension;
        Path storageDir = Paths.get(storageProperties.storagePath()).toAbsolutePath().normalize();
        Path destino = storageDir.resolve(nombreFisico).normalize();
        if (!destino.startsWith(storageDir)) {
            throw new BusinessException("Ruta de comprobante no valida");
        }
        try {
            Files.createDirectories(storageDir);
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            auditar("PAGO_ARCHIVO_RECHAZADO", pago, usuario, pago.getEstadoPago().name(), pago.getEstadoPago().name(), "FALLIDO", ex.getMessage());
            throw new BusinessException("No se pudo guardar el comprobante de pago");
        }

        String estadoAnterior = pago.getEstadoPago().name();
        pago.setComprobanteArchivoNombre(sanitizarNombre(original));
        pago.setComprobanteArchivoPath(destino.toString());
        pago.setComprobanteContentType(contentType);
        pago.setComprobanteTamanoBytes(archivo.getSize());
        pago.setFechaSubidaComprobante(LocalDateTime.now());
        pago.setEstadoPago(EstadoPago.EN_REVISION);
        PagoVenta guardado = pagoRepository.save(pago);
        auditar("PAGO_COMPROBANTE_SUBIDO", guardado, usuario, estadoAnterior, EstadoPago.EN_REVISION.name(), "EXITOSO", null);
        return toResponse(guardado);
    }

    @Transactional
    public PagoResponse aprobar(Long pagoId, RevisarPagoRequest request, Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        PagoVenta pago = buscarPago(pagoId);
        validarPuedeRevisarPago(pago, usuario, "aprobar");
        if (pago.getEstadoPago() == EstadoPago.APROBADO) {
            return toResponse(pago);
        }
        if (pago.getEstadoPago() != EstadoPago.EN_REVISION) {
            throw new BusinessException("Solo se pueden aprobar pagos en revision");
        }
        try {
            ventaService.confirmarPago(pago.getVentaId());
        } catch (RuntimeException ex) {
            auditar("PAGO_CONFIRMACION_VENTA_FALLIDA", pago, usuario, pago.getEstadoPago().name(), pago.getEstadoPago().name(), "FALLIDO", ex.getMessage());
            throw ex;
        }
        String estadoAnterior = pago.getEstadoPago().name();
        pago.setEstadoPago(EstadoPago.APROBADO);
        pago.setObservacionRevision(limpiar(request == null ? null : request.observacionRevision()));
        pago.setFechaRevision(LocalDateTime.now());
        pago.setRevisadoPorUsuarioId(usuario.usuarioId());
        pago.setRevisadoPorUsername(authentication == null ? null : authentication.getName());
        PagoVenta guardado = pagoRepository.save(pago);
        auditar("PAGO_APROBADO", guardado, usuario, estadoAnterior, EstadoPago.APROBADO.name(), "EXITOSO", null);
        outbox.registrar("PAGO", guardado.getId(), "PAGO_APROBADO", DomainEventPayload.of(
                "pagoId", guardado.getId(),
                "ventaId", guardado.getVentaId(),
                "operacionId", guardado.getOperacionId(),
                "tiendaId", guardado.getTiendaId(),
                "estadoPago", guardado.getEstadoPago()
        ));
        generarComprobanteOnlineBestEffort(guardado);
        deliveryIntegration.activarBestEffort(guardado.getVentaId());
        return toResponse(guardado);
    }

    @Transactional
    public PagoResponse rechazar(Long pagoId, RevisarPagoRequest request, Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        PagoVenta pago = buscarPago(pagoId);
        validarPuedeRevisarPago(pago, usuario, "rechazar");
        if (pago.getEstadoPago() == EstadoPago.RECHAZADO) {
            return toResponse(pago);
        }
        if (pago.getEstadoPago() != EstadoPago.EN_REVISION) {
            throw new BusinessException("Solo se pueden rechazar pagos en revision");
        }
        String observacion = limpiar(request == null ? null : request.observacionRevision());
        if (!StringUtils.hasText(observacion)) {
            throw new BusinessException("La observacionRevision es obligatoria para rechazar un pago");
        }
        String estadoAnterior = pago.getEstadoPago().name();
        pago.setEstadoPago(EstadoPago.RECHAZADO);
        pago.setObservacionRevision(observacion);
        pago.setFechaRevision(LocalDateTime.now());
        pago.setRevisadoPorUsuarioId(usuario.usuarioId());
        pago.setRevisadoPorUsername(authentication == null ? null : authentication.getName());
        PagoVenta guardado = pagoRepository.save(pago);
        auditar("PAGO_RECHAZADO", guardado, usuario, estadoAnterior, EstadoPago.RECHAZADO.name(), "EXITOSO", null);
        deliveryIntegration.cancelarBestEffort(guardado.getVentaId());
        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public PagoResponse obtener(Long pagoId, Authentication authentication) {
        PagoVenta pago = buscarPago(pagoId);
        validarPuedeVerPago(pago, UsuarioAutenticado.from(authentication));
        return toResponse(pago);
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listarPorVenta(Long ventaId, Authentication authentication) {
        List<PagoVenta> pagos = pagoRepository.findByVentaIdOrderByFechaRegistroDesc(ventaId);
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        pagos.forEach(pago -> validarPuedeVerPago(pago, usuario));
        return pagos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<PagoResponse> listar(PagoFiltro filtro, Pageable pageable, Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        Specification<PagoVenta> spec = specification(filtro, usuario);
        return pagoRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ComprobanteDescarga obtenerComprobante(Long pagoId, Authentication authentication) {
        PagoVenta pago = buscarPago(pagoId);
        validarPuedeVerPago(pago, UsuarioAutenticado.from(authentication));
        if (!StringUtils.hasText(pago.getComprobanteArchivoPath())) {
            throw new ResourceNotFoundException("El pago no tiene comprobante asociado");
        }
        try {
            Path path = Paths.get(pago.getComprobanteArchivoPath()).toAbsolutePath().normalize();
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Comprobante no encontrado");
            }
            return new ComprobanteDescarga(resource, pago.getComprobanteArchivoNombre(), pago.getComprobanteContentType());
        } catch (IOException ex) {
            throw new ResourceNotFoundException("Comprobante no encontrado");
        }
    }

    private void validarRegistroPago(Venta venta, RegistrarPagoRequest request, UsuarioAutenticado usuario) {
        if (venta.getCanalVenta() != CanalVenta.ONLINE) {
            throw new BusinessException("Solo se registran pagos online por este flujo");
        }
        if (venta.getEstado() != EstadoVenta.PENDIENTE_PAGO || venta.getEstadoPago() != EstadoPago.PENDIENTE) {
            throw new BusinessException("Solo se puede registrar pago de ventas pendientes de pago");
        }
        if (request.monto().setScale(2, RoundingMode.HALF_UP).compareTo(venta.getTotal().setScale(2, RoundingMode.HALF_UP)) != 0) {
            throw new BusinessException("El monto del pago debe coincidir exactamente con el total de la venta");
        }
        if (usuario.cliente()) {
            validarClientePropio(venta.getClienteId(), usuario, "registrar pago de la venta " + venta.getId());
            return;
        }
        if (!usuario.autenticado() && venta.getTipoCliente() == TipoCliente.INVITADO) return;
        if (usuario.admin()) {
            return;
        }
        throw new AccessDeniedException("No tiene permisos para registrar pagos online");
    }

    private void validarPuedeRegistrarComprobante(PagoVenta pago, UsuarioAutenticado usuario) {
        if (pago.getEstadoPago() != EstadoPago.PENDIENTE && pago.getEstadoPago() != EstadoPago.RECHAZADO) {
            throw new BusinessException("Solo se puede subir comprobante de pagos pendientes o rechazados");
        }
        if (usuario.cliente()) {
            validarClientePropio(pago.getClienteId(), usuario, "subir comprobante del pago " + pago.getId());
            return;
        }
        if (!usuario.autenticado() && pago.getClienteId() == null) return;
        if (usuario.admin()) {
            return;
        }
        throw new AccessDeniedException("No tiene permisos para subir comprobantes de pago");
    }

    private void validarPuedeVerPago(PagoVenta pago, UsuarioAutenticado usuario) {
        if (!usuario.autenticado() || usuario.admin()) {
            return;
        }
        if (usuario.adminTienda() || usuario.vendedor()) {
            validarTiendaEnAlcance(pago.getTiendaId(), usuario, "consultar pago " + pago.getId());
            return;
        }
        if (usuario.cliente()) {
            validarClientePropio(pago.getClienteId(), usuario, "consultar pago " + pago.getId());
            return;
        }
        auditar("PAGO_CONSULTA_RECHAZADA", pago, usuario, null, null, "RECHAZADO", "No tiene permisos para consultar pagos");
        throw new AccessDeniedException("No tiene permisos para consultar pagos");
    }

    private void validarPuedeRevisarPago(PagoVenta pago, UsuarioAutenticado usuario, String accion) {
        if (usuario.vendedor()) {
            validarTiendaEnAlcance(pago.getTiendaId(), usuario, accion + " pago " + pago.getId());
            Venta venta=buscarVenta(pago.getVentaId());
            if (!Objects.equals(venta.getVendedorAsignadoId(), usuario.usuarioId())) {
                auditar("INTENTO_APROBACION_NO_AUTORIZADA", pago, usuario, pago.getEstadoPago().name(), pago.getEstadoPago().name(), "RECHAZADO", "Venta asignada a otro vendedor");
                throw new AccessDeniedException("El pago solo puede ser revisado por el vendedor asignado");
            }
            return;
        }
        throw new AccessDeniedException("No tiene permisos para " + accion + " pagos");
    }

    private void validarClientePropio(Long clienteId, UsuarioAutenticado usuario, String accion) {
        if (usuario.clienteId() == null || !Objects.equals(clienteId, usuario.clienteId())) {
            throw new AccessDeniedException("El cliente autenticado no tiene alcance para " + accion);
        }
    }

    private void validarTiendaEnAlcance(Long tiendaId, UsuarioAutenticado usuario, String accion) {
        if (!usuario.tieneTienda(tiendaId)) {
            throw new AccessDeniedException("No tiene alcance de tienda para " + accion);
        }
    }

    private void validarArchivo(MultipartFile archivo, PagoVenta pago, UsuarioAutenticado usuario) {
        if (archivo == null || archivo.isEmpty()) {
            auditar("PAGO_ARCHIVO_RECHAZADO", pago, usuario, pago.getEstadoPago().name(), pago.getEstadoPago().name(), "RECHAZADO", "Archivo vacio");
            throw new BusinessException("El comprobante no puede estar vacio");
        }
        if (archivo.getSize() > storageProperties.maxFileSize().toBytes()) {
            auditar("PAGO_ARCHIVO_RECHAZADO", pago, usuario, pago.getEstadoPago().name(), pago.getEstadoPago().name(), "RECHAZADO", "Archivo excede tamano maximo");
            throw new BusinessException("El comprobante supera el tamano maximo permitido");
        }
        MediaType contentType;
        try {
            contentType = MediaType.parseMediaType(archivo.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : archivo.getContentType());
        } catch (InvalidMediaTypeException ex) {
            auditar("PAGO_ARCHIVO_RECHAZADO", pago, usuario, pago.getEstadoPago().name(), pago.getEstadoPago().name(), "RECHAZADO", "Content-Type invalido");
            throw new BusinessException("Tipo de archivo no permitido para comprobante");
        }
        if (!CONTENT_TYPES_PERMITIDOS.contains(contentType)) {
            auditar("PAGO_ARCHIVO_RECHAZADO", pago, usuario, pago.getEstadoPago().name(), pago.getEstadoPago().name(), "RECHAZADO", "Content-Type no permitido: " + contentType);
            throw new BusinessException("Tipo de archivo no permitido para comprobante");
        }
    }

    private Specification<PagoVenta> specification(PagoFiltro filtro, UsuarioAutenticado usuario) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filtro.estadoPago() != null) predicates.add(cb.equal(root.get("estadoPago"), filtro.estadoPago()));
            if (filtro.metodoPago() != null) predicates.add(cb.equal(root.get("metodoPago"), filtro.metodoPago()));
            if (filtro.tiendaId() != null) predicates.add(cb.equal(root.get("tiendaId"), filtro.tiendaId()));
            if (filtro.clienteId() != null) predicates.add(cb.equal(root.get("clienteId"), filtro.clienteId()));
            if (filtro.ventaId() != null) predicates.add(cb.equal(root.get("ventaId"), filtro.ventaId()));
            if (filtro.fechaDesde() != null) predicates.add(cb.greaterThanOrEqualTo(root.get("fechaRegistro"), filtro.fechaDesde()));
            if (filtro.fechaHasta() != null) predicates.add(cb.lessThanOrEqualTo(root.get("fechaRegistro"), filtro.fechaHasta()));

            if (usuario.admin()) {
                return cb.and(predicates.toArray(Predicate[]::new));
            }
            if (usuario.adminTienda() || usuario.vendedor()) {
                if (usuario.tiendaIds().isEmpty()) {
                    predicates.add(cb.disjunction());
                } else {
                    predicates.add(root.get("tiendaId").in(usuario.tiendaIds()));
                }
            } else if (usuario.cliente()) {
                if (usuario.clienteId() == null) {
                    predicates.add(cb.disjunction());
                } else {
                    predicates.add(cb.equal(root.get("clienteId"), usuario.clienteId()));
                }
            } else {
                predicates.add(cb.disjunction());
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private Venta buscarVenta(Long id) {
        return ventaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id " + id));
    }

    private PagoVenta buscarPago(Long id) {
        return pagoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado con id " + id));
    }

    private PagoResponse toResponse(PagoVenta pago) {
        return new PagoResponse(
                pago.getId(),
                pago.getVentaId(),
                pago.getClienteId(),
                pago.getTiendaId(),
                pago.getMetodoPago(),
                pago.getEstadoPago(),
                pago.getMonto(),
                pago.getMoneda(),
                pago.getReferenciaOperacion(),
                pago.getObservacionCliente(),
                pago.getObservacionRevision(),
                pago.getComprobanteArchivoNombre(),
                pago.getComprobanteContentType(),
                pago.getComprobanteTamanoBytes(),
                pago.getFechaRegistro(),
                pago.getFechaSubidaComprobante(),
                pago.getFechaRevision(),
                pago.getRevisadoPorUsuarioId(),
                pago.getRevisadoPorUsername(),
                pago.getOperacionId(),
                pago.getActivo()
        );
    }

    private void auditar(String accion, PagoVenta pago, UsuarioAutenticado usuario, String estadoAnterior, String estadoNuevo, String resultado, String errorMensaje) {
        auditoria.registrar(new AuditoriaEventoRequest(
                "venta-service",
                accion,
                "PAGO",
                pago.getId() == null ? pago.getOperacionId() : pago.getId().toString(),
                usuario.usuarioId(),
                null,
                roles(usuario),
                pago.getTiendaId(),
                null,
                pago.getClienteId(),
                pago.getOperacionId(),
                "ONLINE",
                null,
                estadoAnterior,
                estadoNuevo,
                resultado,
                "{\"ventaId\":" + pago.getVentaId() + ",\"monto\":\"" + pago.getMonto() + "\",\"metodoPago\":\"" + pago.getMetodoPago() + "\"}",
                errorMensaje
        ));
    }

    private String roles(UsuarioAutenticado usuario) {
        List<String> roles = new ArrayList<>();
        if (usuario.admin()) roles.add("ROLE_ADMIN");
        if (usuario.adminTienda()) roles.add("ROLE_ADMIN_TIENDA");
        if (usuario.vendedor()) roles.add("ROLE_VENDEDOR");
        if (usuario.cliente()) roles.add("ROLE_CLIENTE");
        return String.join(",", roles);
    }

    private String limpiar(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String sanitizarNombre(String original) {
        String nombre = StringUtils.hasText(original) ? Paths.get(original).getFileName().toString() : "comprobante";
        return nombre.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String extensionSegura(String original, String contentType) {
        String nombre = sanitizarNombre(original);
        int index = nombre.lastIndexOf('.');
        if (index >= 0 && index < nombre.length() - 1) {
            return nombre.substring(index).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9.]", "");
        }
        if (MediaType.IMAGE_JPEG_VALUE.equals(contentType)) return ".jpg";
        if (MediaType.IMAGE_PNG_VALUE.equals(contentType)) return ".png";
        if ("image/webp".equals(contentType)) return ".webp";
        if (MediaType.APPLICATION_PDF_VALUE.equals(contentType)) return ".pdf";
        return ".bin";
    }

    private void generarComprobanteOnlineBestEffort(PagoVenta pago) {
        try {
            comprobanteServiceProvider.ifAvailable(service ->
                    service.generarAutomaticoSiCorresponde(pago.getVentaId(), TipoComprobante.BOLETA, "COMPROBANTE-ONLINE-" + pago.getOperacionId()));
        } catch (RuntimeException ex) {
            auditar("COMPROBANTE_GENERACION_FALLIDA", pago, UsuarioAutenticado.from(null), null, null, "FALLIDO", ex.getMessage());
        }
    }

    public record ComprobanteDescarga(Resource resource, String filename, String contentType) {}
}
