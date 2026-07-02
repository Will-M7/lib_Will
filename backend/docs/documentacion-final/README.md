# Documentacion final LibWill

Esta carpeta contiene la documentacion final del backend distribuido LibWill, preparada para revision tecnica, exposicion y pruebas funcionales.

## Indice

1. [Resumen ejecutivo](01-resumen-ejecutivo.md)
2. [Arquitectura general](02-arquitectura-general.md)
3. [Microservicios](03-microservicios.md)
4. [Modelo de datos](04-modelo-datos.md)
5. [Flujos de negocio](05-flujos-negocio.md)
6. [Endpoints y Postman](06-endpoints-postman.md)
7. [Observabilidad](07-observabilidad.md)
8. [Circuit Breaker](08-circuit-breaker.md)
9. [Seguridad](09-seguridad.md)
10. [Guion de exposicion](10-guion-exposicion.md)

## Servicios activos

- `config-server`
- `registry-server`
- `gateway`
- `auth-service`
- `catalogo-service`
- `tienda-service`
- `inventario-service`
- `venta-service`
- `auditoria-service`

## URLs principales DEV

- Gateway: `http://localhost:7091`
- Eureka: `http://localhost:7081`
- Prometheus: `http://localhost:19090`
- Grafana: `http://localhost:13000`
- Loki ready: `http://localhost:13100/ready`

## Cierre DEV Paso H

El backend DEV queda documentado con 9 modulos activos, auditoria centralizada, pagos DEV con voucher, comprobantes internos DEV y reportes basicos en `venta-service` e `inventario-service`.

Reportes principales:

- `/api/reportes/ventas/resumen`
- `/api/reportes/ventas/por-tienda`
- `/api/reportes/ventas/por-canal`
- `/api/reportes/pagos/resumen`
- `/api/reportes/comprobantes/resumen`
- `/api/reportes/inventario/stock-bajo`
- `/api/reportes/inventario/movimientos/resumen`

Limites explicitos del cierre DEV:

- No SUNAT.
- No XML UBL.
- No firma digital.
- No CDR.
- No pasarelas reales Culqi/Niubiz/Yape API.
- No frontend web ni POS.
