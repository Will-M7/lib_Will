package com.libwill.inventario.service;

import com.libwill.inventario.dto.DescuentoStockRequest;
import com.libwill.inventario.dto.ConfirmarReservaStockRequest;
import com.libwill.inventario.dto.IngresoStockRequest;
import com.libwill.inventario.dto.ProductoResumenResponse;
import com.libwill.inventario.dto.MovimientoInventarioResponse;
import com.libwill.inventario.dto.ReservaStockRequest;
import com.libwill.inventario.dto.ReposicionStockRequest;
import com.libwill.inventario.dto.StockResponse;
import com.libwill.inventario.dto.AuditoriaEventoRequest;
import com.libwill.inventario.entity.MovimientoInventario;
import com.libwill.inventario.entity.StockProducto;
import com.libwill.inventario.entity.TipoMovimiento;
import com.libwill.inventario.exception.BusinessException;
import com.libwill.inventario.exception.ResourceNotFoundException;
import com.libwill.inventario.exception.StockConcurrencyException;
import com.libwill.inventario.repository.MovimientoInventarioRepository;
import com.libwill.inventario.repository.StockProductoRepository;
import jakarta.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import com.libwill.inventario.security.UsuarioAutenticado;
import com.libwill.inventario.dto.ProductoTiendaResponse;

@Service
@RequiredArgsConstructor
public class InventarioService {
    private static final int MAX_CONCURRENCY_ATTEMPTS = 3;
    private static final String CONCURRENCY_MESSAGE = "El stock fue modificado por otra operacion. Intente nuevamente.";

    private final StockProductoRepository stockProductoRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final CatalogoProductoValidator catalogoProductoValidator;
    private final TiendaValidator tiendaValidator;
    private final TransactionTemplate transactionTemplate;
    private final AuditoriaClientService auditoria;

