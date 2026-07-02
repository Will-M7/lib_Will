package com.libwill.inventario.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.inventario.dto.DescuentoStockRequest;
import com.libwill.inventario.dto.ConfirmarReservaStockRequest;
import com.libwill.inventario.dto.ProductoResumenResponse;
import com.libwill.inventario.dto.ReposicionStockRequest;
import com.libwill.inventario.entity.MovimientoInventario;
import com.libwill.inventario.entity.StockProducto;
import com.libwill.inventario.entity.TipoMovimiento;
import com.libwill.inventario.repository.MovimientoInventarioRepository;
import com.libwill.inventario.repository.StockProductoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock StockProductoRepository stockProductoRepository;
    @Mock MovimientoInventarioRepository movimientoRepository;
    @Mock CatalogoProductoValidator catalogoProductoValidator;
    @Mock TiendaValidator tiendaValidator;
    @Mock TransactionTemplate transactionTemplate;
    @Mock AuditoriaClientService auditoriaClientService;

    private InventarioService inventarioService;

    @BeforeEach
    void setUp() {
        inventarioService = new InventarioService(
                stockProductoRepository,
                movimientoRepository,
                catalogoProductoValidator,
                tiendaValidator,
                transactionTemplate,
                auditoriaClientService
        );
        lenient().when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(null);
        });
    }

    @Test
    void consultaStockPorProductoYTienda() {
        var producto = new ProductoResumenResponse(
                2L, "Cuaderno", "CUAD-002", BigDecimal.TEN, true, 1L);
        var stock = StockProducto.builder()
                .id(3L)
                .productoId(2L)
                .tiendaId(1L)
                .cantidadDisponible(20)
                .cantidadReservada(3)
                .stockMinimo(5)
                .activo(true)
                .build();
        when(catalogoProductoValidator.validarProducto(2L)).thenReturn(producto);
        when(stockProductoRepository.findByProductoIdAndTiendaId(2L, 1L)).thenReturn(Optional.of(stock));

        var response = inventarioService.obtenerStock(1L, 2L);

        assertThat(response.productoId()).isEqualTo(2L);
        assertThat(response.tiendaId()).isEqualTo(1L);
        assertThat(response.disponibilidadEfectiva()).isEqualTo(17);
        assertThat(response.producto().nombre()).isEqualTo("Cuaderno");
    }

    @Test
    void noDescuentaDosVecesConMismoOperacionId() {
        var producto = new ProductoResumenResponse(
                2L, "Cuaderno", "CUAD-002", BigDecimal.TEN, true, 1L);
        var stock = StockProducto.builder()
                .id(3L)
                .productoId(2L)
                .tiendaId(1L)
                .cantidadDisponible(20)
                .cantidadReservada(0)
                .stockMinimo(5)
                .activo(true)
                .build();
        String operacionId = "11111111-1111-1111-1111-111111111111";
        when(catalogoProductoValidator.validarProducto(2L)).thenReturn(producto);
        when(stockProductoRepository.findByProductoIdAndTiendaId(2L, 1L)).thenReturn(Optional.of(stock));
        when(movimientoRepository.findByOperacionIdAndLineaIdAndProductoIdAndTiendaIdAndTipoMovimiento(
                operacionId,
                "L1",
                2L,
                1L,
                TipoMovimiento.SALIDA
        )).thenReturn(Optional.of(MovimientoInventario.builder().id(10L).build()));

        var response = inventarioService.descontar(new DescuentoStockRequest(
                operacionId,
                "L1",
                2L,
                1L,
                3,
                "Venta",
                "VENTA-" + operacionId
        ));

        assertThat(response.cantidadDisponible()).isEqualTo(20);
        verify(stockProductoRepository, never()).save(any());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void reponerStockEsIdempotenteConMismoOperacionId() {
        var producto = new ProductoResumenResponse(
                2L, "Cuaderno", "CUAD-002", BigDecimal.TEN, true, 1L);
        var stock = StockProducto.builder()
                .id(3L)
                .productoId(2L)
                .tiendaId(1L)
                .cantidadDisponible(20)
                .cantidadReservada(0)
                .stockMinimo(5)
                .activo(true)
                .build();
        String operacionId = "22222222-2222-2222-2222-222222222222";
        when(catalogoProductoValidator.validarProducto(2L)).thenReturn(producto);
        when(stockProductoRepository.findByProductoIdAndTiendaId(2L, 1L)).thenReturn(Optional.of(stock));
        when(movimientoRepository.findByOperacionIdAndLineaIdAndProductoIdAndTiendaIdAndTipoMovimiento(
                operacionId,
                "L1",
                2L,
                1L,
                TipoMovimiento.REPOSICION
        )).thenReturn(Optional.of(MovimientoInventario.builder().id(20L).build()));

        var response = inventarioService.reponer(new ReposicionStockRequest(
                operacionId,
                "11111111-1111-1111-1111-111111111111",
                "L1",
                2L,
                1L,
                5,
                "Anulacion de venta",
                "VENTA-100"
        ));

        assertThat(response.cantidadDisponible()).isEqualTo(20);
        verify(stockProductoRepository, never()).save(any());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void confirmarReservaReduceDisponibleYReservado() {
        var producto = new ProductoResumenResponse(
                2L, "Cuaderno", "CUAD-002", BigDecimal.TEN, true, 1L);
        var stock = StockProducto.builder()
                .id(3L)
                .productoId(2L)
                .tiendaId(1L)
                .cantidadDisponible(20)
                .cantidadReservada(5)
                .stockMinimo(5)
                .activo(true)
                .build();
        String operacionId = "33333333-3333-3333-3333-333333333333";
        when(catalogoProductoValidator.validarProducto(2L)).thenReturn(producto);
        when(stockProductoRepository.findByProductoIdAndTiendaId(2L, 1L)).thenReturn(Optional.of(stock));
        when(stockProductoRepository.save(any(StockProducto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = inventarioService.confirmarReserva(new ConfirmarReservaStockRequest(
                operacionId,
                "11111111-1111-1111-1111-111111111111",
                "L1",
                2L,
                1L,
                3,
                "Pago confirmado",
                "VENTA-100"
        ));

        assertThat(response.cantidadDisponible()).isEqualTo(17);
        assertThat(response.cantidadReservada()).isEqualTo(2);
        verify(movimientoRepository).save(any(MovimientoInventario.class));
    }
}
