# Mapa microservicios y dominios

## config-server

**Responsabilidad principal:** Configuracion centralizada.  
**Puerto DEV:** 7071.  
**Base de datos:** No aplica.  
**Flyway:** No detectado. **ddl-auto:** No encontrado.

**Entidades y enums principales**
No aplica o no encontrado.

**DTOs principales**
- No encontrado

**Controladores**
- No encontrado

**Servicios**
- No encontrado

**Repositorios**
- No encontrado

**Endpoints principales**
No expone endpoints de negocio detectados.

**Migraciones/tablas**
No tiene migraciones Flyway propias detectadas.

**Comunicacion saliente**
No se detectaron Feign clients salientes.

**Comunicacion entrante via Feign**
No se detectaron clientes Feign directos hacia este servicio.

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## registry-server

**Responsabilidad principal:** Descubrimiento Eureka.  
**Puerto DEV:** 7081.  
**Base de datos:** No aplica.  
**Flyway:** No detectado. **ddl-auto:** No encontrado.

**Entidades y enums principales**
No aplica o no encontrado.

**DTOs principales**
- No encontrado

**Controladores**
- No encontrado

**Servicios**
- No encontrado

**Repositorios**
- No encontrado

**Endpoints principales**
No expone endpoints de negocio detectados.

**Migraciones/tablas**
No tiene migraciones Flyway propias detectadas.

**Comunicacion saliente**
No se detectaron Feign clients salientes.

**Comunicacion entrante via Feign**
No se detectaron clientes Feign directos hacia este servicio.

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## gateway

**Responsabilidad principal:** Entrada externa y ruteo.  
**Puerto DEV:** 7091.  
**Base de datos:** No aplica.  
**Flyway:** No detectado. **ddl-auto:** No encontrado.

**Entidades y enums principales**
No aplica o no encontrado.

**DTOs principales**
- No encontrado

**Controladores**
- No encontrado

**Servicios**
- No encontrado

**Repositorios**
- No encontrado

**Endpoints principales**
No expone endpoints de negocio detectados.

**Migraciones/tablas**
No tiene migraciones Flyway propias detectadas.

**Comunicacion saliente**
No se detectaron Feign clients salientes.

**Comunicacion entrante via Feign**
No se detectaron clientes Feign directos hacia este servicio.

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## auth-service

**Responsabilidad principal:** Identidad, usuarios, clientes y roles.  
**Puerto DEV:** 8041.  
**Base de datos:** db_auth.  
**Flyway:** Si. **ddl-auto:** validate.

**Entidades y enums principales**
| Nombre | Tabla/Valores | Archivo |
| --- | --- | --- |
| AsistenciaVendedor | asistencias_vendedores | services\auth-service\src\main\java\com\libwill\auth\entity\AsistenciaVendedor.java |
| Cliente | clientes | services\auth-service\src\main\java\com\libwill\auth\entity\Cliente.java |
| EstadoAsistencia | Enum: ABIERTA, CERRADA, CERRADA_MANUAL | services\auth-service\src\main\java\com\libwill\auth\entity\EstadoAsistencia.java |
| Rol | roles | services\auth-service\src\main\java\com\libwill\auth\entity\Rol.java |
| TipoDocumento | Enum: DNI, RUC, CE, PASAPORTE, CONSUMIDOR_FINAL | services\auth-service\src\main\java\com\libwill\auth\entity\TipoDocumento.java |
| Usuario | usuarios | services\auth-service\src\main\java\com\libwill\auth\entity\Usuario.java |
| UsuarioTienda | usuarios_tiendas | services\auth-service\src\main\java\com\libwill\auth\entity\UsuarioTienda.java |

**DTOs principales**
- `AdminCreateUserRequest`
- `AsistenciaRequest`
- `AsistenciaResponse`
- `AuditoriaEventoRequest`
- `ClienteRequest`
- `ClienteResponse`
- `LoginRequest`
- `LoginResponse`
- `RegisterRequest`
- `UsuarioResponse`
- `ValidarDocumentoRequest`
- `ValidarDocumentoResponse`
- `VendedorTiendaResponse`

**Controladores**
- `AsistenciaController`
- `AuthController`
- `ClienteController`
- `InternalUsuarioRolController`
- `InternalVendedorController`

**Servicios**
- `AsistenciaService`
- `AuditoriaClientService`
- `AuthService`
- `ClienteService`
- `UsuarioScopeService`

**Repositorios**
- `AsistenciaVendedorRepository`
- `ClienteRepository`
- `RolRepository`
- `UsuarioRepository`
- `UsuarioTiendaRepository`

