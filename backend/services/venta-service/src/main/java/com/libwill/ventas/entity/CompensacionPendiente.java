package com.libwill.ventas.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "compensaciones_pendientes")
public class CompensacionPendiente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long ventaId;
    @Column(nullable = false, length = 100, unique = true)
    private String operacionId;
    @Column(nullable = false, length = 100)
    private String operacionOrigenId;
    @Column(nullable = false, length = 50)
    private String lineaId;
    @Column(nullable = false)
    private Long productoId;
    @Column(nullable = false)
    private Long tiendaId;
    @Column(nullable = false)
    private Integer cantidad;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoCompensacion tipo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCompensacion estado;
    @Column(nullable = false)
    private Integer intentos;
    @Column(length = 500)
    private String errorMensaje;
    @Column(nullable = false)
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimoIntento;
    private LocalDateTime fechaResolucion;
}
