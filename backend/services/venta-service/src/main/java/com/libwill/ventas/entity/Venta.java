package com.libwill.ventas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "ventas")
public class Venta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 36)
    private String operacionId;
    @Column
    private Long clienteId;
    @Column(nullable = false)
    private Long tiendaId;
    @Column
    private Long terminalId;
    private Long vendedorId;
    private Long vendedorAsignadoId;
    private Long creadoPorUsuarioId;
    @Enumerated(EnumType.STRING) @Column(length = 20) private TipoCliente tipoCliente;
    @Column(length=180) private String clienteInvitadoNombre;
    @Column(length=30) private String clienteInvitadoDocumento;
    @Column(length=30) private String clienteInvitadoTelefono;
    @Column(length=180) private String clienteInvitadoEmail;
    @Column(unique=true,length=36) private String codigoSeguimiento;
    private LocalDateTime fechaAsignacionVendedor;
    @Column(nullable = false)
    private LocalDateTime fechaVenta;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private CanalVenta canalVenta;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private EstadoPago estadoPago;
    @Column
    private LocalDateTime fechaPago;
    @Column
    private LocalDateTime fechaExpiracionReserva;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal igv;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private MetodoPago metodoPago;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private EstadoVenta estado;
    @Column
    private LocalDateTime fechaAnulacion;
    @Column(length = 300)
    private String motivoAnulacion;
    @Column(length = 400)
    private String observacion;
    @Builder.Default
    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VentaItem> items = new ArrayList<>();

    public void agregarItem(VentaItem item) {
        items.add(item);
        item.setVenta(this);
    }
}
