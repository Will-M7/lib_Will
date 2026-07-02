package com.libwill.ventas.repository;

import com.libwill.ventas.entity.ComprobanteVenta;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ComprobanteVentaRepository extends JpaRepository<ComprobanteVenta, Long>, JpaSpecificationExecutor<ComprobanteVenta> {
    Optional<ComprobanteVenta> findByVentaIdAndActivoTrue(Long ventaId);
    Optional<ComprobanteVenta> findByOperacionId(String operacionId);
    boolean existsByVentaIdAndActivoTrue(Long ventaId);
}
