package com.libwill.ventas.repository;

import com.libwill.ventas.entity.SerieComprobante;
import com.libwill.ventas.entity.TipoComprobante;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface SerieComprobanteRepository extends JpaRepository<SerieComprobante, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SerieComprobante> findByTipoComprobanteAndSerie(TipoComprobante tipoComprobante, String serie);
}
