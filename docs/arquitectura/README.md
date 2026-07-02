# Arquitectura

LibWill usa arquitectura de microservicios. Cada servicio concentra un dominio y se comunica por HTTP mediante Gateway/Eureka y Feign.

## Componentes

- `config-server`: entrega configuracion por perfil desde `backend/infra/config-repo`.
- `registry-server`: Eureka permite resolver servicios por nombre logico.
- `gateway`: entrada unica del frontend y Postman. Aplica CORS, seguridad JWT y rutas.
- Servicios de dominio: auth, catalogo, tienda, inventario, venta, auditoria y delivery.

## Gateway

El gateway escucha en `7091` y enruta:

- `/api/auth/**` y `/api/clientes/**` a `auth-service`.
- `/api/productos/**` y `/api/categorias/**` a `catalogo-service`.
- `/api/tiendas/**` a `tienda-service`.
- `/api/inventario/**` y `/api/reportes/inventario/**` a `inventario-service`.
- `/api/ventas/**`, `/api/pagos/**`, `/api/comprobantes/**` y reportes de ventas/pagos/comprobantes a `venta-service`.
- `/api/auditoria/**` a `auditoria-service`.
- `/api/delivery/**` a `delivery-service`.

## Comunicacion

`venta-service` coordina catalogo, clientes, tiendas, inventario, auditoria y delivery. `inventario-service` valida productos y tiendas. `delivery-service` consulta contexto de venta y notifica entrega. La auditoria se registra en modo best-effort para no romper el flujo principal si falla.

## Flujo General

1. El usuario inicia sesion en `auth-service`.
2. El frontend envia el JWT al gateway.
3. El gateway valida y enruta.
4. Los servicios resuelven dependencias por Eureka.
5. Cada servicio persiste en su propia base MySQL.
6. Actuator expone salud y metricas para Prometheus.
