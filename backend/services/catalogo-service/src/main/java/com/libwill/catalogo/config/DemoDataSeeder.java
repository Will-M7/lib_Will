package com.libwill.catalogo.config;

import com.libwill.catalogo.entity.Categoria;
import com.libwill.catalogo.entity.Producto;
import com.libwill.catalogo.entity.TipoProducto;
import com.libwill.catalogo.repository.CategoriaRepository;
import com.libwill.catalogo.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@Profile("dev")
@RequiredArgsConstructor
public class DemoDataSeeder {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final JdbcTemplate jdbc;

    @Bean
    CommandLineRunner catalogoDemoSeed() {
        return args -> {
            Categoria libros = categoria(1L, "Libros", "Productos editoriales y lectura");
            Categoria papeleria = categoria(2L, "Papeleria", "Utiles escolares, oficina y papeleria");

            producto(101L, "LIB-DEMO-001", "7751000000010", "Clean Code Demo", libros.getId(),
                    TipoProducto.LIBRO, true, true, "Robert C. Martin", "Prentice Hall", "9780132350884",
                    "Producto editorial demo para ventas online");
            producto(102L, "PAP-DEMO-001", "7751000000027", "Cuaderno A4 Demo", papeleria.getId(),
                    TipoProducto.PAPELERIA, true, true, null, null, null,
                    "Cuaderno demo visible en web");
            producto(103L, "FIS-DEMO-001", "7751000000034", "Resaltador POS Demo", papeleria.getId(),
                    TipoProducto.OFICINA, false, true, null, null, null,
                    "Producto demo solo para venta fisica");
            producto(104L, "INA-DEMO-001", "7751000000041", "Producto Inactivo Demo", papeleria.getId(),
                    TipoProducto.GENERAL, false, false, null, null, null,
                    "Producto demo inactivo para pruebas negativas");
        };
    }

    private Categoria categoria(Long id, String nombre, String descripcion) {
        return categorias.findById(id).map(categoria -> {
            if (!Objects.equals(nombre, categoria.getNombre())
                    || !Objects.equals(descripcion, categoria.getDescripcion())
                    || !Boolean.TRUE.equals(categoria.getActivo())) {
                categoria.setNombre(nombre);
                categoria.setDescripcion(descripcion);
                categoria.setActivo(true);
                return categorias.save(categoria);
            }
            return categoria;
        }).orElseGet(() -> {
            jdbc.update("""
                    INSERT INTO categorias (id, nombre, descripcion, activo)
                    VALUES (?, ?, ?, ?)
                    """, id, nombre, descripcion, true);
            return categorias.findById(id).orElseThrow();
        });
    }

    private void producto(Long id, String sku, String codigoBarras, String nombre, Long categoriaId,
                          TipoProducto tipoProducto, boolean visibleWeb, boolean activo,
                          String autor, String editorial, String isbn, String descripcion) {
        Optional<Producto> productoPorSku = productos.findBySku(sku);
        Optional<Producto> productoPorId = productos.findById(id);

        if (productoPorSku.isPresent() && !id.equals(productoPorSku.get().getId())) {
            Producto colision = productoPorSku.get();
            String origen = esProductoDemo(colision) ? "otro producto demo" : "un producto no demo";
            throw new IllegalStateException("No se puede normalizar el producto demo " + id
                    + ": el SKU esperado " + sku + " ya pertenece a " + origen
                    + " con ID " + colision.getId());
        }

        if (productoPorId.isPresent()) {
            normalizarProducto(productoPorId.get(), sku, codigoBarras, nombre, categoriaId,
                    tipoProducto, visibleWeb, activo, autor, editorial, isbn, descripcion);
            return;
        }

        jdbc.update("""
                INSERT INTO productos (
                    id, nombre, descripcion, sku, codigo_barras, presentacion, categoria_id,
                    precio_minorista, precio_mayorista, precio_costo, precio_sin_igv,
                    precio_mayorista_sin_igv, unidad_medida_sunat, tipo_afectacion_igv,
                    tipo_producto, autor, editorial, isbn, visible_web, activo, created_by, updated_by
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                id, nombre, descripcion, sku, codigoBarras, "Unidad", categoriaId,
                new BigDecimal("25.00"), new BigDecimal("22.00"), new BigDecimal("15.00"),
                new BigDecimal("21.19"), new BigDecimal("18.64"), "NIU", "10",
                tipoProducto.name(), autor, editorial, isbn, visibleWeb, activo, "demo-seed", "demo-seed");
    }

    private void normalizarProducto(Producto producto, String sku, String codigoBarras, String nombre,
                                    Long categoriaId, TipoProducto tipoProducto, boolean visibleWeb,
                                    boolean activo, String autor, String editorial, String isbn,
                                    String descripcion) {
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setSku(sku);
        producto.setCodigoBarras(codigoBarras);
        producto.setPresentacion("Unidad");
        producto.setCategoriaId(categoriaId);
        producto.setPrecioMinorista(new BigDecimal("25.00"));
        producto.setPrecioMayorista(new BigDecimal("22.00"));
        producto.setPrecioCosto(new BigDecimal("15.00"));
        producto.setPrecioSinIgv(new BigDecimal("21.19"));
        producto.setPrecioMayoristaSinIgv(new BigDecimal("18.64"));
        producto.setUnidadMedidaSunat("NIU");
        producto.setTipoAfectacionIgv("10");
        producto.setTipoProducto(tipoProducto);
        producto.setAutor(autor);
        producto.setEditorial(editorial);
        producto.setIsbn(isbn);
        producto.setVisibleWeb(visibleWeb);
        producto.setActivo(activo);
        producto.setUpdatedBy("demo-seed");
        productos.save(producto);
    }

    private boolean esProductoDemo(Producto producto) {
        return (producto.getId() >= 101L && producto.getId() <= 104L)
                || "demo-seed".equals(producto.getCreatedBy());
    }
}