**Endpoints principales**
| Metodo | Ruta | Controller |
| --- | --- | --- |
| POST | /api/asistencias/entrada | AsistenciaController |
| POST | /api/asistencias/salida | AsistenciaController |
| GET | /api/asistencias/mis-horas | AsistenciaController |
| GET | /api/asistencias/tiendas/{tiendaId} | AsistenciaController |
| POST | /api/auth/login | AuthController |
| POST | /api/auth/register | AuthController |
| GET | /api/auth/me | AuthController |
| POST | /api/auth/admin/usuarios | AuthController |
| GET | /api/auth/health | AuthController |
| GET | /api/clientes | ClienteController |
| GET | /api/clientes/{id} | ClienteController |
| GET | /api/clientes/documento/{tipoDocumento}/{numeroDocumento} | ClienteController |
| POST | /api/clientes | ClienteController |
| PUT | /api/clientes/{id} | ClienteController |
| PATCH | /api/clientes/{id}/desactivar | ClienteController |
| POST | /api/clientes/validar-documento | ClienteController |
| PATCH | /api/auth/internal/usuarios/{usuarioId}/roles/repartidor | InternalUsuarioRolController |
| GET | /api/auth/internal/tiendas/{tiendaId}/vendedores | InternalVendedorController |

**Migraciones/tablas**
| Archivo | Tablas |
| --- | --- |
| services\auth-service\src\main\resources\db\migration\V1__create_auth_schema.sql | roles, usuarios, usuarios_roles |
| services\auth-service\src\main\resources\db\migration\V2__create_clientes_table.sql | clientes |
| services\auth-service\src\main\resources\db\migration\V3__add_usuario_scope.sql | usuarios_tiendas |
| services\auth-service\src\main\resources\db\migration\V4__create_seller_attendance.sql | asistencias_vendedores |
| services\auth-service\src\main\resources\db\migration\V5__add_role_repartidor.sql | Sin CREATE TABLE directo |

**Comunicacion saliente**
| Destino | Cliente | Mappings |
| --- | --- | --- |
| auditoria-service | AuditoriaClient |  |

**Comunicacion entrante via Feign**
| Origen | Cliente | Mappings |
| --- | --- | --- |
| venta-service | AuthVendedoresClient | /{tiendaId}/vendedores |
| venta-service | ClienteClient | /{id} |
| delivery-service | AuthClient | /api/auth/internal/usuarios/{usuarioId}/roles/repartidor |

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## catalogo-service

**Responsabilidad principal:** Catalogo de productos y categorias.  
**Puerto DEV:** 8081.  
**Base de datos:** db_catalogo.  
**Flyway:** Si. **ddl-auto:** validate.

**Entidades y enums principales**
| Nombre | Tabla/Valores | Archivo |
| --- | --- | --- |
| Categoria | categorias | services\catalogo-service\src\main\java\com\libwill\catalogo\entity\Categoria.java |
| Producto | productos | services\catalogo-service\src\main\java\com\libwill\catalogo\entity\Producto.java |
| TipoProducto | Enum: GENERAL, LIBRO, PAPELERIA, OFICINA, ESCOLAR, ARTEFACTO | services\catalogo-service\src\main\java\com\libwill\catalogo\entity\TipoProducto.java |

**DTOs principales**
- `AuditoriaEventoRequest`
- `CategoriaRequest`
- `CategoriaResponse`
- `ProductoPublicoResponse`
- `ProductoRequest`
- `ProductoResponse`

**Controladores**
- `CategoriaController`
- `ProductoController`

**Servicios**
- `AuditoriaClientService`
- `CategoriaService`
- `ProductoService`

**Repositorios**
- `CategoriaRepository`
- `ProductoRepository`

**Endpoints principales**
| Metodo | Ruta | Controller |
| --- | --- | --- |
| GET | /api/categorias | CategoriaController |
| GET | /api/categorias/{id} | CategoriaController |
| POST | /api/categorias | CategoriaController |
| PUT | /api/categorias/{id} | CategoriaController |
| DELETE | /api/categorias/{id} | CategoriaController |
| GET | /api/productos/publicos | ProductoController |
| GET | /api/productos/publicos/{id} | ProductoController |
| GET | /api/productos | ProductoController |
| GET | /api/productos/{id} | ProductoController |
| GET | /api/productos/sku/{sku} | ProductoController |
| POST | /api/productos | ProductoController |
| PUT | /api/productos/{id} | ProductoController |
| DELETE | /api/productos/{id} | ProductoController |

**Migraciones/tablas**
| Archivo | Tablas |
| --- | --- |
| services\catalogo-service\src\main\resources\db\migration\V1__create_legacy_catalog_schema.sql | categorias, libros |
| services\catalogo-service\src\main\resources\db\migration\V2__migrate_libros_to_productos.sql | productos |

**Comunicacion saliente**
| Destino | Cliente | Mappings |
| --- | --- | --- |
| auditoria-service | AuditoriaClient |  |

**Comunicacion entrante via Feign**
| Origen | Cliente | Mappings |
| --- | --- | --- |
| inventario-service | CatalogoProductosClient | /{id} |
| venta-service | CatalogoProductosClient | /{id} |

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## tienda-service

