package com.libwill.ventas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pagos_venta", indexes = {
        @Index(name = "idx_pagos_venta_venta_id", columnList = "venta_id"),
        @Index(name = "idx_pagos_venta_cliente_id", columnList = "cliente_id"),
        @Index(name = "idx_pagos_venta_tienda_id", columnList = "tienda_id"),
        @Index(name = "idx_pagos_venta_estado", columnList = "estado_pago"),
        @Index(name = "idx_pagos_venta_metodo", columnList = "metodo_pago"),
        @Index(name = "idx_pagos_venta_operacion", columnList = "operacion_id"),
        @Index(name = "idx_pagos_venta_fecha", columnList = "fecha_registro")
})
public class PagoVenta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "venta_id", nullable = false)
    private Long ventaId;

    @Column(name = "cliente_id")
    private Long clienteId;

    @Column(name = "tienda_id", nullable = false)
    private Long tiendaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false, length = 30)
    private MetodoPago metodoPago;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_pago", nullable = false, length = 30)
    private EstadoPago estadoPago;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false, length = 3)
    private String moneda;

    @Column(name = "referencia_operacion", length = 120)
    private String referenciaOperacion;

    @Column(name = "observacion_cliente", length = 500)
    private String observacionCliente;

    @Column(name = "observacion_revision", length = 500)
    private String observacionRevision;

    @Column(name = "comprobante_archivo_nombre", length = 255)
    private String comprobanteArchivoNombre;

    @Column(name = "comprobante_archivo_path", length = 500)
    private String comprobanteArchivoPath;

    @Column(name = "comprobante_content_type", length = 100)
    private String comprobanteContentType;

    @Column(name = "comprobante_tamano_bytes")
    private Long comprobanteTamanoBytes;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_subida_comprobante")
    private LocalDateTime fechaSubidaComprobante;

    @Column(name = "fecha_revision")
    private LocalDateTime fechaRevision;

    @Column(name = "revisado_por_usuario_id")
    private Long revisadoPorUsuarioId;

    @Column(name = "revisado_por_username", length = 120)
    private String revisadoPorUsername;

    @Column(name = "operacion_id", nullable = false, length = 36)
    private String operacionId;

    @Column(nullable = false)
    private Boolean activo;
}
