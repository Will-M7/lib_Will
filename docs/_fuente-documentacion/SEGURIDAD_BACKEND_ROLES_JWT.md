# Seguridad backend roles JWT

## Funcionamiento JWT
`auth-service` genera JWT. Los servicios y Gateway actuan como resource servers. Claims relevantes:
- `sub`: username.
- `roles`: authorities como `ROLE_ADMIN`.
- `usuarioId`.
- `clienteId` si el usuario tiene ficha cliente asociada.
- `tiendaIds` para alcance multitienda.

## Roles detectados
- `ROLE_ADMIN`
- `ROLE_ADMIN_TIENDA`
- `ROLE_VENDEDOR`
- `ROLE_CLIENTE`
- `ROLE_REPARTIDOR`
- `ROLE_INTERNAL` via filtro de API key interna.

## Reglas por servicio
### config-server
No encontrado

### registry-server
No encontrado

### gateway
infra\gateway\src\main\java\com\upeu\gateway\config\SecurityConfig.java



### auth-service
services\auth-service\src\main\java\com\libwill\auth\config\SecurityConfig.java

- `"/api/auth/login", "/api/auth/register", "/api/auth/health", "/actuator/health"` -> `permitAll` ``
- `"/actuator/info"` -> `authenticated` ``
- `"/actuator/prometheus"` -> `permitAll` ``
- `"/actuator/prometheus"` -> `hasRole` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `permitAll` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `hasRole` ``
- `"/api/auth/admin/**"` -> `hasRole` ``
- `"/api/auth/internal/**"` -> `hasAuthority` ``
- `HttpMethod.POST, "/api/asistencias/entrada", "/api/asistencias/salida"` -> `hasRole` ``
- `HttpMethod.GET, "/api/asistencias/mis-horas"` -> `hasRole` ``
- `HttpMethod.GET, "/api/asistencias/tiendas/**"` -> `hasAnyRole` ``
- `HttpMethod.GET, "/api/clientes"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/clientes/documento/**"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/clientes/*"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/clientes/validar-documento"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/clientes/**"` -> `hasAnyRole` ``
- `HttpMethod.PUT, "/api/clientes/**"` -> `hasAnyRole` ``
- `HttpMethod.PATCH, "/api/clientes/**"` -> `hasAnyRole` ``

### catalogo-service
services\catalogo-service\src\main\java\com\libwill\catalogo\config\SecurityConfig.java

- `"/actuator/health"` -> `permitAll` ``
- `"/actuator/info"` -> `authenticated` ``
- `"/actuator/prometheus"` -> `permitAll` ``
- `"/actuator/prometheus"` -> `hasAuthority` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `permitAll` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `hasAuthority` ``
- `HttpMethod.GET, "/api/productos/publicos", "/api/productos/publicos/*"` -> `permitAll` ``
- `HttpMethod.POST, "/api/productos/**", "/api/categorias/**"` -> `hasAuthority` ``
- `HttpMethod.PUT, "/api/productos/**", "/api/categorias/**"` -> `hasAuthority` ``
- `HttpMethod.DELETE, "/api/productos/**", "/api/categorias/**"` -> `hasAuthority` ``

### tienda-service
services\tienda-service\src\main\java\com\libwill\tienda\config\SecurityConfig.java

- `"/actuator/health"` -> `permitAll` ``
- `"/actuator/info"` -> `authenticated` ``
- `"/actuator/prometheus"` -> `permitAll` ``
- `"/actuator/prometheus"` -> `hasAuthority` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `permitAll` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `hasAuthority` ``
- `HttpMethod.POST, "/api/tiendas"` -> `hasAuthority` ``
- `HttpMethod.PUT, "/api/tiendas/**"` -> `hasAuthority` ``
- `HttpMethod.PATCH, "/api/tiendas/**"` -> `hasAuthority` ``
- `HttpMethod.POST, "/api/tiendas/*/terminales/**"` -> `hasAuthority` ``
- `HttpMethod.GET, "/api/tiendas/**"` -> `hasAnyAuthority` ``

### inventario-service
services\inventario-service\src\main\java\com\libwill\inventario\config\SecurityConfig.java

- `"/actuator/health"` -> `permitAll` ``
- `"/actuator/info"` -> `authenticated` ``
- `"/actuator/prometheus"` -> `permitAll` ``
- `"/actuator/prometheus"` -> `hasAuthority` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `permitAll` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `hasAuthority` ``
- `HttpMethod.GET, "/api/reportes/inventario/**"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/inventario/tiendas/*/productos", "/api/inventario/tiendas/*/productos/*/stock"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/inventario/tiendas/*/productos/*/movimientos", "/api/inventario/movimientos"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/inventario/tiendas/*/productos/*/ingresos"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/inventario/descontar"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/inventario/reservar"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/inventario/confirmar-reserva"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/inventario/liberar-reserva", "/api/inventario/reponer"` -> `hasAnyAuthority` ``

### venta-service
services\venta-service\src\main\java\com\libwill\ventas\config\SecurityConfig.java