**Responsabilidad principal:** Tiendas, terminales POS y zonas.  
**Puerto DEV:** 8083.  
**Base de datos:** db_tiendas.  
**Flyway:** Si. **ddl-auto:** validate.

**Entidades y enums principales**
| Nombre | Tabla/Valores | Archivo |
| --- | --- | --- |
| EstadoTienda | Enum: ACTIVA, INACTIVA, OFFLINE, MANTENIMIENTO | services\tienda-service\src\main\java\com\libwill\tienda\entity\EstadoTienda.java |
| TerminalPos | terminales_pos | services\tienda-service\src\main\java\com\libwill\tienda\entity\TerminalPos.java |
| Tienda | tiendas | services\tienda-service\src\main\java\com\libwill\tienda\entity\Tienda.java |
| ZonaCobertura | zonas_cobertura | services\tienda-service\src\main\java\com\libwill\tienda\entity\ZonaCobertura.java |

**DTOs principales**
- `AuditoriaEventoRequest`
- `EstadoTiendaRequest`
- `OnlineRequest`
- `TerminalPosRequest`
- `TerminalPosResponse`
- `TiendaRequest`
- `TiendaResponse`
- `ZonaCoberturaRequest`
- `ZonaCoberturaResponse`

**Controladores**
- `TerminalPosController`
- `TiendaController`
- `ZonaCoberturaController`

**Servicios**
- `AuditoriaClientService`
- `TerminalPosService`
- `TiendaScopeService`
- `TiendaService`
- `ZonaCoberturaService`

**Repositorios**
- `TerminalPosRepository`
- `TiendaRepository`
- `ZonaCoberturaRepository`

**Endpoints principales**
| Metodo | Ruta | Controller |
| --- | --- | --- |
| GET | /api/tiendas/{tiendaId}/terminales | TerminalPosController |
| GET | /api/tiendas/{tiendaId}/terminales/{terminalId} | TerminalPosController |
| POST | /api/tiendas/{tiendaId}/terminales | TerminalPosController |
| PATCH | /api/tiendas/{tiendaId}/terminales/{terminalId}/sync | TerminalPosController |
| GET | /api/tiendas | TiendaController |
| GET | /api/tiendas/{id} | TiendaController |
| GET | /api/tiendas/codigo/{codigo} | TiendaController |
| POST | /api/tiendas | TiendaController |
| PUT | /api/tiendas/{id} | TiendaController |
| PATCH | /api/tiendas/{id}/estado | TiendaController |
| PATCH | /api/tiendas/{id}/online | TiendaController |
| PATCH | /api/tiendas/{id}/offline | TiendaController |
| GET | /api/tiendas/{tiendaId}/zonas | ZonaCoberturaController |
| POST | /api/tiendas/{tiendaId}/zonas | ZonaCoberturaController |
| DELETE | /api/tiendas/{tiendaId}/zonas/{zonaId} | ZonaCoberturaController |

**Migraciones/tablas**
| Archivo | Tablas |
| --- | --- |
| services\tienda-service\src\main\resources\db\migration\V1__create_tienda_schema.sql | tiendas, terminales_pos, zonas_cobertura |

**Comunicacion saliente**
| Destino | Cliente | Mappings |
| --- | --- | --- |
| auditoria-service | AuditoriaClient |  |

**Comunicacion entrante via Feign**
| Origen | Cliente | Mappings |
| --- | --- | --- |
| inventario-service | TiendaClient | /api/tiendas/{id} |
| venta-service | TiendaClient | /api/tiendas/{id}, /api/tiendas/{tiendaId}/terminales/{terminalId} |
| delivery-service | TiendaClient | /api/tiendas/{tiendaId} |

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## inventario-service

**Responsabilidad principal:** Stock por tienda y movimientos.  
**Puerto DEV:** 8085.  
**Base de datos:** db_inventario.  
**Flyway:** Si. **ddl-auto:** validate.

**Entidades y enums principales**
| Nombre | Tabla/Valores | Archivo |
| --- | --- | --- |
| MovimientoInventario | movimientos_inventario | services\inventario-service\src\main\java\com\libwill\inventario\entity\MovimientoInventario.java |
| StockProducto | stock_productos | services\inventario-service\src\main\java\com\libwill\inventario\entity\StockProducto.java |
| TipoMovimiento | Enum: INGRESO, SALIDA, RESERVA, LIBERACION_RESERVA, CONFIRMACION_RESERVA, REPOSICION, AJUSTE | services\inventario-service\src\main\java\com\libwill\inventario\entity\TipoMovimiento.java |

**DTOs principales**
- `AuditoriaEventoRequest`
- `ConfirmarReservaStockRequest`
- `DescuentoStockRequest`
- `IngresoStockRequest`
- `MovimientoInventarioResponse`
- `ProductoResumenResponse`
- `ProductoTiendaResponse`
- `ReporteMovimientosPorTipoResponse`
- `ReporteMovimientosResumenResponse`
- `ReporteStockBajoResponse`
- `ReposicionStockRequest`
- `ReservaStockRequest`
- `StockResponse`
- `TiendaResumenResponse`

