package com.libwill.auth.repository;

import com.libwill.auth.entity.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
  Optional<Usuario> findByUsername(String username);
  boolean existsByUsername(String username);
  boolean existsByEmail(String email);
  @Query("select distinct u from Usuario u join u.roles r where r.nombre = 'ROLE_VENDEDOR' and u.enabled = true and u.id in (select ut.usuarioId from UsuarioTienda ut where ut.tiendaId = :tiendaId and ut.activo = true) order by u.id")
  List<Usuario> findVendedoresActivosByTienda(@Param("tiendaId") Long tiendaId);
}