- `"/actuator/health"` -> `permitAll` ``
- `"/actuator/info"` -> `authenticated` ``
- `"/actuator/prometheus"` -> `permitAll` ``
- `"/actuator/prometheus"` -> `hasAuthority` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `permitAll` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `hasAuthority` ``
- `"/api/ventas/internal/**"` -> `hasAuthority` ``
- `HttpMethod.POST, "/api/ventas/online/rapida"` -> `permitAll` ``
- `HttpMethod.GET, "/api/ventas/online/rapida/*"` -> `permitAll` ``
- `HttpMethod.POST, "/api/pagos/online/rapida/**"` -> `permitAll` ``
- `HttpMethod.GET, "/api/ventas"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/ventas/*", "/api/ventas/*/detalle"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/ventas"` -> `hasAnyAuthority` ``
- `HttpMethod.PATCH, "/api/ventas/*/confirmar-pago"` -> `hasAnyAuthority` ``
- `HttpMethod.PATCH, "/api/ventas/*/anular"` -> `hasAnyAuthority` ``
- `HttpMethod.PATCH, "/api/ventas/*/expirar-reserva"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/ventas/compensaciones-pendientes"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/ventas/operaciones/estado"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/ventas/outbox"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/ventas/outbox/procesar-pendientes"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/ventas/compensaciones-pendientes/reintentar-elegibles"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/ventas/compensaciones-pendientes/*/reintentar"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/ventas/expirar-reservas-vencidas"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/pagos/ventas/*"` -> `hasAnyAuthority` ``
- `HttpMethod.POST, "/api/pagos/*/comprobante"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/pagos/**"` -> `hasAnyAuthority` ``
- `HttpMethod.PATCH, "/api/pagos/*/aprobar", "/api/pagos/*/rechazar"` -> `hasAuthority` ``
- `HttpMethod.POST, "/api/comprobantes/ventas/*"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/comprobantes/**"` -> `hasAnyAuthority` ``
- `HttpMethod.PATCH, "/api/comprobantes/*/anular"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/reportes/**"` -> `hasAnyAuthority` ``

### auditoria-service
services\auditoria-service\src\main\java\com\libwill\auditoria\config\SecurityConfig.java

- `"/actuator/health"` -> `permitAll` ``
- `"/actuator/info"` -> `authenticated` ``
- `"/actuator/prometheus"` -> `permitAll` ``
- `"/actuator/prometheus"` -> `hasAuthority` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `permitAll` ``
- `"/swagger-ui/**", "/v3/api-docs/**"` -> `hasAuthority` ``
- `HttpMethod.POST, "/api/auditoria/eventos"` -> `hasAnyAuthority` ``
- `HttpMethod.GET, "/api/auditoria/**"` -> `hasAuthority` ``

### delivery-service
services\delivery-service\src\main\java\com\libwill\delivery\config\SecurityConfig.java

- `"/actuator/health"` -> `permitAll` ``
- `"/actuator/info"` -> `authenticated` ``
- `"/actuator/prometheus"` -> `permitAll` ``
- `"/actuator/prometheus"` -> `hasAuthority` ``
- `"/swagger-ui/**","/v3/api-docs/**"` -> `permitAll` ``
- `"/swagger-ui/**","/v3/api-docs/**"` -> `hasAuthority` ``
- `"/api/delivery/internal/**"` -> `hasAuthority` ``
- `"/api/delivery/admin/**"` -> `hasAuthority` ``
- `HttpMethod.POST,"/api/delivery/repartidores/solicitudes"` -> `hasAuthority` ``
- `HttpMethod.GET,"/api/delivery/repartidores/solicitudes/mia"` -> `hasAnyAuthority` ``
- `"/api/delivery/repartidor/**","/api/delivery/solicitudes/**"` -> `hasAuthority` ``
- `"/api/delivery/ventas/**"` -> `hasAnyAuthority` ``
- `HttpMethod.GET,"/api/delivery/mis-deliveries"` -> `hasAuthority` ``

## Endpoints publicos principales
- Login/register en auth.
- Productos publicos.
- Venta online rapida publica.
- Pago online rapido publico.
- Health basico.
- Swagger/Prometheus en DEV si flags lo permiten.

## Restriccion por tiendaIds
Servicios como venta, inventario, tienda y auth usan `tiendaIds` para validar que vendedor/admin tienda opere solo su tienda.

## Restriccion por clienteId
Clientes solo consultan/operan sus recursos cuando `clienteId` del JWT coincide con el recurso.

## Swagger y Actuator
La configuracion DEV permite Swagger y Prometheus publicos por flags. En PROD deben quedar deshabilitados/protegidos segun configuracion de FASE 1.

## Riesgos actuales
- Secretos DEV tienen defaults; en PROD deben ser variables.
- Reglas de seguridad estan repetidas por servicio; esto es defensivo pero requiere mantenimiento cuidadoso.
- Usuarios con multiples roles pueden activar restricciones de negocio, como cliente con `ROLE_REPARTIDOR` que no puede comprar.

## Recomendacion empresarial
- Centralizar matriz de permisos en documentacion versionada.
- Pruebas automatizadas por endpoint/rol.
- Rotacion de JWT secret/API keys.
- WAF/rate limiting en Gateway.
- Separar cuentas operativas cuando un usuario tiene rol repartidor y cliente.

## Hallazgos clave
- Seguridad esta endurecida y no depende solo del Gateway.
- `ROLE_INTERNAL` y API key interna ya protegen endpoints internos.
- Se necesita disciplina para mantener Swagger/Prometheus cerrados en PROD.
