package com.libwill.inventario.repository;

import com.libwill.inventario.entity.MovimientoInventario;
import com.libwill.inventario.entity.TipoMovimiento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    List<MovimientoInventario> findByProductoIdOrderByFechaMovimientoDesc(Long productoId);

    List<MovimientoInventario> findByProductoIdAndTiendaIdOrderByFechaMovimientoDesc(Long productoId, Long tiendaId);

    Optional<MovimientoInventario> findByOperacionIdAndLineaIdAndProductoIdAndTiendaIdAndTipoMovimiento(
            String operacionId,
            String lineaId,
            Long productoId,
            Long tiendaId,
            TipoMovimiento tipoMovimiento
    );

    @Query("""
            select m from MovimientoInventario m
            where (:tiendaId is null or m.tiendaId = :tiendaId)
              and (:productoId is null or m.productoId = :productoId)
              and (:desde is null or m.fechaMovimiento >= :desde)
              and (:hasta is null or m.fechaMovimiento <= :hasta)
            """)
    List<MovimientoInventario> buscarParaReporte(
            @Param("tiendaId") Long tiendaId,
            @Param("productoId") Long productoId,
            @Param("desde") java.time.LocalDateTime desde,
            @Param("hasta") java.time.LocalDateTime hasta
    );
}
