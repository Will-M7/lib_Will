package com.libwill.inventario.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.inventario.dto.ReporteMovimientosResumenResponse;
import com.libwill.inventario.dto.ReporteStockBajoResponse;
import com.libwill.inventario.entity.MovimientoInventario;
import com.libwill.inventario.entity.StockProducto;
import com.libwill.inventario.entity.TipoMovimiento;
import com.libwill.inventario.repository.MovimientoInventarioRepository;
import com.libwill.inventario.repository.StockProductoRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@ExtendWith(MockitoExtension.class)
class ReporteInventarioServiceTest {
    @Mock StockProductoRepository stockRepository;
    @Mock MovimientoInventarioRepository movimientoRepository;
    @Mock AuditoriaClientService auditoria;

    private ReporteInventarioService service;

    @BeforeEach
    void setUp() {
        service = new ReporteInventarioService(stockRepository, movimientoRepository, auditoria);
    }

    @Test
    void listaStockBajoSegunAlcanceDeTienda() {
        when(stockRepository.buscarStockBajo()).thenReturn(List.of(
                stock(1L, 1L, 2, 0, 5),
                stock(2L, 2L, 1, 0, 5)
        ));

        List<ReporteStockBajoResponse> response = service.stockBajo(auth("vendedor", List.of("ROLE_VENDEDOR"), List.of(1L)));

        assertThat(response).hasSize(1);
        assertThat(response.get(0).tiendaId()).isEqualTo(1L);
        assertThat(response.get(0).disponibilidadEfectiva()).isEqualTo(2);
        verify(auditoria).registrar(any());
    }

    @Test
    void resumeMovimientosPorTipo() {
        when(movimientoRepository.buscarParaReporte(any(), any(), any(), any())).thenReturn(List.of(
                movimiento(TipoMovimiento.INGRESO, 10, 1L),
                movimiento(TipoMovimiento.SALIDA, 3, 1L),
                movimiento(TipoMovimiento.RESERVA, 2, 1L),
                movimiento(TipoMovimiento.CONFIRMACION_RESERVA, 2, 1L)
        ));

        ReporteMovimientosResumenResponse response = service.resumenMovimientos(1L, null, null, null,
                auth("admin", List.of("ROLE_ADMIN"), null));

        assertThat(response.totalMovimientos()).isEqualTo(4);
        assertThat(response.totalIngresos()).isEqualTo(10);
        assertThat(response.totalSalidas()).isEqualTo(3);
        assertThat(response.totalReservas()).isEqualTo(2);
        assertThat(response.totalConfirmacionesReserva()).isEqualTo(2);
        assertThat(response.porTipo()).hasSize(4);
    }

    @Test
    void clienteNoConsultaReportesInventario() {
        assertThatThrownBy(() -> service.stockBajo(auth("cliente", List.of("ROLE_CLIENTE"), List.of())))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("reportes administrativos");
    }

    private StockProducto stock(Long productoId, Long tiendaId, int disponible, int reservado, int minimo) {
        return StockProducto.builder()
                .id(productoId)
                .productoId(productoId)
                .tiendaId(tiendaId)
                .cantidadDisponible(disponible)
                .cantidadReservada(reservado)
                .stockMinimo(minimo)
                .activo(true)
                .build();
    }

    private MovimientoInventario movimiento(TipoMovimiento tipo, int cantidad, Long tiendaId) {
        return MovimientoInventario.builder()
                .id(1L)
                .productoId(1L)
                .tiendaId(tiendaId)
                .lineaId("L1")
                .tipoMovimiento(tipo)
                .cantidad(cantidad)
                .stockAnterior(10)
                .stockNuevo(10)
                .fechaMovimiento(LocalDateTime.now())
                .build();
    }

    private JwtAuthenticationToken auth(String sub, List<String> roles, List<Long> tiendaIds) {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", sub);
        claims.put("roles", roles);
        claims.put("usuarioId", 10L);
        claims.put("tiendaIds", tiendaIds == null ? List.of() : tiendaIds);
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").claims(values -> values.putAll(claims)).build();
        return new JwtAuthenticationToken(jwt, roles.stream().map(SimpleGrantedAuthority::new).toList(), sub);
    }
}
