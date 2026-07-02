package com.libwill.catalogo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.catalogo.client.AuditoriaClient;
import com.libwill.catalogo.dto.AuditoriaEventoRequest;
import com.libwill.catalogo.dto.ProductoRequest;
import com.libwill.catalogo.entity.Categoria;
import com.libwill.catalogo.entity.Producto;
import com.libwill.catalogo.entity.TipoProducto;
import com.libwill.catalogo.exception.BusinessException;
import com.libwill.catalogo.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock ProductoRepository productoRepository;
    @Mock CategoriaService categoriaService;
    @Mock AuditoriaClientService auditoriaClientService;
    @Mock AuditoriaClient auditoriaClient;

    private ProductoService productoService;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        productoService = new ProductoService(productoRepository, categoriaService, auditoriaClientService);
        categoria = Categoria.builder().id(1L).nombre("General").activo(true).build();
    }

    @Test
    void creaProductoGeneral() {
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);
        when(productoRepository.findBySku("CUAD-001")).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> {
            Producto producto = invocation.getArgument(0);
            producto.setId(10L);
            return producto;
        });

        var response = productoService.crear(request(TipoProducto.GENERAL, null, null, null, true));

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.nombre()).isEqualTo("Cuaderno A4");
        assertThat(response.sku()).isEqualTo("CUAD-001");
        assertThat(response.precioMinorista()).isEqualByComparingTo("12.50");
        verify(auditoriaClientService).registrar(any(AuditoriaEventoRequest.class));
    }

    @Test
    void listaProductos() {
        when(productoRepository.findAll()).thenReturn(List.of(producto(true)));
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);

        assertThat(productoService.listar()).extracting("sku").containsExactly("CUAD-001");
    }

    @Test
    void buscaProductoPorId() {
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto(true)));
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);

        assertThat(productoService.obtenerPorId(10L).nombre()).isEqualTo("Cuaderno A4");
    }

    @Test
    void buscaProductoPorSkuNormalizado() {
        when(productoRepository.findBySku("CUAD-001")).thenReturn(Optional.of(producto(true)));
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);

        assertThat(productoService.obtenerPorSku(" cuad-001 ").id()).isEqualTo(10L);
    }

    @Test
    void rechazaSkuDuplicado() {
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);
        when(productoRepository.findBySku("CUAD-001")).thenReturn(Optional.of(producto(true)));

        assertThatThrownBy(() -> productoService.crear(
                request(TipoProducto.GENERAL, null, null, null, true)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("SKU");
    }

    @Test
    void desactivaProductoYLoOcultaDeWeb() {
        Producto producto = producto(true);
        when(productoRepository.findById(10L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(producto)).thenReturn(producto);
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);

        var response = productoService.desactivar(10L);

        assertThat(response.activo()).isFalse();
        assertThat(response.visibleWeb()).isFalse();
        verify(productoRepository).save(producto);
        verify(auditoriaClientService).registrar(any(AuditoriaEventoRequest.class));
    }

    @Test
    void auditoriaFallidaNoRompeCreacionProducto() {
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);
        when(productoRepository.findBySku("CUAD-001")).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> {
            Producto producto = invocation.getArgument(0);
            producto.setId(10L);
            return producto;
        });
        ProductoService serviceConAuditoriaReal = new ProductoService(
                productoRepository,
                categoriaService,
                new AuditoriaClientService(auditoriaClient)
        );
        doThrow(new RuntimeException("auditoria no disponible"))
                .when(auditoriaClient).registrar(any(AuditoriaEventoRequest.class));

        var response = serviceConAuditoriaReal.crear(request(TipoProducto.GENERAL, null, null, null, true));

        assertThat(response.id()).isEqualTo(10L);
    }

    @Test
    void permiteLibroSinDatosBibliograficos() {
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);
        when(productoRepository.findBySku("CUAD-001")).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = productoService.crear(request(TipoProducto.LIBRO, null, null, null, true));

        assertThat(response.tipoProducto()).isEqualTo(TipoProducto.LIBRO);
        assertThat(response.autor()).isNull();
    }

    @Test
    void rechazaDatosBibliograficosEnProductoNoLibro() {
        when(categoriaService.buscarEntidad(1L)).thenReturn(categoria);
        when(productoRepository.findBySku("CUAD-001")).thenReturn(Optional.empty());
        when(productoRepository.findByIsbn("978-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.crear(
                request(TipoProducto.PAPELERIA, "Autor", "Editorial", "978-1", true)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("solo aplican");
    }

    private ProductoRequest request(
            TipoProducto tipo,
            String autor,
            String editorial,
            String isbn,
            Boolean activo
    ) {
        return new ProductoRequest(
                "Cuaderno A4", "Rayado", "cuad-001", null, "Unidad", 1L,
                new BigDecimal("12.50"), new BigDecimal("11.00"),
                new BigDecimal("8.00"), new BigDecimal("10.59"),
                new BigDecimal("9.32"), "NIU", "10", null, tipo,
                autor, editorial, isbn, true, activo
        );
    }

    private Producto producto(Boolean activo) {
        return Producto.builder()
                .id(10L)
                .nombre("Cuaderno A4")
                .sku("CUAD-001")
                .categoriaId(1L)
                .precioMinorista(new BigDecimal("12.50"))
                .precioCosto(new BigDecimal("8.00"))
                .unidadMedidaSunat("NIU")
                .tipoAfectacionIgv("10")
                .tipoProducto(TipoProducto.GENERAL)
                .visibleWeb(true)
                .activo(activo)
                .createdBy("test")
                .updatedBy("test")
                .build();
    }
}
