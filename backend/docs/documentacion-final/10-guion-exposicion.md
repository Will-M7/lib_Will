# Guion de exposicion

## 1. Presentacion del problema

LibWill es una libreria/papeleria que necesita vender en tienda fisica y online. El problema principal es coordinar catalogo, stock por tienda, clientes y ventas sin mezclar responsabilidades.

## 2. Arquitectura

La solucion usa microservicios por dominio. No se dividio por tablas, sino por capacidades de negocio:

- Auth y clientes.
- Catalogo de productos.
- Tiendas.
- Inventario.
- Ventas.
- Auditoria centralizada.

La infraestructura se apoya en Config Server, Eureka y Gateway.

## 3. Microservicios

Explicar brevemente:

- `config-server`: configuracion centralizada.
- `registry-server`: descubrimiento con Eureka.
- `gateway`: entrada unica y seguridad.
- `auth-service`: JWT, usuarios, roles y clientes.
- `catalogo-service`: productos y categorias.
- `tienda-service`: tiendas, terminales y zonas.
- `inventario-service`: stock por producto y tienda.
- `venta-service`: venta fisica, venta online, pagos DEV, comprobantes internos y reportes de ventas.
- `auditoria-service`: trazabilidad best-effort de eventos.

## 4. Venta fisica

La venta fisica ocurre cuando el pago ya fue realizado. Por eso descuenta stock inmediatamente y queda `CONFIRMADA/PAGADO`.

## 5. Venta online

La venta online no descuenta stock al crearse. Primero reserva por 1 hora y queda `PENDIENTE_PAGO/PENDIENTE`. Si se confirma el pago, la reserva se convierte en descuento. Si vence, se libera.

## 6. Inventario por tienda

El stock se maneja por `productoId + tiendaId`. Esto permite multitienda y evita vender online desde una tienda offline.

## 7. Idempotencia

Ventas usa `operacionId`. Inventario usa `operacionId + lineaId + productoId + tiendaId + tipoMovimiento`. Esto evita duplicar descuentos, reservas o reposiciones.

## 8. Observabilidad

Prometheus recolecta metricas, Grafana las muestra, Promtail envia logs a Loki, y Actuator expone health y metricas.

## 8.1 Reportes DEV

El cierre DEV agrega reportes administrativos basicos sin crear otro microservicio: ventas, pagos y comprobantes en `venta-service`; stock bajo y movimientos en `inventario-service`. Admin ve todo; admin tienda y vendedor ven solo sus tiendas; cliente no consulta reportes.

## 9. Circuit Breaker

Si Inventario falla, Venta responde con error controlado y no confirma una venta inconsistente.

## 10. Decisiones importantes

- Se elimino `cliente-service`; clientes viven en Auth.
- El catalogo trabaja con Producto como dominio oficial.
- No hay foreign keys entre bases de microservicios.
- Flyway controla el esquema.
- Hibernate valida, no actualiza.

## Preguntas posibles

**Por que no tener cliente-service?**  
Porque el proyecto no necesitaba un dominio complejo de clientes todavia. Clientes basicos encajan como modulo separado dentro de Auth.

**Por que no usar foreign keys entre servicios?**  
Porque cada microservicio es propietario de su base. Se usan IDs logicos y validaciones por API.

**Como evitan descontar stock dos veces?**  
Con idempotencia por `operacionId + lineaId + productoId + tiendaId + tipoMovimiento`.

**Que pasa si una tienda esta offline?**  
No atiende ventas online ni debe prometer stock web desde esa tienda.

**Que falta para produccion real?**  
SUNAT real, XML UBL, firma digital, CDR, pasarela real, frontend web, frontend POS, lector de barras, impresion real y despliegue productivo.
