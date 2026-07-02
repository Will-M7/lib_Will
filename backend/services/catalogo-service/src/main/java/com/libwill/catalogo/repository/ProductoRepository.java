package com.libwill.catalogo.repository;

import com.libwill.catalogo.entity.Producto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    java.util.List<Producto> findByActivoTrueAndVisibleWebTrueOrderByNombreAsc();
    Optional<Producto> findBySku(String sku);
    Optional<Producto> findByCodigoBarras(String codigoBarras);
    Optional<Producto> findByIsbn(String isbn);
}