**Controladores**
- `InventarioController`
- `ReporteInventarioController`

**Servicios**
- `AuditoriaClientService`
- `CatalogoProductoValidator`
- `InventarioService`
- `ReporteInventarioService`
- `TiendaValidator`

**Repositorios**
- `MovimientoInventarioRepository`
- `StockProductoRepository`

**Endpoints principales**
| Metodo | Ruta | Controller |
| --- | --- | --- |
| GET | /api/inventario/tiendas/{tiendaId}/productos | InventarioController |
| GET | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/stock | InventarioController |
| POST | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/ingresos | InventarioController |
| POST | /api/inventario/descontar | InventarioController |
| POST | /api/inventario/reservar | InventarioController |
| POST | /api/inventario/liberar-reserva | InventarioController |
| POST | /api/inventario/confirmar-reserva | InventarioController |
| POST | /api/inventario/reponer | InventarioController |
| GET | /api/inventario/movimientos | InventarioController |
| GET | /api/inventario/tiendas/{tiendaId}/productos/{productoId}/movimientos | InventarioController |
| GET | /api/reportes/inventario/stock-bajo | ReporteInventarioController |
| GET | /api/reportes/inventario/movimientos/resumen | ReporteInventarioController |

**Migraciones/tablas**
| Archivo | Tablas |
| --- | --- |
| services\inventario-service\src\main\resources\db\migration\V1__create_legacy_inventario_schema.sql | stock_libros, movimientos_inventario |
| services\inventario-service\src\main\resources\db\migration\V2__migrate_stock_to_producto.sql | Sin CREATE TABLE directo |
| services\inventario-service\src\main\resources\db\migration\V3__add_tienda_to_stock.sql | Sin CREATE TABLE directo |
| services\inventario-service\src\main\resources\db\migration\V4__add_operacion_id_to_movimientos.sql | Sin CREATE TABLE directo |
| services\inventario-service\src\main\resources\db\migration\V5__allow_reposicion_tipo_movimiento.sql | Sin CREATE TABLE directo |
| services\inventario-service\src\main\resources\db\migration\V6__add_linea_to_movimientos.sql | Sin CREATE TABLE directo |
| services\inventario-service\src\main\resources\db\migration\V7__add_store_product_visibility.sql | Sin CREATE TABLE directo |

**Comunicacion saliente**
| Destino | Cliente | Mappings |
| --- | --- | --- |
| auditoria-service | AuditoriaClient |  |
| catalogo-service | CatalogoProductosClient | /{id} |
| tienda-service | TiendaClient | /api/tiendas/{id} |

**Comunicacion entrante via Feign**
| Origen | Cliente | Mappings |
| --- | --- | --- |
| venta-service | InventarioClient | /tiendas/{tiendaId}/productos/{productoId}/stock, /descontar, /reservar, /liberar-reserva, /confirmar-reserva, /reponer |

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## venta-service

**Responsabilidad principal:** Ventas, pagos, comprobantes, compensaciones y outbox.  
**Puerto DEV:** 8087.  
**Base de datos:** db_venta.  
**Flyway:** Si. **ddl-auto:** validate.

**Entidades y enums principales**
| Nombre | Tabla/Valores | Archivo |
| --- | --- | --- |
| AsignacionVendedorOnline | asignacion_vendedores_online | services\venta-service\src\main\java\com\libwill\ventas\entity\AsignacionVendedorOnline.java |
| CanalVenta | Enum: FISICA, ONLINE | services\venta-service\src\main\java\com\libwill\ventas\entity\CanalVenta.java |
| CompensacionPendiente | compensaciones_pendientes | services\venta-service\src\main\java\com\libwill\ventas\entity\CompensacionPendiente.java |
| ComprobanteVenta | comprobantes_venta | services\venta-service\src\main\java\com\libwill\ventas\entity\ComprobanteVenta.java |
| ComprobanteVentaDetalle | comprobantes_venta_detalle | services\venta-service\src\main\java\com\libwill\ventas\entity\ComprobanteVentaDetalle.java |
| EstadoCompensacion | Enum: PENDIENTE, RESUELTA, FALLIDA | services\venta-service\src\main\java\com\libwill\ventas\entity\EstadoCompensacion.java |
| EstadoComprobante | Enum: GENERADO, ANULADO | services\venta-service\src\main\java\com\libwill\ventas\entity\EstadoComprobante.java |
| EstadoPago | Enum: PENDIENTE, EN_REVISION, APROBADO, RECHAZADO, ANULADO, PAGADO, FALLIDO, EXPIRADO | services\venta-service\src\main\java\com\libwill\ventas\entity\EstadoPago.java |
| EstadoVenta | Enum: REGISTRADA, PENDIENTE_PAGO, CONFIRMADA, ENTREGADA, ANULADA, EXPIRADA, FALLIDA, COMPENSACION_PENDIENTE | services\venta-service\src\main\java\com\libwill\ventas\entity\EstadoVenta.java |
| MetodoPago | Enum: EFECTIVO, YAPE, PLIN, TARJETA, TRANSFERENCIA, DEPOSITO, TARJETA_MANUAL | services\venta-service\src\main\java\com\libwill\ventas\entity\MetodoPago.java |
| OutboxEvent | outbox_events | services\venta-service\src\main\java\com\libwill\ventas\entity\OutboxEvent.java |
| OutboxStatus | Enum: PENDIENTE, PROCESADO, FALLIDO | services\venta-service\src\main\java\com\libwill\ventas\entity\OutboxStatus.java |
| PagoVenta | pagos_venta | services\venta-service\src\main\java\com\libwill\ventas\entity\PagoVenta.java |
| SerieComprobante | series_comprobante | services\venta-service\src\main\java\com\libwill\ventas\entity\SerieComprobante.java |
| TipoCliente | Enum: REGISTRADO, INVITADO | services\venta-service\src\main\java\com\libwill\ventas\entity\TipoCliente.java |
| TipoCompensacion | Enum: LIBERAR_RESERVA, REPONER_STOCK | services\venta-service\src\main\java\com\libwill\ventas\entity\TipoCompensacion.java |
| TipoComprobante | Enum: TICKET, BOLETA, FACTURA | services\venta-service\src\main\java\com\libwill\ventas\entity\TipoComprobante.java |
| Venta | ventas | services\venta-service\src\main\java\com\libwill\ventas\entity\Venta.java |
| VentaItem | venta_items | services\venta-service\src\main\java\com\libwill\ventas\entity\VentaItem.java |

