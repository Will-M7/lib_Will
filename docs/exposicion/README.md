# Guia De Exposicion

## Definicion

LibWill es una plataforma para libreria/papeleria multitienda. Permite vender en tienda fisica y online, controlar inventario por tienda, gestionar pagos DEV, comprobantes, delivery, auditoria y observabilidad.

## Microservicios

- Config Server: centraliza configuracion.
- Eureka: registra y descubre servicios.
- Gateway: entrada unica del sistema.
- Auth: usuarios, roles, clientes y JWT.
- Catalogo: productos y categorias.
- Tienda: tiendas, terminales y zonas.
- Inventario: stock, reservas y movimientos.
- Venta: ventas, pagos, comprobantes y reportes.
- Auditoria: eventos del sistema.
- Delivery: repartidores y seguimiento.

## Ejemplo Venta Online

1. Cliente agrega productos.
2. Venta valida tienda, producto y stock.
3. Inventario reserva stock.
4. Cliente registra pago y voucher.
5. Admin aprueba pago.
6. Inventario confirma reserva.
7. Venta queda confirmada y genera comprobante.
8. Delivery puede gestionar entrega.

## Conceptos Clave

- Gateway: puerta de entrada que decide a que servicio va cada request.
- Eureka: directorio donde los servicios se encuentran por nombre.
- HTTPS: capa segura para cifrar trafico HTTP en produccion.
- Observabilidad: metricas y logs para saber si el sistema esta sano.

## Mejoras Futuras

- Pasarela de pagos real.
- Integracion SUNAT.
- HTTPS productivo.
- Secret manager.
- CI/CD.
- Despliegue cloud.
