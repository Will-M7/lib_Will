package com.libwill.inventario.service;

import com.libwill.inventario.dto.AuditoriaEventoRequest;
import com.libwill.inventario.dto.ReporteMovimientosPorTipoResponse;
import com.libwill.inventario.dto.ReporteMovimientosResumenResponse;
import com.libwill.inventario.dto.ReporteStockBajoResponse;
import com.libwill.inventario.entity.MovimientoInventario;
import com.libwill.inventario.entity.StockProducto;
import com.libwill.inventario.entity.TipoMovimiento;
import com.libwill.inventario.repository.MovimientoInventarioRepository;
import com.libwill.inventario.repository.StockProductoRepository;
import com.libwill.inventario.security.UsuarioAutenticado;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReporteInventarioService {
    private final StockProductoRepository stockRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final AuditoriaClientService auditoria;

    public List<ReporteStockBajoResponse> stockBajo(Authentication authentication) {
        UsuarioAutenticado usuario = validarAdministrativo(authentication);
        auditar(authentication, "INVENTARIO_STOCK_BAJO", null);
        return stockRepository.buscarStockBajo().stream()
                .filter(stock -> usuario.admin() || usuario.tieneTienda(stock.getTiendaId()))
                .map(this::toStockBajo)
                .sorted(Comparator.comparing(ReporteStockBajoResponse::tiendaId)
                        .thenComparing(ReporteStockBajoResponse::productoId))
                .toList();
    }

    public ReporteMovimientosResumenResponse resumenMovimientos(Long tiendaId, Long productoId, LocalDateTime desde,
                                                                LocalDateTime hasta, Authentication authentication) {
        UsuarioAutenticado usuario = validarAdministrativo(authentication);
        if (tiendaId != null && !usuario.admin() && !usuario.tieneTienda(tiendaId)) {
            throw new AccessDeniedException("El usuario no tiene alcance de tienda para consultar reportes");
        }
        List<MovimientoInventario> movimientos = movimientoRepository.buscarParaReporte(tiendaId, productoId, desde, hasta).stream()
                .filter(movimiento -> usuario.admin() || usuario.tieneTienda(movimiento.getTiendaId()))
                .toList();
        auditar(authentication, "INVENTARIO_MOVIMIENTOS_RESUMEN", tiendaId);
        List<ReporteMovimientosPorTipoResponse> porTipo = movimientos.stream()
                .collect(Collectors.groupingBy(MovimientoInventario::getTipoMovimiento))
                .entrySet().stream()
                .map(entry -> new ReporteMovimientosPorTipoResponse(
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream().mapToInt(MovimientoInventario::getCantidad).sum()
                ))
                .sorted(Comparator.comparing(response -> response.tipoMovimiento().name()))
                .toList();
        return new ReporteMovimientosResumenResponse(
                movimientos.size(),
                sumar(movimientos, movimiento -> movimiento.getTipoMovimiento() == TipoMovimiento.INGRESO),
                sumar(movimientos, movimiento -> movimiento.getTipoMovimiento() == TipoMovimiento.SALIDA),
                sumar(movimientos, movimiento -> movimiento.getTipoMovimiento() == TipoMovimiento.RESERVA),
                sumar(movimientos, movimiento -> movimiento.getTipoMovimiento() == TipoMovimiento.LIBERACION_RESERVA),
                sumar(movimientos, movimiento -> movimiento.getTipoMovimiento() == TipoMovimiento.CONFIRMACION_RESERVA),
                sumar(movimientos, movimiento -> movimiento.getTipoMovimiento() == TipoMovimiento.REPOSICION),
                porTipo
        );
    }

    private UsuarioAutenticado validarAdministrativo(Authentication authentication) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        if (!usuario.admin() && !usuario.adminTienda() && !usuario.vendedor()) {
            throw new AccessDeniedException("El usuario no tiene permisos para consultar reportes administrativos");
        }
        if (!usuario.admin() && usuario.tiendaIds().isEmpty()) {
            throw new AccessDeniedException("El usuario no tiene tiendas asignadas para consultar reportes");
        }
        return usuario;
    }

    private ReporteStockBajoResponse toStockBajo(StockProducto stock) {
        int disponibilidadEfectiva = stock.getCantidadDisponible() - stock.getCantidadReservada();
        return new ReporteStockBajoResponse(
                stock.getId(),
                stock.getTiendaId(),
                stock.getProductoId(),
                stock.getCantidadDisponible(),
                stock.getCantidadReservada(),
                stock.getStockMinimo(),
                disponibilidadEfectiva,
                stock.getActivo()
        );
    }

    private int sumar(List<MovimientoInventario> movimientos, Predicate<MovimientoInventario> predicate) {
        return movimientos.stream().filter(predicate).mapToInt(MovimientoInventario::getCantidad).sum();
    }

    private void auditar(Authentication authentication, String reporte, Long tiendaId) {
        UsuarioAutenticado usuario = UsuarioAutenticado.from(authentication);
        Map<String, Object> detalle = Map.of("reporte", reporte);
        auditoria.registrar(new AuditoriaEventoRequest(
                "inventario-service",
                "REPORTE_CONSULTADO",
                "REPORTE",
                reporte,
                usuario.usuarioId(),
                authentication != null ? authentication.getName() : null,
                authentication != null ? authentication.getAuthorities().toString() : null,
                tiendaId,
                null,
                usuario.clienteId(),
                null,
                "ADMIN",
                null,
                null,
                null,
                "OK",
                detalle.toString(),
                null
        ));
    }
}