**DTOs principales**
- `AnularComprobanteRequest`
- `AuditoriaEventoRequest`
- `ClienteInvitadoRequest`
- `ClienteResumenResponse`
- `CompensacionPendienteResponse`
- `ComprobanteDetalleResponse`
- `ComprobanteFiltro`
- `ComprobanteResponse`
- `ConfirmarReservaStockRequest`
- `CrearVentaItemRequest`
- `CrearVentaRapidaRequest`
- `CrearVentaRequest`
- `DescuentoStockRequest`
- `EstadoOperativoVentaResponse`
- `ExpiracionReservasResponse`
- `GenerarComprobanteRequest`
- `OutboxEventResponse`
- `OutboxProcessResponse`
- `PagoFiltro`
- `PagoResponse`
- `ProductoResumenResponse`
- `RegistrarPagoRequest`
- `ReintentoCompensacionesResponse`
- `ReporteComprobantesResumenResponse`
- `ReportePagosResumenResponse`
- `ReporteVentasPorCanalResponse`
- `ReporteVentasPorTiendaResponse`
- `ReporteVentasResumenResponse`
- `ReposicionStockRequest`
- `ReservaStockRequest`
- `RevisarPagoRequest`
- `StockResponse`
- `TerminalPosResumenResponse`
- `TiendaResumenResponse`
- `VendedorTiendaResponse`
- `VentaDeliveryContextResponse`
- `VentaDetalleResponse`
- `VentaItemResponse`
- `VentaResponse`

**Controladores**
- `ComprobanteController`
- `InternalVentaDeliveryController`
- `OutboxController`
- `PagoController`
- `ReporteVentaController`
- `VentaController`

**Servicios**
- `AsignacionVendedorService`
- `AuditoriaClientService`
- `CompensacionPendienteScheduler`
- `ComprobanteService`
- `DeliveryIntegrationService`
- `DomainEventPayload`
- `ExpiracionReservasScheduler`
- `ExternalServiceFacade`
- `OutboxMetrics`
- `OutboxScheduler`
- `OutboxService`
- `PagoService`
- `ReporteVentaService`
- `VentaDeliveryContextService`
- `VentaOperationalMetrics`
- `VentaService`

**Repositorios**
- `AsignacionVendedorOnlineRepository`
- `CompensacionPendienteRepository`
- `ComprobanteVentaRepository`
- `OutboxEventRepository`
- `PagoVentaRepository`
- `SerieComprobanteRepository`
- `VentaRepository`

