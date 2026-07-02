package com.libwill.ventas.repository;

import com.libwill.ventas.entity.EstadoPago;
import com.libwill.ventas.entity.PagoVenta;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PagoVentaRepository extends JpaRepository<PagoVenta, Long>, JpaSpecificationExecutor<PagoVenta> {
    Optional<PagoVenta> findByOperacionId(String operacionId);
    List<PagoVenta> findByVentaIdOrderByFechaRegistroDesc(Long ventaId);
    boolean existsByVentaIdAndActivoTrueAndEstadoPagoIn(Long ventaId, Collection<EstadoPago> estados);
}
