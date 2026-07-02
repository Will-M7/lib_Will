package com.libwill.ventas.repository;
import com.libwill.ventas.entity.AsignacionVendedorOnline; import jakarta.persistence.LockModeType; import java.util.Optional; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
public interface AsignacionVendedorOnlineRepository extends JpaRepository<AsignacionVendedorOnline,Long>{ @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from AsignacionVendedorOnline a where a.tiendaId=:tiendaId") Optional<AsignacionVendedorOnline> findByTiendaIdForUpdate(@Param("tiendaId") Long tiendaId); }
