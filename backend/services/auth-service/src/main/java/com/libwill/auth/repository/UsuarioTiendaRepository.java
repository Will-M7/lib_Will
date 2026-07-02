package com.libwill.auth.repository;

import com.libwill.auth.entity.UsuarioTienda;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioTiendaRepository extends JpaRepository<UsuarioTienda, Long> {

    List<UsuarioTienda> findByUsuarioIdAndActivoTrueOrderByTiendaIdAsc(Long usuarioId);

    Optional<UsuarioTienda> findByUsuarioIdAndTiendaId(Long usuarioId, Long tiendaId);
}
