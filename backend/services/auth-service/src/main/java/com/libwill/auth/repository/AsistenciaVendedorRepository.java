package com.libwill.auth.repository;
import com.libwill.auth.entity.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AsistenciaVendedorRepository extends JpaRepository<AsistenciaVendedor,Long>{
 Optional<AsistenciaVendedor> findFirstByUsuarioIdAndEstadoOrderByHoraEntradaDesc(Long usuarioId, EstadoAsistencia estado);
 List<AsistenciaVendedor> findByUsuarioIdOrderByHoraEntradaDesc(Long usuarioId);
 List<AsistenciaVendedor> findByTiendaIdAndFechaBetweenOrderByHoraEntradaDesc(Long tiendaId, LocalDate desde, LocalDate hasta);
 List<AsistenciaVendedor> findByTiendaIdAndUsuarioIdAndFechaBetweenOrderByHoraEntradaDesc(Long tiendaId, Long usuarioId, LocalDate desde, LocalDate hasta);
}
