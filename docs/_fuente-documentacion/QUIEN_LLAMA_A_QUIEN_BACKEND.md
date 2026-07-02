# Quien llama a quien backend

## Mapa de comunicacion detectado
| Origen | Destino | Cliente | Endpoint/Mapping detectado | Archivo |
| --- | --- | --- | --- | --- |
| auth-service | auditoria-service | AuditoriaClient |  | services\auth-service\src\main\java\com\libwill\auth\client\AuditoriaClient.java |
| catalogo-service | auditoria-service | AuditoriaClient |  | services\catalogo-service\src\main\java\com\libwill\catalogo\client\AuditoriaClient.java |
| tienda-service | auditoria-service | AuditoriaClient |  | services\tienda-service\src\main\java\com\libwill\tienda\client\AuditoriaClient.java |
| inventario-service | auditoria-service | AuditoriaClient |  | services\inventario-service\src\main\java\com\libwill\inventario\client\AuditoriaClient.java |
| inventario-service | catalogo-service | CatalogoProductosClient | /{id} | services\inventario-service\src\main\java\com\libwill\inventario\client\CatalogoProductosClient.java |
| inventario-service | tienda-service | TiendaClient | /api/tiendas/{id} | services\inventario-service\src\main\java\com\libwill\inventario\client\TiendaClient.java |
| venta-service | auditoria-service | AuditoriaClient |  | services\venta-service\src\main\java\com\libwill\ventas\client\AuditoriaClient.java |
| venta-service | auth-service | AuthVendedoresClient | /{tiendaId}/vendedores | services\venta-service\src\main\java\com\libwill\ventas\client\AuthVendedoresClient.java |
| venta-service | catalogo-service | CatalogoProductosClient | /{id} | services\venta-service\src\main\java\com\libwill\ventas\client\CatalogoProductosClient.java |
| venta-service | auth-service | ClienteClient | /{id} | services\venta-service\src\main\java\com\libwill\ventas\client\ClienteClient.java |
| venta-service | delivery-service | DeliveryClient | /api/delivery/internal/ventas/{ventaId}/activar, /api/delivery/internal/ventas/{ventaId}/cancelar | services\venta-service\src\main\java\com\libwill\ventas\client\DeliveryClient.java |
| venta-service | inventario-service | InventarioClient | /tiendas/{tiendaId}/productos/{productoId}/stock, /descontar, /reservar, /liberar-reserva, /confirmar-reserva, /reponer | services\venta-service\src\main\java\com\libwill\ventas\client\InventarioClient.java |
| venta-service | tienda-service | TiendaClient | /api/tiendas/{id}, /api/tiendas/{tiendaId}/terminales/{terminalId} | services\venta-service\src\main\java\com\libwill\ventas\client\TiendaClient.java |
| delivery-service | auditoria-service | AuditoriaClient | /api/auditoria/eventos | services\delivery-service\src\main\java\com\libwill\delivery\client\AuditoriaClient.java |
| delivery-service | auth-service | AuthClient | /api/auth/internal/usuarios/{usuarioId}/roles/repartidor | services\delivery-service\src\main\java\com\libwill\delivery\client\AuthClient.java |
| delivery-service | tienda-service | TiendaClient | /api/tiendas/{tiendaId} | services\delivery-service\src\main\java\com\libwill\delivery\client\TiendaClient.java |
| delivery-service | venta-service | VentaContextClient | /api/ventas/internal/{ventaId}/delivery-context, /api/ventas/internal/{ventaId}/entregada | services\delivery-service\src\main\java\com\libwill\delivery\client\VentaContextClient.java |

