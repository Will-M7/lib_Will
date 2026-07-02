# Avance Parte 3 - cliente-service

> Documento historico. `cliente-service` fue retirado en la Fase 3; los endpoints de
> clientes viven actualmente en `auth-service`.

## Responsabilidad

`cliente-service` gestiona clientes de la libreria LibWill. Maneja clientes naturales, clientes con DNI/RUC, consumidor final, busqueda por documento y validacion basica de documentos. No maneja ventas, comprobantes ni pagos.

## Entidad y enum

- `Cliente`: `id`, `tipoDocumento`, `numeroDocumento`, `nombres`, `apellidos`, `razonSocial`, `email`, `telefono`, `direccion`, `activo`.
- `TipoDocumento`: `DNI`, `RUC`, `CE`, `PASAPORTE`, `CONSUMIDOR_FINAL`.

## DTOs

- `ClienteRequest`
- `ClienteResponse`
- `ValidarDocumentoRequest`
- `ValidarDocumentoResponse`

## Endpoints

| Metodo | Ruta | Descripcion |
| --- | --- | --- |
| GET | `/api/clientes` | Lista clientes |
| GET | `/api/clientes/{id}` | Obtiene cliente por id |
| POST | `/api/clientes` | Crea cliente |
| PUT | `/api/clientes/{id}` | Actualiza cliente |
| DELETE | `/api/clientes/{id}` | Elimina cliente |
| GET | `/api/clientes/documento/{tipoDocumento}/{numeroDocumento}` | Busca por documento |
| POST | `/api/clientes/validar-documento` | Valida documento |

## Base de datos

- Motor DEV: MySQL 8.4
- Base DEV: `db_cliente`
- Puerto DEV: `3312:3306`
- Usuario DEV: `libwill`
- Password DEV: `libwill`

## Puertos

- DEV: `8083`
- PROD interno: `8084`

## Configuracion en config-repo

- `infra/config-repo/cliente-service-dev.yml`
- `infra/config-repo/cliente-service-prod.yml`

DEV usa MySQL en `localhost:3312`, `ddl-auto: update`, Swagger habilitado, Actuator con `health`, `info` y `prometheus`, y Eureka en `http://localhost:7081/eureka`.

PROD usa variables de entorno para la base de datos, puerto `8084`, Swagger deshabilitado y Eureka en `http://registry-server:7081/eureka`.

## Rutas del Gateway

- `/api/clientes/**` -> `lb://cliente-service`

## Seguridad temporal en DEV

En `gateway-dev.yml` se habilito `libwill.security.public-client-routes: true`. `SecurityConfig` permite temporalmente `/api/clientes/**` en DEV. En PROD queda `false` para proteger con JWT cuando se integre `auth-service`.

## Comandos de ejecucion DEV

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\config-server"
mvn spring-boot:run
```

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\registry-server"
mvn spring-boot:run
```

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\gateway"
mvn spring-boot:run
```

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\services\cliente-service"
docker compose -f docker-compose-dev.yml up -d
mvn spring-boot:run
```

## URLs probadas

- `http://localhost:7071/cliente-service/dev`: OK, HTTP 200.
- `http://localhost:7071/gateway/dev`: OK, HTTP 200.
- `http://localhost:7081`: OK, dashboard de Eureka con `CLIENTE-SERVICE`.
- `http://localhost:8083/actuator/health`: OK, `UP`, DB MySQL `UP`.
- `http://localhost:8083/swagger-ui/index.html`: OK, HTTP 200.
- `http://localhost:8083/api/clientes`: OK, HTTP 200.
- `http://localhost:7091/actuator/health`: OK, `UP`, discovery con `cliente-service`.
- `http://localhost:7091/api/clientes`: OK, HTTP 200.

## JSON usado en pruebas

### Cliente DNI

```json
{
  "tipoDocumento": "DNI",
  "numeroDocumento": "12345678",
  "nombres": "Juan Carlos",
  "apellidos": "Perez Ramos",
  "email": "juan.perez@example.com",
  "telefono": "987654321",
  "direccion": "Av. Los Libros 123",
  "activo": true
}
```

### Cliente RUC

```json
{
  "tipoDocumento": "RUC",
  "numeroDocumento": "20123456789",
  "razonSocial": "Libreria Cliente Demo SAC",
  "email": "contacto@clientedemo.com",
  "telefono": "999888777",
  "direccion": "Jr. Comercio 456",
  "activo": true
}
```

## Pruebas CRUD reales

- `POST /api/clientes` directo por `8083` con cliente DNI: OK, creado con `id: 1`.
- `POST /api/clientes` directo por `8083` con cliente RUC: OK, creado con `id: 2`.
- `GET /api/clientes`: OK, devolvio 2 clientes despues de crear DNI y RUC.
- `GET /api/clientes/1`: OK, devolvio `Juan Carlos`.
- `GET /api/clientes/documento/DNI/{numeroDocumento}`: OK, encontro el cliente DNI.
- `POST /api/clientes/validar-documento` con DNI: OK, `valido: true`.
- `POST /api/clientes/validar-documento` con RUC: OK, `valido: true`.
- `PUT /api/clientes/1`: OK, actualizo nombres a `Juan Carlos Actualizado`.
- `GET http://localhost:7091/api/clientes`: OK por Gateway, devolvio clientes sin JWT en DEV.
- `GET http://localhost:7091/api/clientes/1`: OK por Gateway, devolvio el cliente actualizado.
- `DELETE /api/clientes/2`: OK, HTTP 204.
- `GET /api/clientes`: OK, quedo 1 cliente despues del DELETE.

## Errores encontrados

- No hubo errores de codigo durante la validacion.
- MySQL DEV levanto correctamente con `mysql-cliente-dev` en `3312:3306` y estado `healthy`.
- `cliente-service`, `config-server`, `registry-server` y `gateway` compilaron correctamente con `mvn -q -DskipTests package`.

## Pendientes para Parte 4

- Crear el siguiente microservicio definido por el plan.
- Proteger `/api/clientes/**` con JWT y roles cuando exista `auth-service`.
- Agregar migraciones versionadas si el curso exige Flyway o Liquibase.
