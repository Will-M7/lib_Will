# Arquitectura general de LibWill / BookFlow

## Proposito

LibWill, tambien denominado BookFlow, es una plataforma para operar una tienda tipo
libreria/papeleria. El negocio no se limita a libros: contempla productos escolares,
articulos de oficina, papeleria, utiles, artefactos y productos relacionados.

El sistema evolucionara como una arquitectura de microservicios agrupados por dominio de
negocio. No se creara un microservicio por tabla. Cada servicio sera propietario de sus
reglas, datos y base de datos.

## Microservicios oficiales

- `config-server`: configuracion centralizada.
- `registry-server`: descubrimiento de servicios con Eureka.
- `gateway`: entrada principal, enrutamiento y seguridad.
- `auth-service`: autenticacion, usuarios internos, roles y clientes comerciales basicos.
- `catalogo-service`: productos, categorias, marcas y atributos comerciales.
- `inventario-service`: stock, reservas y movimientos por producto y tienda.
- `venta-service`: ventas presenciales, detalles, estados y comprobantes simples.
- `tienda-service`: sucursales, ubicaciones, terminales y estado operativo.
- `facturacion-service`: servicio futuro para facturacion electronica real.

`catalogo-service` es el nombre tecnico y funcional definitivo del dominio de Catalogo.
`tienda-service` ya existe como servicio inicial de tiendas, terminales POS y zonas de cobertura.

## Servicios descartados por ahora

- `cliente-service` separado: los clientes comerciales basicos se prepararan dentro de
  `auth-service`.
- `pedidos-online-service`: se incorporara cuando exista un canal de comercio electronico.
- `envios-service`: se incorporara cuando exista despacho y seguimiento.
- `reportes-service`: se separara solo cuando la carga analitica lo justifique.
- `pagos-service` separado: por ahora el metodo y estado de pago forman parte del flujo de
  venta.

## Tiendas offline y disponibilidad online

Se adopta una unica estrategia para evitar prometer stock que no esta sincronizado:

> Si una tienda esta OFFLINE, esa tienda no atiende ventas online y la web no debe prometer
> stock procedente de ella. La tienda vuelve a estar disponible para ventas online
> unicamente cuando recupera conectividad y completa su sincronizacion.

La aplicacion local de la tienda podra continuar con ventas presenciales segun la politica
operativa definida, pero su inventario no sera una fuente valida para el canal web mientras
permanezca offline o pendiente de sincronizacion.

## Propiedad de datos

Cada microservicio es propietario de su base de datos. No habra foreign keys reales entre
bases de datos de microservicios distintos.

Las relaciones entre dominios se representaran mediante referencias logicas por ID, por
ejemplo:

- Inventario conserva `productoId` y `tiendaId`.
- Ventas conserva `clienteId`, `tiendaId` y `productoId`.
- Una referencia logica se valida mediante API, eventos o procesos de reconciliacion.

Dentro de la base de datos de un mismo microservicio si se permiten foreign keys locales.