**Endpoints principales**
| Metodo | Ruta | Controller |
| --- | --- | --- |
| POST | /api/comprobantes/ventas/{ventaId} | ComprobanteController |
| GET | /api/comprobantes/{id} | ComprobanteController |
| GET | /api/comprobantes/ventas/{ventaId} | ComprobanteController |
| GET | /api/comprobantes | ComprobanteController |
| PATCH | /api/comprobantes/{id}/anular | ComprobanteController |
| GET | /api/comprobantes/{id}/representacion | ComprobanteController |
| GET | /api/ventas/internal/{ventaId}/delivery-context | InternalVentaDeliveryController |
| PATCH | /api/ventas/internal/{ventaId}/entregada | InternalVentaDeliveryController |
| GET | /api/ventas/outbox | OutboxController |
| POST | /api/ventas/outbox/procesar-pendientes | OutboxController |
| POST | /api/pagos/online/rapida/{codigoSeguimiento} | PagoController |
| POST | /api/pagos/online/rapida/{codigoSeguimiento}/{pagoId}/comprobante | PagoController |
| POST | /api/pagos/ventas/{ventaId} | PagoController |
| POST | /api/pagos/{pagoId}/comprobante | PagoController |
| GET | /api/pagos/{pagoId} | PagoController |
| GET | /api/pagos/ventas/{ventaId} | PagoController |
| GET | /api/pagos | PagoController |
| PATCH | /api/pagos/{pagoId}/aprobar | PagoController |
| PATCH | /api/pagos/{pagoId}/rechazar | PagoController |
| GET | /api/pagos/{pagoId}/comprobante | PagoController |
| GET | /api/reportes/ventas/resumen | ReporteVentaController |
| GET | /api/reportes/ventas/por-tienda | ReporteVentaController |
| GET | /api/reportes/ventas/por-canal | ReporteVentaController |
| GET | /api/reportes/pagos/resumen | ReporteVentaController |
| GET | /api/reportes/comprobantes/resumen | ReporteVentaController |
| POST | /api/ventas/online/rapida | VentaController |
| GET | /api/ventas/online/rapida/{codigoSeguimiento} | VentaController |
| POST | /api/ventas | VentaController |
| GET | /api/ventas/compensaciones-pendientes | VentaController |
| POST | /api/ventas/compensaciones-pendientes/reintentar-elegibles | VentaController |
| POST | /api/ventas/compensaciones-pendientes/{id}/reintentar | VentaController |
| GET | /api/ventas/operaciones/estado | VentaController |
| POST | /api/ventas/expirar-reservas-vencidas | VentaController |
| GET | /api/ventas | VentaController |
| GET | /api/ventas/{id} | VentaController |
| GET | /api/ventas/{id}/detalle | VentaController |
| PATCH | /api/ventas/{id}/anular | VentaController |
| PATCH | /api/ventas/{id}/confirmar-pago | VentaController |
| PATCH | /api/ventas/{id}/expirar-reserva | VentaController |

**Migraciones/tablas**
| Archivo | Tablas |
| --- | --- |
| services\venta-service\src\main\resources\db\migration\V10__create_pagos_venta_table.sql | pagos_venta |
| services\venta-service\src\main\resources\db\migration\V11__create_comprobantes_venta_tables.sql | series_comprobante, comprobantes_venta, comprobantes_venta_detalle |
| services\venta-service\src\main\resources\db\migration\V12__normalize_venta_estado_column.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V13__expand_comprobante_operacion_id.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V14__add_sales_assignment_and_guest.sql | asignacion_vendedores_online |
| services\venta-service\src\main\resources\db\migration\V15__add_compensaciones_pendientes.sql | compensaciones_pendientes |
| services\venta-service\src\main\resources\db\migration\V16__add_outbox_events.sql | outbox_events |
| services\venta-service\src\main\resources\db\migration\V1__create_venta_schema.sql | ventas, venta_items |
| services\venta-service\src\main\resources\db\migration\V2__allow_null_cliente_id.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V3__migrate_venta_items_to_producto.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V4__add_tienda_terminal_to_ventas.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V5__add_operacion_id_to_ventas.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V6__add_anulacion_fields_to_ventas.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V7__add_linea_to_venta_items.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V8__add_canal_pago_to_ventas.sql | Sin CREATE TABLE directo |
| services\venta-service\src\main\resources\db\migration\V9__create_shedlock_table.sql | shedlock |

**Comunicacion saliente**
| Destino | Cliente | Mappings |
| --- | --- | --- |
| auditoria-service | AuditoriaClient |  |
| auth-service | AuthVendedoresClient | /{tiendaId}/vendedores |
| catalogo-service | CatalogoProductosClient | /{id} |
| auth-service | ClienteClient | /{id} |
| delivery-service | DeliveryClient | /api/delivery/internal/ventas/{ventaId}/activar, /api/delivery/internal/ventas/{ventaId}/cancelar |
| inventario-service | InventarioClient | /tiendas/{tiendaId}/productos/{productoId}/stock, /descontar, /reservar, /liberar-reserva, /confirmar-reserva, /reponer |
| tienda-service | TiendaClient | /api/tiendas/{id}, /api/tiendas/{tiendaId}/terminales/{terminalId} |

**Comunicacion entrante via Feign**
| Origen | Cliente | Mappings |
| --- | --- | --- |
| delivery-service | VentaContextClient | /api/ventas/internal/{ventaId}/delivery-context, /api/ventas/internal/{ventaId}/entregada |

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## auditoria-service

**Responsabilidad principal:** Auditoria y trazabilidad.  
**Puerto DEV:** 8089.  
**Base de datos:** db_auditoria.  
**Flyway:** Si. **ddl-auto:** validate.

