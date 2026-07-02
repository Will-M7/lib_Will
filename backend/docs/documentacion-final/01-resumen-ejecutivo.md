# Resumen ejecutivo

LibWill es un sistema backend distribuido para una tienda tipo libreria/papeleria. El negocio no se limita a libros: administra productos escolares, oficina, papeleria, libros, artefactos y productos relacionados.

El sistema resuelve la gestion de autenticacion, clientes, catalogo de productos, tiendas, inventario por tienda y ventas fisicas u online. Tambien incorpora observabilidad, descubrimiento de servicios, configuracion centralizada, migraciones de base de datos e idempotencia para evitar operaciones duplicadas.

## Problema que resuelve

Una libreria/papeleria con varias tiendas necesita:

- vender productos en POS y canal online;
- controlar stock por tienda;
- evitar prometer stock online desde tiendas offline;
- manejar clientes sin obligar a que todos tengan usuario de login;
- separar productos, inventario, ventas y tiendas como dominios distintos;
- observar el comportamiento del sistema y detectar fallos.

## Por que microservicios

Se eligio una arquitectura de microservicios por dominio para separar responsabilidades y permitir evolucion independiente. Antes, un enfoque monolitico o por tablas hubiera mezclado usuarios, clientes, productos, stock y ventas en un solo bloque dificil de mantener.

La arquitectura final evita microservicios por tabla. Cada servicio representa una capacidad de negocio:

- Auth y clientes.
- Catalogo de productos.
- Tiendas y terminales.
- Inventario por tienda.
- Ventas fisicas y online.

## Funcionalidades principales

- Autenticacion JWT.
- Registro y login de usuarios.
- Clientes comerciales dentro de `auth-service`.
- Catalogo oficial de productos en `/api/productos`.
- Tiendas, terminales POS y zonas de cobertura.
- Stock por `productoId + tiendaId`.
- Ventas fisicas con descuento inmediato.
- Ventas online con reserva por 1 hora.
- Confirmacion manual de pago online.
- Expiracion manual y automatica de reservas vencidas.
- Anulacion de ventas confirmadas con reposicion de stock.
- Idempotencia por `operacionId` y por linea de venta.
- Observabilidad con Prometheus, Grafana, Loki y Promtail.

## Beneficios obtenidos

- Escalabilidad: cada servicio puede crecer segun su carga.
- Separacion de responsabilidades: cada dominio tiene datos y reglas propias.
- Tolerancia a fallos: Feign y Circuit Breaker permiten errores controlados.
- Observabilidad: metricas, logs y trazas basicas facilitan diagnostico.
- Multitienda: inventario y ventas ya trabajan con `tiendaId`.
- Evolucion futura: pagos reales, facturacion electronica y eventos pueden agregarse sin rehacer todo.
