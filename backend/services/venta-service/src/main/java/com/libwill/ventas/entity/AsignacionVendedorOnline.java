package com.libwill.ventas.entity;
import jakarta.persistence.*; import java.time.LocalDateTime; import lombok.*;
@Entity @Table(name="asignacion_vendedores_online") @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AsignacionVendedorOnline { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(unique=true,nullable=false) private Long tiendaId; private Long ultimoVendedorId; @Version private Long version; private LocalDateTime updatedAt; @PrePersist @PreUpdate void touch(){updatedAt=LocalDateTime.now();} }
