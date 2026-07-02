package com.libwill.delivery.repository;
import com.libwill.delivery.entity.Repartidor; import jakarta.persistence.LockModeType; import java.util.Optional; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
public interface RepartidorRepository extends JpaRepository<Repartidor,Long>{Optional<Repartidor> findByUsuarioId(Long usuarioId);@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from Repartidor r where r.usuarioId=:usuarioId") Optional<Repartidor> findByUsuarioIdForUpdate(@Param("usuarioId")Long usuarioId);}