## Servicio origen | destino | motivo | riesgo
| Servicio origen | Servicio destino | Metodo | Motivo | Riesgo | Observacion |
| --- | --- | --- | --- | --- | --- |
| auth-service | auditoria-service | Feign |  | Medio | services\auth-service\src\main\java\com\libwill\auth\client\AuditoriaClient.java |
| catalogo-service | auditoria-service | Feign |  | Medio | services\catalogo-service\src\main\java\com\libwill\catalogo\client\AuditoriaClient.java |
| tienda-service | auditoria-service | Feign |  | Medio | services\tienda-service\src\main\java\com\libwill\tienda\client\AuditoriaClient.java |
| inventario-service | auditoria-service | Feign |  | Medio | services\inventario-service\src\main\java\com\libwill\inventario\client\AuditoriaClient.java |
| inventario-service | catalogo-service | Feign | /{id} | Medio | services\inventario-service\src\main\java\com\libwill\inventario\client\CatalogoProductosClient.java |
| inventario-service | tienda-service | Feign | /api/tiendas/{id} | Medio | services\inventario-service\src\main\java\com\libwill\inventario\client\TiendaClient.java |
| venta-service | auditoria-service | Feign |  | Medio | services\venta-service\src\main\java\com\libwill\ventas\client\AuditoriaClient.java |
| venta-service | auth-service | Feign | /{tiendaId}/vendedores | Alto | services\venta-service\src\main\java\com\libwill\ventas\client\AuthVendedoresClient.java |
| venta-service | catalogo-service | Feign | /{id} | Medio | services\venta-service\src\main\java\com\libwill\ventas\client\CatalogoProductosClient.java |
| venta-service | auth-service | Feign | /{id} | Alto | services\venta-service\src\main\java\com\libwill\ventas\client\ClienteClient.java |
| venta-service | delivery-service | Feign | /api/delivery/internal/ventas/{ventaId}/activar, /api/delivery/internal/ventas/{ventaId}/cancelar | Alto | services\venta-service\src\main\java\com\libwill\ventas\client\DeliveryClient.java |
| venta-service | inventario-service | Feign | /tiendas/{tiendaId}/productos/{productoId}/stock, /descontar, /reservar, /liberar-reserva, /confirmar-reserva, /reponer | Alto | services\venta-service\src\main\java\com\libwill\ventas\client\InventarioClient.java |
| venta-service | tienda-service | Feign | /api/tiendas/{id}, /api/tiendas/{tiendaId}/terminales/{terminalId} | Medio | services\venta-service\src\main\java\com\libwill\ventas\client\TiendaClient.java |
| delivery-service | auditoria-service | Feign | /api/auditoria/eventos | Medio | services\delivery-service\src\main\java\com\libwill\delivery\client\AuditoriaClient.java |
| delivery-service | auth-service | Feign | /api/auth/internal/usuarios/{usuarioId}/roles/repartidor | Medio | services\delivery-service\src\main\java\com\libwill\delivery\client\AuthClient.java |
| delivery-service | tienda-service | Feign | /api/tiendas/{tiendaId} | Medio | services\delivery-service\src\main\java\com\libwill\delivery\client\TiendaClient.java |
| delivery-service | venta-service | Feign | /api/ventas/internal/{ventaId}/delivery-context, /api/ventas/internal/{ventaId}/entregada | Medio | services\delivery-service\src\main\java\com\libwill\delivery\client\VentaContextClient.java |

## Orquestador por flujo
- Login: `auth-service`.
- Catalogo: `catalogo-service`.
- Venta fisica: `venta-service`.
- Venta online: `venta-service`.
- Inventario/reserva: `inventario-service`, orquestado por `venta-service`.
- Pago/comprobante: `venta-service`.
- Delivery: `delivery-service`, activado/cancelado por `venta-service`.
- Auditoria: cada servicio emite; `auditoria-service` persiste.

## Servicios core
- `auth-service`, `catalogo-service`, `tienda-service`, `inventario-service`, `venta-service`, `delivery-service`.

## Servicios de soporte
- `auditoria-service`, observabilidad.

## Servicios de infraestructura
- `config-server`, `registry-server`, `gateway`.

## Acoplamiento
- `venta-service` esta altamente acoplado por Feign a casi todos los dominios.
- `delivery-service` depende de `venta-service`, `auth-service` y `tienda-service`.
- `auditoria-service` es receptor transversal.

## Servicios que deberian publicar eventos a futuro
- `venta-service`: venta creada/confirmada, pago aprobado, comprobante generado, compensacion.
- `inventario-service`: reserva creada/confirmada/liberada, stock bajo.
- `delivery-service`: delivery activado/asignado/entregado/fallido.
- `auth-service`: usuario creado, rol repartidor asignado.

## Hallazgos clave
- El mapa de Feign muestra que `venta-service` es el punto de mayor riesgo de cascada.
- Outbox debe evolucionar a publicacion real para desacoplar pagos, comprobantes, auditoria y delivery.
