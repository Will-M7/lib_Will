package com.libwill.ventas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "comprobantes_venta", indexes = {
        @Index(name = "idx_comprobantes_venta_venta_id", columnList = "venta_id"),
        @Index(name = "idx_comprobantes_venta_cliente_id", columnList = "cliente_id"),
        @Index(name = "idx_comprobantes_venta_tienda_id", columnList = "tienda_id"),
        @Index(name = "idx_comprobantes_venta_tipo", columnList = "tipo_comprobante"),
        @Index(name = "idx_comprobantes_venta_estado", columnList = "estado_comprobante"),
        @Index(name = "idx_comprobantes_venta_fecha", columnList = "fecha_emision")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_comprobantes_serie_numero", columnNames = {"serie", "numero"}),
        @UniqueConstraint(name = "uk_comprobantes_venta_activa", columnNames = {"venta_id", "activo"})
})
public class ComprobanteVenta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "venta_id", nullable = false)
    private Long ventaId;
    @Column(name = "cliente_id")
    private Long clienteId;
    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;
    @Column(name = "terminal_id")
    private Long terminalId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_comprobante", nullable = false, length = 20)
    private TipoComprobante tipoComprobante;
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_comprobante", nullable = false, length = 20)
    private EstadoComprobante estadoComprobante;

    @Column(nullable = false, length = 10)
    private String serie;
    @Column(nullable = false, length = 12)
    private String numero;
    @Column(nullable = false)
    private Long correlativo;
    @Column(nullable = false, length = 3)
    private String moneda;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal igv;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;
    @Column(name = "fecha_anulacion")
    private LocalDateTime fechaAnulacion;
    @Column(name = "motivo_anulacion", length = 300)
    private String motivoAnulacion;

    @Column(name = "cliente_tipo_documento", length = 30)
    private String clienteTipoDocumento;
    @Column(name = "cliente_numero_documento", length = 20)
    private String clienteNumeroDocumento;
    @Column(name = "cliente_nombre", length = 200)
    private String clienteNombre;
    @Column(name = "cliente_direccion", length = 300)
    private String clienteDireccion;

    @Column(name = "ruc_empresa", nullable = false, length = 11)
    private String rucEmpresa;
    @Column(name = "razon_social_empresa", nullable = false, length = 200)
    private String razonSocialEmpresa;
    @Column(name = "direccion_empresa", nullable = false, length = 300)
    private String direccionEmpresa;
    @Column(name = "hash_interno", nullable = false, length = 64)
    private String hashInterno;
    @Column(name = "operacion_id", nullable = false, length = 100)
    private String operacionId;
    @Column(nullable = false)
    private Boolean activo;

    @Builder.Default
    @OneToMany(mappedBy = "comprobante", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComprobanteVentaDetalle> detalles = new ArrayList<>();

    public void agregarDetalle(ComprobanteVentaDetalle detalle) {
        detalles.add(detalle);
        detalle.setComprobante(this);
    }
}
