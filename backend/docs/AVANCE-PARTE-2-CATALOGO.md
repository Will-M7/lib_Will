# Avance Parte 2 - catalogo-service

## Estado actual

`catalogo-service` administra productos y categorias. El dominio, contratos y persistencia
usan Producto; no existe una API alternativa basada en libros.

- Carpeta: `services/catalogo-service`
- Spring application name: `catalogo-service`
- Eureka: `CATALOGO-SERVICE`
- Artifact: `catalogo-service-0.0.1-SNAPSHOT.jar`
- Puerto DEV: `8081`
- Puerto PROD: `8082`

## API

- `/api/productos`
- `/api/productos/{id}`
- `/api/productos/sku/{sku}`
- `/api/categorias`
- `/api/categorias/{id}`

`TipoProducto.LIBRO` es una clasificacion valida para productos con datos bibliograficos.

## Persistencia

La base continua llamandose `db_catalogo_libros` para conservar la operacion y los datos.
Flyway mantiene su historial y Hibernate valida el esquema con `ddl-auto: validate`.

Las migraciones historicas no se renombran ni modifican porque sus checksums ya forman
parte del historial Flyway.

## Configuracion

- `infra/config-repo/catalogo-service-dev.yml`
- `infra/config-repo/catalogo-service-prod.yml`

Gateway enruta `/api/productos/**` y `/api/categorias/**` hacia
`lb://catalogo-service`.

## Ejecucion DEV

```powershell
cd D:\Aplicaciones_distribuidas\LibWill-Microservicios\services\catalogo-service
docker compose -f docker-compose-dev.yml up -d
mvn spring-boot:run
```

## Deuda interna menor

El paquete Java `com.libwill.catalogolibros` se conserva. No afecta el nombre del servicio,
Eureka, Gateway, Docker ni los contratos HTTP. Puede renombrarse después como una limpieza
puramente interna.
