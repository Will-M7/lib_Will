package com.libwill.inventario.repository;

import com.libwill.inventario.entity.StockProducto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StockProductoRepository extends JpaRepository<StockProducto, Long> {

    Optional<StockProducto> findByProductoId(Long productoId);

    Optional<StockProducto> findByProductoIdAndTiendaId(Long productoId, Long tiendaId);
    List<StockProducto> findByTiendaIdOrderByProductoIdAsc(Long tiendaId);

    @Query("""
            select s from StockProducto s
            where s.activo = true
              and (s.cantidadDisponible - s.cantidadReservada) <= s.stockMinimo
            """)
    List<StockProducto> buscarStockBajo();
}