    @Transactional(readOnly = true)
    public StockResponse obtenerStock(Long tiendaId, Long productoId) {
        ProductoResumenResponse producto = catalogoProductoValidator.validarProducto(productoId);
        tiendaValidator.validarTiendaOperativa(tiendaId);
        StockProducto stock = stockProductoRepository.findByProductoIdAndTiendaId(productoId, tiendaId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado para producto " + productoId + " en tienda " + tiendaId));
        return toStockResponse(stock, producto);
    }

    public StockResponse obtenerStock(Long tiendaId, Long productoId, Authentication authentication) {
        validarAlcanceTienda(tiendaId, authentication);
        return obtenerStock(tiendaId, productoId);
    }

    @Transactional(readOnly = true)
    public List<ProductoTiendaResponse> listarProductosTienda(Long tiendaId, Authentication authentication) {
        validarAlcanceTienda(tiendaId, authentication);
        tiendaValidator.validarTiendaOperativa(tiendaId);
        return stockProductoRepository.findByTiendaIdOrderByProductoIdAsc(tiendaId).stream().map(stock -> {
            ProductoResumenResponse producto = catalogoProductoValidator.validarProducto(stock.getProductoId());
            return new ProductoTiendaResponse(producto.id(), producto.nombre(), producto.sku(), tiendaId,
                    stock.getCantidadDisponible(), stock.getCantidadReservada(), disponibilidadEfectiva(stock),
                    stock.getActivoEnTienda(), stock.getVisibleEnTienda());
        }).toList();
    }

    public StockResponse registrarIngreso(Long tiendaId, Long productoId, IngresoStockRequest request) {
        return transactionTemplate.execute(status -> registrarIngresoEnTransaccion(tiendaId, productoId, request));
    }

    public StockResponse registrarIngreso(Long tiendaId, Long productoId, IngresoStockRequest request, Authentication authentication) {
        validarAlcanceTienda(tiendaId, authentication);
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (usuario.vendedor() || usuario.cliente()) throw new AccessDeniedException("No puede modificar stock");
        return registrarIngreso(tiendaId, productoId, request);
    }

    private StockResponse registrarIngresoEnTransaccion(Long tiendaId, Long productoId, IngresoStockRequest request) {
        ProductoResumenResponse producto = catalogoProductoValidator.validarProducto(productoId);
        tiendaValidator.validarTiendaOperativa(tiendaId);
        StockProducto stock = stockProductoRepository.findByProductoIdAndTiendaId(productoId, tiendaId)
                .orElseGet(() -> nuevoStock(productoId, tiendaId, request.stockMinimo()));
        int anterior = stock.getCantidadDisponible();
        stock.setCantidadDisponible(anterior + request.cantidad());
        stock.setStockMinimo(request.stockMinimo() == null ? stock.getStockMinimo() : request.stockMinimo());
        stock = stockProductoRepository.save(stock);
        registrarMovimiento(UUID.randomUUID().toString(), "INGRESO", productoId, tiendaId, TipoMovimiento.INGRESO, request.cantidad(), anterior, stock.getCantidadDisponible(), request.motivo(), request.referencia());
        auditar("INVENTARIO_INGRESO", productoId, tiendaId, null, request.cantidad(), anterior, stock.getCantidadDisponible(), "EXITOSO", null);
        return toStockResponse(stock, producto);
    }

    public StockResponse descontar(DescuentoStockRequest request) {
        return ejecutarConRetryDeConcurrencia(() -> descontarEnTransaccion(request));
    }

    private StockResponse descontarEnTransaccion(DescuentoStockRequest request) {
        Long tiendaId = request.tiendaId();
        ProductoResumenResponse producto = catalogoProductoValidator.validarProducto(request.productoId());
        tiendaValidator.validarTiendaOperativa(tiendaId);
        StockProducto stock = buscarStock(request.productoId(), tiendaId);
        if (movimientoYaProcesado(request.operacionId(), request.lineaId(), request.productoId(), tiendaId, TipoMovimiento.SALIDA)) {
            return toStockResponse(stock, producto);
        }
        int disponibilidadEfectiva = disponibilidadEfectiva(stock);
        if (request.cantidad() > disponibilidadEfectiva) {
            throw new BusinessException("Stock insuficiente en tienda " + tiendaId + " para producto " + request.productoId());
        }
        int anterior = stock.getCantidadDisponible();
        stock.setCantidadDisponible(anterior - request.cantidad());
        validarStockNoNegativo(stock);
        stock = stockProductoRepository.save(stock);
        registrarMovimiento(request.operacionId(), request.lineaId(), request.productoId(), tiendaId, TipoMovimiento.SALIDA, request.cantidad(), anterior, stock.getCantidadDisponible(), request.motivo(), request.referencia());
        auditar("INVENTARIO_DESCUENTO", request.productoId(), tiendaId, request.operacionId(), request.cantidad(), anterior, stock.getCantidadDisponible(), "EXITOSO", null);
        return toStockResponse(stock, producto);
    }

    public StockResponse reservar(ReservaStockRequest request) {
        return ejecutarConRetryDeConcurrencia(() -> reservarEnTransaccion(request));
    }

    private StockResponse reservarEnTransaccion(ReservaStockRequest request) {
        Long tiendaId = request.tiendaId();
        ProductoResumenResponse producto = catalogoProductoValidator.validarProducto(request.productoId());
        tiendaValidator.validarTiendaOperativa(tiendaId);
        StockProducto stock = buscarStock(request.productoId(), tiendaId);
        if (movimientoYaProcesado(request.operacionId(), request.lineaId(), request.productoId(), tiendaId, TipoMovimiento.RESERVA)) {
            return toStockResponse(stock, producto);
        }
        int disponibilidadEfectiva = disponibilidadEfectiva(stock);
        if (request.cantidad() > disponibilidadEfectiva) {
            throw new BusinessException("Stock insuficiente en tienda " + tiendaId + " para producto " + request.productoId());
        }
        int anterior = disponibilidadEfectiva;
        stock.setCantidadReservada(stock.getCantidadReservada() + request.cantidad());
        validarStockNoNegativo(stock);
        stock = stockProductoRepository.save(stock);
        registrarMovimiento(request.operacionId(), request.lineaId(), request.productoId(), tiendaId, TipoMovimiento.RESERVA, request.cantidad(), anterior, disponibilidadEfectiva(stock), request.motivo(), request.referencia());
        auditar("INVENTARIO_RESERVA", request.productoId(), tiendaId, request.operacionId(), request.cantidad(), anterior, disponibilidadEfectiva(stock), "EXITOSO", null);
        return toStockResponse(stock, producto);
    }

    public StockResponse liberarReserva(ReservaStockRequest request) {
        return ejecutarConRetryDeConcurrencia(() -> liberarReservaEnTransaccion(request));
    }

    private StockResponse liberarReservaEnTransaccion(ReservaStockRequest request) {
        Long tiendaId = request.tiendaId();
        ProductoResumenResponse producto = catalogoProductoValidator.validarProducto(request.productoId());
        tiendaValidator.validarTiendaOperativa(tiendaId);
        StockProducto stock = buscarStock(request.productoId(), tiendaId);
        if (movimientoYaProcesado(request.operacionId(), request.lineaId(), request.productoId(), tiendaId, TipoMovimiento.LIBERACION_RESERVA)) {
            return toStockResponse(stock, producto);
        }
        if (request.cantidad() > stock.getCantidadReservada()) {
            throw new BusinessException("No hay reservas suficientes para liberar en tienda " + tiendaId + " para producto " + request.productoId());
        }
        int anterior = disponibilidadEfectiva(stock);
        stock.setCantidadReservada(stock.getCantidadReservada() - request.cantidad());
        validarStockNoNegativo(stock);
        stock = stockProductoRepository.save(stock);
        registrarMovimiento(request.operacionId(), request.lineaId(), request.productoId(), tiendaId, TipoMovimiento.LIBERACION_RESERVA, request.cantidad(), anterior, disponibilidadEfectiva(stock), request.motivo(), request.referencia());
        auditar("INVENTARIO_LIBERACION_RESERVA", request.productoId(), tiendaId, request.operacionId(), request.cantidad(), anterior, disponibilidadEfectiva(stock), "EXITOSO", null);
        return toStockResponse(stock, producto);
    }

    public StockResponse confirmarReserva(ConfirmarReservaStockRequest request) {
        return ejecutarConRetryDeConcurrencia(() -> confirmarReservaEnTransaccion(request));
    }

    private StockResponse confirmarReservaEnTransaccion(ConfirmarReservaStockRequest request) {
        Long tiendaId = request.tiendaId();
        ProductoResumenResponse producto = catalogoProductoValidator.validarProducto(request.productoId());
        tiendaValidator.validarTiendaOperativa(tiendaId);
        StockProducto stock = buscarStock(request.productoId(), tiendaId);
        if (movimientoYaProcesado(request.operacionId(), request.lineaId(), request.productoId(), tiendaId, TipoMovimiento.CONFIRMACION_RESERVA)) {
            return toStockResponse(stock, producto);
        }
        if (request.cantidad() > stock.getCantidadReservada()) {
            throw new BusinessException("No hay reservas suficientes para confirmar en tienda " + tiendaId + " para producto " + request.productoId());
        }
        if (request.cantidad() > stock.getCantidadDisponible()) {
            throw new BusinessException("Stock fisico insuficiente en tienda " + tiendaId + " para producto " + request.productoId());
        }
        int anterior = stock.getCantidadDisponible();
        stock.setCantidadReservada(stock.getCantidadReservada() - request.cantidad());
        stock.setCantidadDisponible(anterior - request.cantidad());
        validarStockNoNegativo(stock);
        stock = stockProductoRepository.save(stock);
        registrarMovimiento(
                request.operacionId(),
                request.lineaId(),
                request.productoId(),
                tiendaId,
                TipoMovimiento.CONFIRMACION_RESERVA,
                request.cantidad(),
                anterior,
                stock.getCantidadDisponible(),
                request.motivo(),
                request.referencia()
        );
        auditar("INVENTARIO_CONFIRMACION_RESERVA", request.productoId(), tiendaId, request.operacionId(), request.cantidad(), anterior, stock.getCantidadDisponible(), "EXITOSO", null);
        return toStockResponse(stock, producto);
    }

    public StockResponse reponer(ReposicionStockRequest request) {
        return ejecutarConRetryDeConcurrencia(() -> reponerEnTransaccion(request));
    }

    private StockResponse reponerEnTransaccion(ReposicionStockRequest request) {
        Long tiendaId = request.tiendaId();
        ProductoResumenResponse producto = catalogoProductoValidator.validarProducto(request.productoId());
        tiendaValidator.validarTiendaOperativa(tiendaId);
        StockProducto stock = buscarStock(request.productoId(), tiendaId);
        if (movimientoYaProcesado(request.operacionId(), request.lineaId(), request.productoId(), tiendaId, TipoMovimiento.REPOSICION)) {
            return toStockResponse(stock, producto);
        }
        int anterior = stock.getCantidadDisponible();
        stock.setCantidadDisponible(anterior + request.cantidad());
        validarStockNoNegativo(stock);
        stock = stockProductoRepository.save(stock);
        registrarMovimiento(
                request.operacionId(),
                request.lineaId(),
                request.productoId(),
                tiendaId,
                TipoMovimiento.REPOSICION,
                request.cantidad(),
                anterior,
                stock.getCantidadDisponible(),
                request.motivo(),
                request.referencia()
        );
        auditar("INVENTARIO_REPOSICION", request.productoId(), tiendaId, request.operacionId(), request.cantidad(), anterior, stock.getCantidadDisponible(), "EXITOSO", null);
        return toStockResponse(stock, producto);
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventarioResponse> listarMovimientos() {
        return movimientoRepository.findAll().stream().map(this::toMovimientoResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventarioResponse> listarMovimientosPorProducto(Long tiendaId, Long productoId) {
        catalogoProductoValidator.validarProducto(productoId);
        tiendaValidator.validarTiendaOperativa(tiendaId);
        return movimientoRepository.findByProductoIdAndTiendaIdOrderByFechaMovimientoDesc(productoId, tiendaId).stream()
                .map(this::toMovimientoResponse)
                .toList();
    }

    private StockProducto nuevoStock(Long productoId, Long tiendaId, Integer stockMinimo) {
        return StockProducto.builder()
                .productoId(productoId)
                .tiendaId(tiendaId)
                .cantidadDisponible(0)
                .cantidadReservada(0)
                .stockMinimo(stockMinimo == null ? 0 : stockMinimo)
                .activo(Boolean.TRUE)
                .activoEnTienda(Boolean.TRUE)
                .visibleEnTienda(Boolean.TRUE)
                .version(0L)
                .build();
    }

    private void validarAlcanceTienda(Long tiendaId, Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (!usuario.admin() && !usuario.tieneTienda(tiendaId)) {
            auditoria.registrar(new AuditoriaEventoRequest("inventario-service", "INTENTO_ACCESO_TIENDA_NO_AUTORIZADO",
                    "TIENDA", String.valueOf(tiendaId), usuario.usuarioId(), null, null, tiendaId, null,
                    usuario.clienteId(), null, null, null, null, null, "RECHAZADO", null, "Tienda fuera de alcance"));
            throw new AccessDeniedException("No tiene alcance para la tienda " + tiendaId);
        }
    }

    private StockProducto buscarStock(Long productoId, Long tiendaId) {
        return stockProductoRepository.findByProductoIdAndTiendaId(productoId, tiendaId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock no encontrado para producto " + productoId + " en tienda " + tiendaId));
    }

    private int disponibilidadEfectiva(StockProducto stock) {
        return stock.getCantidadDisponible() - stock.getCantidadReservada();
    }

    private StockResponse ejecutarConRetryDeConcurrencia(OperacionInventario operacion) {
        RuntimeException ultimoConflicto = null;
        for (int intento = 1; intento <= MAX_CONCURRENCY_ATTEMPTS; intento++) {
            try {
                return transactionTemplate.execute(status -> operacion.ejecutar());
            } catch (RuntimeException ex) {
                if (!esConflictoReintentable(ex)) {
                    throw ex;
                }
                ultimoConflicto = ex;
            }
        }
        throw new StockConcurrencyException(CONCURRENCY_MESSAGE, ultimoConflicto);
    }

    private void auditar(String accion, Long productoId, Long tiendaId, String operacionId, Integer cantidad, Integer anterior, Integer nuevo, String resultado, String errorMensaje) {
        auditoria.registrar(new AuditoriaEventoRequest(
                "inventario-service",
                accion,
                "STOCK_PRODUCTO",
                productoId + "@" + tiendaId,
                null,
                null,
                null,
                tiendaId,
                null,
                null,
                operacionId,
                null,
                null,
                anterior == null ? null : anterior.toString(),
                nuevo == null ? null : nuevo.toString(),
                resultado,
                "{\"productoId\":" + productoId + ",\"tiendaId\":" + tiendaId + ",\"cantidad\":" + cantidad + "}",
                errorMensaje
        ));
    }

    private boolean esConflictoReintentable(RuntimeException ex) {
        return ex instanceof OptimisticLockingFailureException
                || ex instanceof ObjectOptimisticLockingFailureException
                || ex instanceof OptimisticLockException
                || ex instanceof DataIntegrityViolationException;
    }

    private void validarStockNoNegativo(StockProducto stock) {
        if (stock.getCantidadDisponible() < 0) {
            throw new BusinessException("El stock disponible no puede quedar negativo");
        }
        if (stock.getCantidadReservada() < 0) {
            throw new BusinessException("El stock reservado no puede quedar negativo");
        }
        if (disponibilidadEfectiva(stock) < 0) {
            throw new BusinessException("Stock insuficiente en tienda " + stock.getTiendaId() + " para producto " + stock.getProductoId());
        }
    }

    private boolean movimientoYaProcesado(String operacionId, String lineaId, Long productoId, Long tiendaId, TipoMovimiento tipo) {
        return movimientoRepository.findByOperacionIdAndLineaIdAndProductoIdAndTiendaIdAndTipoMovimiento(
                operacionId,
                lineaId,
                productoId,
                tiendaId,
                tipo
        ).isPresent();
    }

    private void registrarMovimiento(String operacionId, String lineaId, Long productoId, Long tiendaId, TipoMovimiento tipo, Integer cantidad, Integer anterior, Integer nuevo, String motivo, String referencia) {
        movimientoRepository.save(MovimientoInventario.builder()
                .productoId(productoId)
                .tiendaId(tiendaId)
                .operacionId(operacionId)
                .lineaId(lineaId)
                .tipoMovimiento(tipo)
                .cantidad(cantidad)
                .stockAnterior(anterior)
                .stockNuevo(nuevo)
                .motivo(motivo)
                .referencia(referencia)
                .fechaMovimiento(LocalDateTime.now())
                .build());
    }

    private StockResponse toStockResponse(StockProducto stock, ProductoResumenResponse producto) {
        return new StockResponse(
                stock.getId(),
                stock.getProductoId(),
                stock.getTiendaId(),
                stock.getCantidadDisponible(),
                stock.getCantidadReservada(),
                disponibilidadEfectiva(stock),
                stock.getStockMinimo(),
                stock.getActivo(),
                producto
        );
    }

    private MovimientoInventarioResponse toMovimientoResponse(MovimientoInventario movimiento) {
        return new MovimientoInventarioResponse(
                movimiento.getId(),
                movimiento.getProductoId(),
                movimiento.getTiendaId(),
                movimiento.getOperacionId(),
                movimiento.getLineaId(),
                movimiento.getTipoMovimiento(),
                movimiento.getCantidad(),
                movimiento.getStockAnterior(),
                movimiento.getStockNuevo(),
                movimiento.getMotivo(),
                movimiento.getReferencia(),
                movimiento.getFechaMovimiento()
        );
    }

    @FunctionalInterface
    private interface OperacionInventario {
        StockResponse ejecutar();
    }

}
