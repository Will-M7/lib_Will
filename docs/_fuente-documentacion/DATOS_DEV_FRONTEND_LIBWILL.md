# DATOS DEV FRONTEND LIBWILL

Fecha: 2026-06-29

## Objetivo

Asegurar credenciales DEV limpias para validar el frontend runtime sin conflictos de roles, sin cambiar logica de negocio, seguridad ni frontend.

## Usuarios DEV limpios

### Cliente frontend

Credenciales:

- username: `cliente.front`
- password: `cliente123`

Garantias DEV:

- Usuario fijo: `usuarioId=10001`
- Roles exactos: `ROLE_CLIENTE`
- No tiene `ROLE_REPARTIDOR`
- Tiene ficha cliente asociada por `clientes.usuario_id=10001`
- Documento DEV: DNI `76543211`
- Correo: `cliente.front@libwill.dev`

Uso esperado:

- Checkout cliente puro.
- Venta online autenticada.
- Pago/voucher cliente.
- Seguimiento delivery desde rol cliente.

### Repartidor frontend

Credenciales:

- username: `repartidor.front`
- password: `repartidor123`

Garantias DEV:

- Usuario fijo: `usuarioId=10002`
- Roles exactos: `ROLE_REPARTIDOR`
- No tiene `ROLE_CLIENTE`
- Tiene perfil repartidor asociado en delivery por `repartidores.usuario_id=10002`
- Documento DEV: `76543212`
- Vehiculo: `MOTO`
- Placa: `FRT-001`
- Activo: `true`
- Disponible inicial: `false`

Uso esperado:

- Login repartidor sin conflicto con cliente.
- Perfil repartidor.
- Cambiar disponible/no disponible.
- Ver solicitudes disponibles.
- Aceptar entrega y cambiar estados cuando exista una solicitud disponible.

## Usuario legacy con roles mixtos

El usuario existente se mantiene por compatibilidad con pruebas anteriores:

- username: `cliente`
- password: `cliente123`

Observacion:

- Puede tener `ROLE_CLIENTE` y `ROLE_REPARTIDOR` en ambientes DEV ya usados.
- No debe usarse para checkout cliente puro.
- En validacion runtime anterior, el backend rechazo venta online con este usuario por regla de negocio: `Un repartidor no puede operar como comprador`.

## Cambios realizados

### auth-service

Archivo:

- `D:\Aplicaciones_distribuidas\LibWill-Microservicios\services\auth-service\src\main\java\com\libwill\auth\config\DataSeeder.java`

Cambios:

- Se agregaron IDs DEV fijos:
  - `CLIENTE_FRONT_USUARIO_ID = 10001`
  - `REPARTIDOR_FRONT_USUARIO_ID = 10002`
- Se agrego/aseguro usuario `cliente.front` con solo `ROLE_CLIENTE`.
- Se agrego/aseguro ficha cliente asociada a `cliente.front`.
- Se agrego/aseguro usuario `repartidor.front` con solo `ROLE_REPARTIDOR`.
- El seeder DEV actualiza roles exactos, datos basicos, password y estado enabled para estos usuarios frontend.
- No se modificaron reglas de negocio, filtros de seguridad, endpoints ni JWT.

### delivery-service

Archivo nuevo:

- `D:\Aplicaciones_distribuidas\LibWill-Microservicios\services\delivery-service\src\main\java\com\libwill\delivery\config\DataSeeder.java`

Cambios:

- Se agrego seeder DEV idempotente para `repartidor.front`.
- Crea o actualiza perfil de repartidor asociado a `usuarioId=10002`.
- No cambia servicios, controladores, guards ni reglas de transicion delivery.

### Postman DEV

Archivo actualizado:

- `D:\Aplicaciones_distribuidas\LibWill-Microservicios\docs\postman\libwill-dev.postman_environment.json`

Variables actualizadas/agregadas:

- `cliente_username=cliente.front`
- `cliente_password=cliente123`
- `cliente_front_username=cliente.front`
- `cliente_front_password=cliente123`
- `cliente_front_usuario_id=10001`
- `repartidor_username=repartidor.front`
- `repartidor_password=repartidor123`
- `repartidor_front_username=repartidor.front`
- `repartidor_front_password=repartidor123`
- `repartidor_front_usuario_id=10002`
- `cliente_legacy_username=cliente`
- `cliente_legacy_password=cliente123`

## Validacion ejecutada

### auth-service

Comando:

```powershell
mvn -q test
```

Resultado:

- OK.
- Compila y ejecuta tests.
- Advertencia esperada: config-server no disponible en test, configuracion opcional.

### delivery-service

Comando:

```powershell
mvn -q test
```

Resultado:

- OK.
- Compila y ejecuta tests.
- Advertencia esperada: config-server no disponible en test, configuracion opcional.

## Incidencias durante el ajuste

- Al crear archivos Java desde PowerShell aparecio BOM UTF-8 (`\ufeff`) y Maven fallo compilacion.
- Se corrigio reescribiendo `DataSeeder.java` de auth y delivery en UTF-8 sin BOM.
- Luego ambos servicios pasaron `mvn -q test`.

## Como validar en runtime DEV

Al levantar backend con perfil `dev`, los seeders aseguran los datos. Validaciones recomendadas:

1. Login cliente frontend:

```http
POST http://localhost:7091/api/auth/login
{
  "username": "cliente.front",
  "password": "cliente123"
}
```

Resultado esperado:

- `roles`: `["ROLE_CLIENTE"]`
- `clienteId`: valor no nulo

2. Login repartidor frontend:

```http
POST http://localhost:7091/api/auth/login
{
  "username": "repartidor.front",
  "password": "repartidor123"
}
```

Resultado esperado:

- `roles`: `["ROLE_REPARTIDOR"]`
- Sin `ROLE_CLIENTE`

3. Perfil repartidor:

```http
GET http://localhost:7091/api/delivery/repartidor/perfil
Authorization: Bearer <token repartidor.front>
```

Resultado esperado:

- 200 OK
- `usuarioId=10002`
- `activo=true`

## Estado final

DATOS DEV FRONTEND LIBWILL APTOS.

Los usuarios limpios quedan definidos en seeders DEV y en Postman. El usuario legacy `cliente/cliente123` se conserva, pero queda documentado como no apto para checkout cliente puro por roles mixtos.