package com.libwill.delivery.repository;
import com.libwill.delivery.entity.*; import java.time.LocalDateTime; import java.util.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
public interface SolicitudDeliveryRepository extends JpaRepository<SolicitudDelivery,Long>{
 Optional<SolicitudDelivery> findFirstByVentaIdOrderByFechaCreacionDesc(Long ventaId); List<SolicitudDelivery> findByClienteIdOrderByFechaCreacionDesc(Long clienteId);
 boolean existsByVentaIdAndEstadoIn(Long ventaId,Collection<EstadoDelivery> estados); boolean existsByRepartidorIdAndEstadoIn(Long repartidorId,Collection<EstadoDelivery> estados);
 List<SolicitudDelivery> findByEstadoAndFechaExpiracionLessThanEqual(EstadoDelivery estado,LocalDateTime limite); List<SolicitudDelivery> findByEstadoAndFechaExpiracionAfterOrderByFechaCreacionAsc(EstadoDelivery estado,LocalDateTime now);
 List<SolicitudDelivery> findByRepartidorIdOrderByFechaCreacionDesc(Long repartidorId); Optional<SolicitudDelivery> findFirstByRepartidorIdAndEstadoInOrderByFechaAsignacionDesc(Long repartidorId,Collection<EstadoDelivery> estados);
 Optional<SolicitudDelivery> findFirstByVentaIdAndEstadoOrderByFechaCreacionDesc(Long ventaId,EstadoDelivery estado); Optional<SolicitudDelivery> findFirstByVentaIdAndEstadoInOrderByFechaCreacionDesc(Long ventaId,Collection<EstadoDelivery> estados);
 @Modifying(clearAutomatically=true,flushAutomatically=true) @Query("update SolicitudDelivery d set d.estado=com.libwill.delivery.entity.EstadoDelivery.ASIGNADO,d.repartidorId=:repartidorId,d.fechaAsignacion=:fecha,d.version=d.version+1 where d.id=:id and d.estado=com.libwill.delivery.entity.EstadoDelivery.BUSCANDO_REPARTIDOR and d.fechaExpiracion>:fecha") int aceptarSiDisponible(@Param("id")Long id,@Param("repartidorId")Long repartidorId,@Param("fecha")LocalDateTime fecha);
}
