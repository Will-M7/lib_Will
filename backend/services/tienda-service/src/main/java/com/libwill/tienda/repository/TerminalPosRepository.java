package com.libwill.tienda.repository;

import com.libwill.tienda.entity.TerminalPos;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TerminalPosRepository extends JpaRepository<TerminalPos, Long> {

    List<TerminalPos> findByTiendaIdOrderByIdAsc(Long tiendaId);

    Optional<TerminalPos> findByIdAndTiendaId(Long id, Long tiendaId);

    boolean existsByTiendaIdAndCodigo(Long tiendaId, String codigo);
}