**Entidades y enums principales**
| Nombre | Tabla/Valores | Archivo |
| --- | --- | --- |
| EventoAuditoria | eventos_auditoria | services\auditoria-service\src\main\java\com\libwill\auditoria\entity\EventoAuditoria.java |
| ResultadoAuditoria | Enum: EXITOSO, FALLIDO, RECHAZADO | services\auditoria-service\src\main\java\com\libwill\auditoria\entity\ResultadoAuditoria.java |

**DTOs principales**
- `EventoAuditoriaFiltro`
- `EventoAuditoriaRequest`
- `EventoAuditoriaResponse`

**Controladores**
- `EventoAuditoriaController`

**Servicios**
- `EventoAuditoriaService`

**Repositorios**
- `EventoAuditoriaRepository`

**Endpoints principales**
| Metodo | Ruta | Controller |
| --- | --- | --- |
| POST | /api/auditoria/eventos | EventoAuditoriaController |
| GET | /api/auditoria/eventos | EventoAuditoriaController |
| GET | /api/auditoria/eventos/{id} | EventoAuditoriaController |

**Migraciones/tablas**
| Archivo | Tablas |
| --- | --- |
| services\auditoria-service\src\main\resources\db\migration\V1__create_auditoria_schema.sql | eventos_auditoria |

**Comunicacion saliente**
No se detectaron Feign clients salientes.

**Comunicacion entrante via Feign**
| Origen | Cliente | Mappings |
| --- | --- | --- |
| auth-service | AuditoriaClient |  |
| catalogo-service | AuditoriaClient |  |
| tienda-service | AuditoriaClient |  |
| inventario-service | AuditoriaClient |  |
| venta-service | AuditoriaClient |  |
| delivery-service | AuditoriaClient | /api/auditoria/eventos |

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.


## delivery-service

**Responsabilidad principal:** Delivery y repartidores.  
**Puerto DEV:** 8091.  
**Base de datos:** db_delivery.  
**Flyway:** Si. **ddl-auto:** validate.

**Entidades y enums principales**
| Nombre | Tabla/Valores | Archivo |
| --- | --- | --- |
| EstadoDelivery | Enum: PENDIENTE_CREACION, PENDIENTE_APROBACION_PAGO, BUSCANDO_REPARTIDOR, ASIGNADO, REPARTIDOR_EN_TIENDA, RECOGIDO, EN_CAMINO, ENTREGADO, CANCELADO, FALLIDO, EXPIRADO | services\delivery-service\src\main\java\com\libwill\delivery\entity\EstadoDelivery.java |
| EstadoSolicitudRepartidor | Enum: PENDIENTE, APROBADA, RECHAZADA | services\delivery-service\src\main\java\com\libwill\delivery\entity\EstadoSolicitudRepartidor.java |
| Repartidor | repartidores | services\delivery-service\src\main\java\com\libwill\delivery\entity\Repartidor.java |
| SolicitudDelivery | solicitudes_delivery | services\delivery-service\src\main\java\com\libwill\delivery\entity\SolicitudDelivery.java |
| SolicitudRepartidor | solicitudes_repartidor | services\delivery-service\src\main\java\com\libwill\delivery\entity\SolicitudRepartidor.java |
| TipoVehiculo | Enum: BICICLETA, MOTO, AUTO, CAMINANDO | services\delivery-service\src\main\java\com\libwill\delivery\entity\TipoVehiculo.java |

**DTOs principales**
- `AuditoriaEventoRequest`
- `CotizacionDeliveryResponse`
- `CotizarDeliveryRequest`
- `CrearSolicitudDeliveryRequest`
- `CrearSolicitudRepartidorRequest`
- `DeliveryResponse`
- `EntregaRepartidorResponse`
- `FallarDeliveryRequest`
- `RechazarSolicitudRequest`
- `RepartidorResponse`
- `SeguimientoDeliveryResponse`
- `SolicitudDisponibleResponse`
- `SolicitudRepartidorResponse`
- `TiendaDeliveryResponse`
- `UbicacionRequest`
- `UsuarioResponse`
- `VentaDeliveryContextResponse`

**Controladores**
- `AdminRepartidorController`
- `InternalDeliveryController`
- `RepartidorController`
- `RepartidorEntregaController`
- `SolicitudDeliveryController`

**Servicios**
- `AuditoriaService`
- `DeliveryExpirationScheduler`
- `DeliveryService`
- `RepartidorEntregaService`
- `SolicitudDeliveryService`
- `VentaEntregaIntegrationService`

**Repositorios**
- `RepartidorRepository`
- `SolicitudDeliveryRepository`
- `SolicitudRepartidorRepository`

