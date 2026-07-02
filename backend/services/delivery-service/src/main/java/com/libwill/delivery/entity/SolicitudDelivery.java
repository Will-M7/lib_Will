package com.libwill.delivery.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime; import lombok.*;
@Entity @Table(name="solicitudes_delivery") @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SolicitudDelivery {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long ventaId; @Column(nullable=false) private Long tiendaId; @Column(nullable=false) private Long clienteId;
 @Column(nullable=false,unique=true,length=36) private String codigoSeguimiento;
 @Column(nullable=false,length=180) private String nombreReceptor; @Column(nullable=false,length=30) private String telefonoReceptor;
 @Column(nullable=false,length=400) private String direccionEntrega; @Column(length=400) private String referenciaEntrega;
 @Column(nullable=false,precision=10,scale=7) private BigDecimal latitudEntrega; @Column(nullable=false,precision=10,scale=7) private BigDecimal longitudEntrega;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal distanciaKm; @Column(nullable=false,precision=10,scale=2) private BigDecimal precioSugerido; @Column(nullable=false,precision=10,scale=2) private BigDecimal montoOfrecido;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=40) private EstadoDelivery estado; @Column(length=300) private String motivoCancelacion;
 private Long repartidorId; @Column(nullable=false) private LocalDateTime fechaCreacion; private LocalDateTime fechaActivacionBusqueda; private LocalDateTime fechaExpiracion; private LocalDateTime fechaAsignacion; private LocalDateTime fechaEntrega;
 @Column(nullable=false) private LocalDateTime fechaActualizacion; @Version @Column(nullable=false) private Long version;
 @PrePersist void crear(){var now=LocalDateTime.now();if(fechaCreacion==null)fechaCreacion=now;fechaActualizacion=now;if(version==null)version=0L;} @PreUpdate void actualizar(){fechaActualizacion=LocalDateTime.now();}
}
