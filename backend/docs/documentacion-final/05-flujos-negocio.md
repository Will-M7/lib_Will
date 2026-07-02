# Flujos de negocio

## Flujo 1: venta fisica POS

1. El usuario inicia sesion y obtiene JWT.
2. El POS selecciona tienda y terminal.
3. Se registra `POST /api/ventas` con `canalVenta=FISICA`.
4. Venta valida tienda en `tienda-service`.
5. Venta valida cliente si se informa `clienteId`.
6. Venta valida producto en `catalogo-service`.
7. Venta consulta stock en `inventario-service`.
8. Venta llama a `POST /api/inventario/descontar`.
9. Se guarda la venta.
10. Estado final: `CONFIRMADA/PAGADO`.

## Flujo 2: venta online

1. Se crea venta con `canalVenta=ONLINE`.
2. Venta valida que la tienda pueda atender online.
3. Venta valida productos y stock.
4. Venta llama a `POST /api/inventario/reservar`.
5. No se descuenta stock definitivo todavia.
6. La venta queda `PENDIENTE_PAGO/PENDIENTE`.
7. `fechaExpiracionReserva` queda en `now + 1 hora`.

## Flujo 3: confirmar pago online

1. El cliente registra pago con `POST /api/pagos/ventas/{ventaId}`.
2. El cliente sube voucher con `POST /api/pagos/{pagoId}/comprobante`.
3. El pago queda `EN_REVISION`.
4. Admin, admin tienda o vendedor aprueba con `PATCH /api/pagos/{id}/aprobar`.
5. Venta confirma pago internamente y llama a `POST /api/inventario/confirmar-reserva` por cada linea.
6. Inventario reduce reservado y disponible.
7. Venta queda `CONFIRMADA/PAGADO` y se genera comprobante interno `BOLETA`.

## Flujo 4: expirar reserva online

1. Puede ejecutarse manualmente con `PATCH /api/ventas/{id}/expirar-reserva`.
2. Tambien puede ejecutarse en lote con `POST /api/ventas/expirar-reservas-vencidas`.
3. El scheduler corre cada 5 minutos.
4. Venta llama a `POST /api/inventario/liberar-reserva`.
5. Venta queda `EXPIRADA/EXPIRADO`.

## Flujo 5: anular venta confirmada

1. Se ejecuta `PATCH /api/ventas/{id}/anular`.
2. Si la venta esta `CONFIRMADA`, Venta llama a `POST /api/inventario/reponer`.
3. Inventario suma stock y registra movimiento `REPOSICION`.
4. Venta queda `ANULADA`.
5. El comprobante interno activo se anula si existe.
6. Si se llama dos veces, no repone doble.

## Flujo 6: idempotencia

La idempotencia evita duplicar efectos ante reintentos de red o doble clic.

- `venta-service` usa `operacionId` para devolver la venta existente si se repite la creacion.
- `inventario-service` usa `operacionId + lineaId + productoId + tiendaId + tipoMovimiento`.
- Dos lineas con el mismo producto son validas si tienen `lineaId` diferente.
- No se duplican descuentos, reservas, liberaciones ni reposiciones con la misma llave.

## Flujo 7: reportes administrativos

1. El usuario administrativo inicia sesion.
2. Consulta reportes por Gateway en `/api/reportes/**`.
3. Gateway bloquea `ROLE_CLIENTE`.
4. `venta-service` e `inventario-service` aplican alcance por `tiendaIds`.
5. Se audita la consulta importante con `REPORTE_CONSULTADO` en modo best-effort.