**Endpoints principales**
| Metodo | Ruta | Controller |
| --- | --- | --- |
| GET | /api/delivery/admin/repartidores/solicitudes | AdminRepartidorController |
| PATCH | /api/delivery/admin/repartidores/solicitudes/{id}/aprobar | AdminRepartidorController |
| PATCH | /api/delivery/admin/repartidores/solicitudes/{id}/rechazar | AdminRepartidorController |
| PATCH | /api/delivery/internal/ventas/{ventaId}/activar | InternalDeliveryController |
| PATCH | /api/delivery/internal/ventas/{ventaId}/cancelar | InternalDeliveryController |
| POST | /api/delivery/repartidores/solicitudes | RepartidorController |
| GET | /api/delivery/repartidores/solicitudes/mia | RepartidorController |
| POST | /api/delivery/repartidor/disponible | RepartidorController |
| POST | /api/delivery/repartidor/no-disponible | RepartidorController |
| GET | /api/delivery/repartidor/perfil | RepartidorController |
| GET | /api/delivery/repartidor/solicitudes-disponibles | RepartidorEntregaController |
| POST | /api/delivery/solicitudes/{id}/aceptar | RepartidorEntregaController |
| GET | /api/delivery/repartidor/entrega-activa | RepartidorEntregaController |
| GET | /api/delivery/repartidor/mis-entregas | RepartidorEntregaController |
| PATCH | /api/delivery/solicitudes/{id}/en-tienda | RepartidorEntregaController |
| PATCH | /api/delivery/solicitudes/{id}/recogido | RepartidorEntregaController |
| PATCH | /api/delivery/solicitudes/{id}/en-camino | RepartidorEntregaController |
| PATCH | /api/delivery/solicitudes/{id}/entregado | RepartidorEntregaController |
| PATCH | /api/delivery/solicitudes/{id}/fallido | RepartidorEntregaController |
| POST | /api/delivery/repartidor/ubicacion | RepartidorEntregaController |
| GET | /api/delivery/ventas/{ventaId}/seguimiento | RepartidorEntregaController |
| POST | /api/delivery/ventas/{ventaId}/cotizar | SolicitudDeliveryController |
| POST | /api/delivery/ventas/{ventaId}/solicitar | SolicitudDeliveryController |
| GET | /api/delivery/ventas/{ventaId} | SolicitudDeliveryController |
| GET | /api/delivery/mis-deliveries | SolicitudDeliveryController |

**Migraciones/tablas**
| Archivo | Tablas |
| --- | --- |
| services\delivery-service\src\main\resources\db\migration\V1__create_delivery_schema.sql | solicitudes_repartidor, repartidores |
| services\delivery-service\src\main\resources\db\migration\V2__create_delivery_requests.sql | solicitudes_delivery |
| services\delivery-service\src\main\resources\db\migration\V3__add_delivery_completion.sql | Sin CREATE TABLE directo |

**Comunicacion saliente**
| Destino | Cliente | Mappings |
| --- | --- | --- |
| auditoria-service | AuditoriaClient | /api/auditoria/eventos |
| auth-service | AuthClient | /api/auth/internal/usuarios/{usuarioId}/roles/repartidor |
| tienda-service | TiendaClient | /api/tiendas/{tiendaId} |
| venta-service | VentaContextClient | /api/ventas/internal/{ventaId}/delivery-context, /api/ventas/internal/{ventaId}/entregada |

**Comunicacion entrante via Feign**
| Origen | Cliente | Mappings |
| --- | --- | --- |
| venta-service | DeliveryClient | /api/delivery/internal/ventas/{ventaId}/activar, /api/delivery/internal/ventas/{ventaId}/cancelar |

**Reglas de negocio importantes**
- Si es infraestructura, debe mantenerse liviano y no contener reglas de negocio.
- Si es servicio de dominio, las reglas estan principalmente en clases `service`.
- Las restricciones por rol/tienda/cliente estan en `SecurityConfig` y en `UsuarioAutenticado`/servicios de dominio cuando aplica.

**Riesgos o problemas encontrados**
- Revisar acoplamientos Feign salientes y fallos parciales.
- Verificar que los endpoints administrativos queden siempre protegidos por rol.
- Mantener migraciones Flyway alineadas con entidades JPA cuando `ddl-auto=validate`.

**Recomendaciones de mejora**
- Agregar pruebas de contrato entre Feign clients y controllers.
- Mantener observabilidad por endpoint y por dependencia remota.
- Para crecimiento empresarial, mover integraciones criticas a eventos cuando se habilite broker.

## Servicios no encontrados
- `pago-service`: No encontrado como microservicio separado. Implementado dentro de `venta-service`.
- `comprobante-service`: No encontrado como microservicio separado. Implementado dentro de `venta-service`.
- `orden-ms`, `pago-ms`, `producto`: Solo aparecen como configuraciones legadas en `infra/config-repo`; no se encontraron como servicios reales en `services`.

## Hallazgos clave
- Los dominios principales estan separados correctamente.
- Venta concentra pagos/comprobantes/outbox/compensaciones, lo que es aceptable para esta etapa pero debe vigilarse.
- Las configs legadas deben mantenerse documentadas para evitar confusion operativa.
