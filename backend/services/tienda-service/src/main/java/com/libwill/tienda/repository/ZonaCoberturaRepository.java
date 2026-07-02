package com.libwill.tienda.repository;

import com.libwill.tienda.entity.ZonaCobertura;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZonaCoberturaRepository extends JpaRepository<ZonaCobertura, Long> {

    List<ZonaCobertura> findByTiendaIdOrderByIdAsc(Long tiendaId);

    Optional<ZonaCobertura> findByIdAndTiendaId(Long id, Long tiendaId);
}
