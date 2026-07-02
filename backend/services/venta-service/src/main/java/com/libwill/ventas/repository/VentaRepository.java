package com.libwill.ventas.repository;

import com.libwill.ventas.entity.CanalVenta;
import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.EstadoVenta;
import com.libwill.ventas.entity.Venta;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    Optional<Venta> findByOperacionId(String operacionId);
    Optional<Venta> findByCodigoSeguimiento(String codigoSeguimiento);
    List<Venta> findByVendedorIdOrVendedorAsignadoId(Long vendedorId, Long vendedorAsignadoId);
    long countByEstado(EstadoVenta estado);

    List<Venta> findByTiendaIdIn(List<Long> tiendaIds);

    List<Venta> findByClienteId(Long clienteId);

    List<Venta> findByCanalVentaAndEstadoAndEstadoPagoAndFechaExpiracionReservaBefore(
            CanalVenta canalVenta,
            EstadoVenta estado,
            EstadoPago estadoPago,
            LocalDateTime fechaExpiracionReserva
    );

    @Query("""
            select v from Venta v
            where (:desde is null or v.fechaVenta >= :desde)
              and (:hasta is null or v.fechaVenta <= :hasta)
              and (:tiendaId is null or v.tiendaId = :tiendaId)
              and (:canalVenta is null or v.canalVenta = :canalVenta)
            """)
    List<Venta> buscarParaReporte(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("tiendaId") Long tiendaId,
            @Param("canalVenta") CanalVenta canalVenta
    );
}
