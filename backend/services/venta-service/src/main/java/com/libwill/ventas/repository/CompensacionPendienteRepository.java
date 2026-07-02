package com.libwill.ventas.repository;

import com.libwill.ventas.entity.CompensacionPendiente;
import com.libwill.ventas.entity.EstadoCompensacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompensacionPendienteRepository extends JpaRepository<CompensacionPendiente, Long> {
    List<CompensacionPendiente> findByEstado(EstadoCompensacion estado);
    long countByEstado(EstadoCompensacion estado);
    boolean existsByVentaIdAndEstado(Long ventaId, EstadoCompensacion estado);
    Optional<CompensacionPendiente> findByOperacionId(String operacionId);
}
