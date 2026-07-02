package com.libwill.inventario.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.libwill.inventario.dto.DescuentoStockRequest;
import com.libwill.inventario.dto.ProductoResumenResponse;
import com.libwill.inventario.dto.ReservaStockRequest;
import com.libwill.inventario.dto.StockResponse;
import com.libwill.inventario.entity.StockProducto;
import com.libwill.inventario.entity.TipoMovimiento;
import com.libwill.inventario.exception.BusinessException;
import com.libwill.inventario.repository.MovimientoInventarioRepository;
import com.libwill.inventario.repository.StockProductoRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class InventarioConcurrencyIntegrationTest {

    @Autowired InventarioService inventarioService;
    @Autowired StockProductoRepository stockRepository;
    @Autowired MovimientoInventarioRepository movimientoRepository;

    @MockBean CatalogoProductoValidator catalogoProductoValidator;
    @MockBean TiendaValidator tiendaValidator;

    @BeforeEach
    void setUp() {
        movimientoRepository.deleteAll();
        stockRepository.deleteAll();
        when(catalogoProductoValidator.validarProducto(2L)).thenReturn(new ProductoResumenResponse(
                2L, "Cuaderno", "CUAD-002", BigDecimal.TEN, true, 1L
        ));
    }

    @AfterEach
    void tearDown() {
        movimientoRepository.deleteAll();
        stockRepository.deleteAll();
    }

    @Test
    void dosDescuentosConcurrentesSobreStockLimitadoNoDejanStockNegativo() throws Exception {
        guardarStock(5, 0);

        var resultados = ejecutarConcurrente(
                () -> inventarioService.descontar(descuento("D1-A", "L1", 4)),
                () -> inventarioService.descontar(descuento("D1-B", "L1", 4))
        );

        assertThat(resultados.exitos()).hasSize(1);
        assertThat(resultados.fallos()).hasSize(1);
        assertThat(resultados.fallos().get(0)).isInstanceOf(BusinessException.class);
        StockProducto stock = stockRepository.findByProductoIdAndTiendaId(2L, 1L).orElseThrow();
        assertThat(stock.getCantidadDisponible()).isEqualTo(1);
        assertThat(stock.getCantidadReservada()).isZero();
        assertThat(movimientoRepository.findAll()).hasSize(1);
    }

    @Test
    void dosReservasConcurrentesSobreStockLimitadoNoSobreReservan() throws Exception {
        guardarStock(5, 0);

        var resultados = ejecutarConcurrente(
                () -> inventarioService.reservar(reserva("R1-A", "L1", 4)),
                () -> inventarioService.reservar(reserva("R1-B", "L1", 4))
        );

        assertThat(resultados.exitos()).hasSize(1);
        assertThat(resultados.fallos()).hasSize(1);
        assertThat(resultados.fallos().get(0)).isInstanceOf(BusinessException.class);
        StockProducto stock = stockRepository.findByProductoIdAndTiendaId(2L, 1L).orElseThrow();
        assertThat(stock.getCantidadDisponible()).isEqualTo(5);
        assertThat(stock.getCantidadReservada()).isEqualTo(4);
        assertThat(stock.getCantidadDisponible() - stock.getCantidadReservada()).isEqualTo(1);
        assertThat(movimientoRepository.findAll()).hasSize(1);
    }

    @Test
    void dosOperacionesIdenticasConcurrentesNoDuplicanMovimientoNiDescuento() throws Exception {
        guardarStock(10, 0);

        var resultados = ejecutarConcurrente(
                () -> inventarioService.descontar(descuento("MISMA-OP", "L1", 3)),
                () -> inventarioService.descontar(descuento("MISMA-OP", "L1", 3))
        );

        assertThat(resultados.fallos()).isEmpty();
        assertThat(resultados.exitos()).hasSize(2);
        StockProducto stock = stockRepository.findByProductoIdAndTiendaId(2L, 1L).orElseThrow();
        assertThat(stock.getCantidadDisponible()).isEqualTo(7);
        assertThat(stock.getCantidadReservada()).isZero();
        assertThat(movimientoRepository.findByOperacionIdAndLineaIdAndProductoIdAndTiendaIdAndTipoMovimiento(
                "MISMA-OP",
                "L1",
                2L,
                1L,
                TipoMovimiento.SALIDA
        )).isPresent();
        assertThat(movimientoRepository.findAll()).hasSize(1);
    }

    private void guardarStock(int disponible, int reservado) {
        stockRepository.saveAndFlush(StockProducto.builder()
                .productoId(2L)
                .tiendaId(1L)
                .cantidadDisponible(disponible)
                .cantidadReservada(reservado)
                .stockMinimo(0)
                .activo(true)
                .version(0L)
                .build());
    }

    @SafeVarargs
    private Resultados ejecutarConcurrente(Callable<StockResponse>... operaciones) throws Exception {
        CountDownLatch inicio = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(operaciones.length);
        try {
            List<Future<StockResponse>> futures = new ArrayList<>();
            for (Callable<StockResponse> operacion : operaciones) {
                futures.add(executor.submit(() -> {
                    inicio.await();
                    return operacion.call();
                }));
            }
            inicio.countDown();
            List<StockResponse> exitos = new ArrayList<>();
            List<Throwable> fallos = new ArrayList<>();
            for (Future<StockResponse> future : futures) {
                try {
                    exitos.add(future.get());
                } catch (Exception ex) {
                    fallos.add(ex.getCause() == null ? ex : ex.getCause());
                }
            }
            return new Resultados(exitos, fallos);
        } finally {
            executor.shutdownNow();
        }
    }

    private DescuentoStockRequest descuento(String operacionId, String lineaId, int cantidad) {
        return new DescuentoStockRequest(operacionId, lineaId, 2L, 1L, cantidad, "Venta concurrente", "TEST");
    }

    private ReservaStockRequest reserva(String operacionId, String lineaId, int cantidad) {
        return new ReservaStockRequest(operacionId, lineaId, 2L, 1L, cantidad, "Reserva concurrente", "TEST");
    }

    private record Resultados(List<StockResponse> exitos, List<Throwable> fallos) {}
}
