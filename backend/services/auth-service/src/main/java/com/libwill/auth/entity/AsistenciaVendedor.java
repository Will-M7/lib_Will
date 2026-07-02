package com.libwill.auth.entity;
import jakarta.persistence.*;
import java.time.*;
import lombok.*;
@Entity @Table(name="asistencias_vendedores") @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AsistenciaVendedor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long usuarioId; private Long tiendaId; private LocalDate fecha; private LocalDateTime horaEntrada; private LocalDateTime horaSalida;
 @Enumerated(EnumType.STRING) private EstadoAsistencia estado; private Long duracionMinutos; private LocalDateTime creadoEn; private LocalDateTime actualizadoEn;
 @PrePersist void crear(){ creadoEn=actualizadoEn=LocalDateTime.now(); }
 @PreUpdate void actualizar(){ actualizadoEn=LocalDateTime.now(); }
}
