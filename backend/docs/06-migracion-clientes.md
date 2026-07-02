# Migracion y retiro de Cliente Service

## Objetivo

Mover la propiedad de clientes comerciales desde `cliente-service` hacia el modulo de
clientes de `auth-service`, conservando IDs y el contrato usado por Ventas.

La migracion operativa se completo en la Fase 3. `cliente-service` fue retirado y
`auth-service` es el unico propietario activo de clientes comerciales.

## Contrato comparado

| Operacion | Cliente Service anterior | Auth Service |
|---|---|---|
| Listar | `GET /api/clientes` | Compatible |
| Obtener por ID | `GET /api/clientes/{id}` | Compatible |
| Buscar documento | `GET /api/clientes/documento/{tipo}/{numero}` | Compatible |
| Crear | `POST /api/clientes` | Compatible |
| Actualizar | `PUT /api/clientes/{id}` | Compatible |
| Eliminar/desactivar | `DELETE /api/clientes/{id}` | `PATCH /api/clientes/{id}/desactivar` |
| Validar documento | `POST /api/clientes/validar-documento` | Conservado por compatibilidad |

El response de Auth conserva `id`, `tipoDocumento`, `numeroDocumento`, `nombres`,
`apellidos`, `razonSocial`, `email`, `telefono`, `direccion` y `activo`. Tambien incorpora
`nombreComercial`, `correo`, `createdAt` y `updatedAt`.

El request acepta temporalmente tanto `email` como `correo`. Internamente se persiste
`correo`.

## Seguridad

- Las rutas `/api/clientes/**` requieren JWT.
- Lectura y escritura requieren `ROLE_ADMIN`, `ROLE_VENDEDOR` o `ROLE_ADMIN_TIENDA`.
- Desactivar requiere `ROLE_ADMIN` o `ROLE_ADMIN_TIENDA`.
- Venta Service reenvia el header `Authorization` a Auth mediante Feign.

## Flyway y preparacion de esquema

Auth y Ventas integran Flyway en el arranque:

- Docker levanta los contenedores y las bases MySQL.
- Flyway aplica las migraciones versionadas del microservicio.
- Hibernate se inicia despues y valida el esquema con `ddl-auto: validate`.
- Hibernate no crea ni modifica tablas en DEV o PROD.

Migraciones de Auth:

```text
services/auth-service/src/main/resources/db/migration/
  V1__create_auth_schema.sql
  V2__create_clientes_table.sql
```

Migraciones de Ventas:

```text
services/venta-service/src/main/resources/db/migration/
  V1__create_venta_schema.sql
  V2__allow_null_cliente_id.sql
```

Los scripts bajo `infra/db/migrations` se conservan como referencia operativa y para
ejecuciones manuales. Las copias empaquetadas dentro de cada servicio son la fuente que
Flyway ejecuta automaticamente.

### Adopcion de bases existentes

Se configura:

```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
    baseline-version: 1
    validate-on-migrate: true
  jpa:
    hibernate:
      ddl-auto: validate
```

`baseline-on-migrate` se necesita cuando una base ya contiene tablas creadas previamente por
Hibernate y todavia no tiene `flyway_schema_history`. En ese caso Flyway registra una linea
base en version 1 y aplica las migraciones posteriores, como V2.

En una base completamente vacia no se crea una linea base: Flyway ejecuta V1 y luego V2.

Esta opcion esta activa en DEV y PROD para permitir la transicion de las bases existentes.
Debe retirarse cuando todos los ambientes tengan `flyway_schema_history`, porque mantenerla
indefinidamente puede ocultar que una aplicacion apunto por error a una base no administrada.

Antes del primer arranque con Flyway se debe respaldar la base y confirmar que el esquema
existente corresponde al microservicio correcto.

## Migracion conservando IDs

Si `db_cliente` y `db_auth` estan en la misma instancia MySQL y el usuario tiene permisos
sobre ambos esquemas:

```powershell
mysql -h <host> -u <usuario> -p `
  < infra/db/migrations/auth/V3__migrate_clientes_from_db_cliente.sql
```

El script V3 no se empaqueta dentro de Auth ni se ejecuta automaticamente. Requiere acceso
simultaneo a `db_cliente` y `db_auth`, algo que no esta garantizado cuando cada base usa un
contenedor, host o credencial diferente.

El script copia `email` hacia `correo`, conserva `id` y puede repetirse: omite los IDs ya
migrados. Si encuentra el mismo documento asociado a un ID distinto, la restriccion unica
detiene la ejecucion para que el conflicto se resuelva manualmente.

En DEV las bases actuales suelen ejecutarse en contenedores y puertos diferentes. En ese
caso:

1. Exportar `db_cliente.clientes` a CSV o SQL.
2. Transformar `email` a `correo`.
3. Completar `nombre_comercial` con `NULL`.
4. Completar `created_at` y `updated_at` con la fecha de migracion.
5. Importar en `db_auth.clientes` incluyendo explícitamente la columna `id`.
6. Verificar que el siguiente `AUTO_INCREMENT` sea mayor que el ID maximo.

## Verificacion antes del corte

Ejecutar en ambas bases:

```sql
SELECT COUNT(*) FROM clientes;
SELECT MIN(id), MAX(id) FROM clientes;
SELECT tipo_documento, numero_documento, COUNT(*)
FROM clientes
GROUP BY tipo_documento, numero_documento
HAVING COUNT(*) > 1;
```

Comparar una muestra:

```sql
SELECT id, tipo_documento, numero_documento, nombres, razon_social, activo
FROM clientes
ORDER BY id
LIMIT 20;
```

## Corte de trafico completado

La configuracion de Gateway cambia `/api/clientes/**` a `lb://auth-service`. Venta Service
tambien resuelve clientes mediante `auth-service`.

El codigo y la configuracion de `cliente-service` ya no forman parte del proyecto. Un
rollback requiere:

1. Restaurar una version anterior del servicio desde el control de versiones.
2. Reconciliar hacia `db_cliente` los clientes creados o modificados en `db_auth` despues
   del corte.
3. Restaurar las rutas de Gateway y el FeignClient solo despues de validar esa
   reconciliacion.

No se debe apuntar trafico a la base legacy sin reconciliarla: perderia clientes creados
despues del corte.

## Estado del retiro

- Gateway expone `/api/clientes/**` mediante `auth-service`.
- Venta Service usa `auth-service` y permite ventas sin cliente.
- Los IDs legacy se conservan al migrar.
- Config Server, Prometheus, Promtail y Compose ya no incluyen `cliente-service`.
- El volumen `libwill-cliente-dev_mysql_cliente_dev_data` se conserva como respaldo
  temporal y no fue eliminado. El contenedor `mysql-cliente-dev` queda detenido para
  impedir escrituras accidentales.

## Respaldo y eliminacion posterior de la base legacy

Antes de eliminar el volumen, generar y verificar un respaldo:

```powershell
docker start mysql-cliente-dev
docker exec mysql-cliente-dev mysqldump -ulibwill -plibwill db_cliente > db_cliente_backup.sql
docker stop mysql-cliente-dev
```

La eliminacion del contenedor o volumen legacy no forma parte de la Fase 3. Debe hacerse
en una ventana posterior, despues de validar el respaldo y confirmar que no existen
escrituras nuevas en `db_cliente`.
