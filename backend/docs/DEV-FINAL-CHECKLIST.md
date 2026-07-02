# LibWill DEV Final Checklist

## Modulos activos

- `config-server`
- `registry-server`
- `gateway`
- `auth-service`
- `catalogo-service`
- `tienda-service`
- `inventario-service`
- `venta-service`
- `auditoria-service`

## Puertos DEV

- Config Server: `7071`
- Eureka: `7081`
- Gateway: `7091`
- Auth: `8041`
- Catalogo: `8081`
- Tienda: `8083`
- Inventario: `8085`
- Venta: `8087`
- Auditoria: `8089`

## Bases de datos DEV

- `mysql-catalogo-dev`: `3311`
- `mysql-tienda-dev`: `3312`
- `mysql-inventario-dev`: `3313`
- `mysql-venta-dev`: `3314`
- `mysql-auth-dev`: `3315`
- `mysql-auditoria-dev`: `3316`

## Observabilidad

- Grafana: `http://localhost:13000`
- Prometheus: `http://localhost:19090`
- Loki: `http://localhost:13100`

Checklist:

- [ ] Revisar targets Prometheus para los 9 modulos.
- [ ] Revisar logs en Loki por etiqueta `service`.
- [ ] Validar `GET /actuator/health`.
- [ ] Validar `GET /actuator/prometheus` donde corresponda.

Resultado operativo final del 2026-06-18:

- Los 9 modulos respondieron `UP` en `/actuator/health`.
- Eureka registro `AUTH-SERVICE`, `CATALOGO-SERVICE`, `TIENDA-SERVICE`, `INVENTARIO-SERVICE`, `VENTA-SERVICE`, `AUDITORIA-SERVICE` y `GATEWAY`.
- Puertos de observabilidad documentados sin cambios: Grafana `13000`, Prometheus `19090`, Loki `13100`.

## Endpoints clave

- Auth: `/api/auth/login`, `/api/auth/me`, `/api/clientes`
- Catalogo: `/api/productos`, `/api/categorias`
- Tienda: `/api/tiendas`, `/api/tiendas/{id}/terminales`
- Inventario: `/api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock`
- Venta: `/api/ventas`
- Pagos: `/api/pagos/ventas/{ventaId}`, `/api/pagos/{pagoId}/comprobante`
- Comprobantes: `/api/comprobantes/ventas/{ventaId}`, `/api/comprobantes/{id}/representacion`
- Auditoria: `/api/auditoria/eventos`
- Reportes ventas: `/api/reportes/ventas/resumen`, `/api/reportes/ventas/por-tienda`, `/api/reportes/ventas/por-canal`
- Reportes pagos: `/api/reportes/pagos/resumen`
- Reportes comprobantes: `/api/reportes/comprobantes/resumen`
- Reportes inventario: `/api/reportes/inventario/stock-bajo`, `/api/reportes/inventario/movimientos/resumen`

## Flujo E2E final

1. Login cliente.
2. Crear venta online.
3. Registrar pago.
4. Subir voucher.
5. Login vendedor/admin.
6. Aprobar pago.
7. Verificar venta confirmada.
8. Verificar stock descontado.
9. Verificar comprobante generado.
10. Consultar auditoria.
11. Consultar reporte.

Resultado validado el 2026-06-18 por Gateway:

- Venta online creada en `PENDIENTE_PAGO` / `PENDIENTE`.
- Pago registrado y voucher PDF subido; pago paso a `EN_REVISION`.
- Vendedor aprobo pago; venta quedo `CONFIRMADA` / `PAGADO`.
- Inventario convirtio reserva en descuento.
- Comprobante interno `BOLETA` generado y representacion textual respondio HTTP 200.
- Auditoria y reportes de ventas, pagos, comprobantes e inventario respondieron correctamente.

Correcciones aplicadas para cierre DEV:

- `inventario-service` levanta contra `mysql-inventario-dev:3313`; Flyway valida 6 migraciones y deja schema version `6`.
- La migracion legacy `V3__add_tienda_to_stock.sql` no se modifico: en base limpia el indice `uk_stock_libros_libro` existe despues de V1/V2; el fallo original correspondia a un estado DEV intermedio donde el indice ya no estaba.
- `inventario-service` permite `ROLE_CLIENTE` en consulta de stock basico requerida por venta online y `ROLE_VENDEDOR` en `confirmar-reserva` requerida por aprobacion de pago.
- `venta-service` agrega V12 para normalizar `ventas.estado` a `VARCHAR(30)` y V13 para ampliar `comprobantes_venta.operacion_id` a `VARCHAR(100)`.

## Postman

- Collection: `docs/postman/libwill-e2e.postman_collection.json`
- Environment: `docs/postman/libwill-dev.postman_environment.json`

Checklist:

- [ ] Auth.
- [ ] Catalogo.
- [ ] Tienda.
- [ ] Inventario.
- [ ] Venta fisica.
- [ ] Venta online.
- [ ] Seguridad y alcance.
- [ ] Auditoria.
- [ ] Pagos con voucher.
- [ ] Comprobantes.
- [ ] Reportes.
- [ ] Health.
- [ ] Casos negativos principales.

## Maven

Ejecutar en cada modulo:

```powershell
mvn -q test
mvn -q -DskipTests package
```

Modulos Maven:

- `infra/config-server`
- `infra/registry-server`
- `infra/gateway`
- `services/auth-service`
- `services/catalogo-service`
- `services/tienda-service`
- `services/inventario-service`
- `services/venta-service`
- `services/auditoria-service`

Resultado final del 2026-06-18:

- `mvn -q test`: OK en los 9 modulos.
- `mvn -q -DskipTests package`: OK en los 9 modulos. En Windows fue necesario reiniciar cada servicio en su mismo puerto para liberar el jar activo antes del repackage.

## Docker

Comandos seguros de validacion:

```powershell
docker ps
docker compose -f infra/docker-compose.yml config
docker compose -f observability/docker-compose-dev.yml config
docker compose -f services/auth-service/docker-compose-dev.yml config
docker compose -f services/catalogo-service/docker-compose-dev.yml config
docker compose -f services/tienda-service/docker-compose-dev.yml config
docker compose -f services/inventario-service/docker-compose-dev.yml config
docker compose -f services/venta-service/docker-compose-dev.yml config
docker compose -f services/auditoria-service/docker-compose-dev.yml config
```

## Limitaciones DEV

- No SUNAT.
- No XML UBL.
- No firma digital.
- No CDR.
- No pasarela real.
- Storage local para vouchers.
- Comprobante interno no tributario.
- No PDF de comprobantes.
- No frontend todavia.

## Queda para produccion

- SUNAT real.
- Pasarela real.
- Frontend web.
- Frontend POS.
- Lector de barras.
- Impresion real.
- Despliegue productivo.
- Alertas formales.
- Dashboards versionados por servicio.
