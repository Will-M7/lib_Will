package com.libwill.auditoria.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "eventos_auditoria")
public class EventoAuditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDateTime fechaHora;
    @Column(nullable = false, length = 80)
    private String servicioOrigen;
    @Column(nullable = false, length = 100)
    private String accion;
    @Column(nullable = false, length = 100)
    private String entidad;
    @Column(length = 120)
    private String entidadId;
    private Long usuarioId;
    @Column(length = 120)
    private String username;
    @Column(length = 500)
    private String roles;
    private Long tiendaId;
    private Long terminalId;
    private Long clienteId;
    @Column(length = 80)
    private String operacionId;
    @Column(length = 40)
    private String canal;
    @Column(length = 80)
    private String ip;
    @Column(length = 120)
    private String estadoAnterior;
    @Column(length = 120)
    private String estadoNuevo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResultadoAuditoria resultado;
    @Column(length = 4000)
    private String detalleJson;
    @Column(length = 500)
    private String errorMensaje;
}
