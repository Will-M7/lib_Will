# Endpoints y guia Postman

Base Gateway DEV:

```text
http://localhost:7091
```

Headers comunes para rutas protegidas:

```http
Authorization: Bearer {{token}}
Content-Type: application/json
```

## Auth

### Login

```http
POST /api/auth/login
```

```json
{
  "username": "admin",
  "password": "admin123"
}
```

Respuesta esperada: token JWT y datos del usuario.

### Usuario autenticado

```http
GET /api/auth/me
```

Respuesta esperada: usuario autenticado segun JWT.

### Crear cliente

```http
POST /api/clientes
```

```json
{
  "tipoDocumento": "DNI",
  "numeroDocumento": "12345678",
  "nombres": "Ana",
  "apellidos": "Perez",
  "direccion": "Av. Principal 123",
  "correo": "ana@example.com",
  "telefono": "999999999"
}
```

### Listar clientes

```http
GET /api/clientes
```

## Catalogo

### Listar productos

```http
GET /api/productos
```

### Crear producto

```http
POST /api/productos
```

```json
{
  "nombre": "Cuaderno A4 cuadriculado",
  "descripcion": "Cuaderno escolar de 100 hojas",
  "sku": "CUAD-A4-100",
  "codigoBarras": "7750000000011",
  "presentacion": "Unidad",
  "categoriaId": 1,
  "precioMinorista": 10.00,
  "precioMayorista": 8.50,
  "precioCosto": 6.00,
  "precioSinIgv": 8.47,
  "precioMayoristaSinIgv": 7.20,
  "unidadMedidaSunat": "NIU",
  "tipoAfectacionIgv": "10",
  "imagenUrl": "https://example.com/cuaderno.jpg",
  "tipoProducto": "ESCOLAR",
  "visibleWeb": true,
  "activo": true
}
```

### Consultar producto

```http
GET /api/productos/2
GET /api/productos/sku/CUAD-A4-100
```

### Listar categorias

```http
GET /api/categorias
```

## Tiendas

### Crear tienda

```http
POST /api/tiendas
```

```json
{
  "codigo": "TDA-001",
  "nombre": "LibWill Central",
  "direccion": "Av. Central 100",
  "ubigeo": "150101",
  "departamento": "Lima",
  "provincia": "Lima",
  "distrito": "Lima",
  "latitud": -12.0464,
  "longitud": -77.0428,
  "telefono": "014445555",
  "correo": "central@libwill.com",
  "estado": "ACTIVA",
  "atiendeOnline": true,
  "permiteVentaOffline": true
}
```

### Listar tiendas

```http
GET /api/tiendas
```

### Crear terminal POS

```http
POST /api/tiendas/1/terminales
```

```json
{
  "codigo": "POS-001",
  "nombre": "Caja principal",
  "activo": true
}
```

### Crear zona

```http
POST /api/tiendas/1/zonas
```

```json
{
  "departamento": "Lima",
  "provincia": "Lima",
  "distrito": "Lima",
  "costoEnvio": 8.00,
  "tiempoEstimadoMin": 60,
  "activo": true
}
```

## Inventario

### Consultar stock

```http
GET /api/inventario/tiendas/1/productos/2/stock
```

### Reporte stock bajo

```http
GET /api/reportes/inventario/stock-bajo
```

### Reporte movimientos

```http
GET /api/reportes/inventario/movimientos/resumen?tiendaId=1&productoId=101&fechaDesde=2026-01-01&fechaHasta=2026-12-31
```

### Ingresar stock

```http
POST /api/inventario/tiendas/1/productos/2/ingresos
```

```json
{
  "cantidad": 20,
  "motivo": "Ingreso inicial",
  "referencia": "COMPRA-001",
  "stockMinimo": 5
}
```

## Reportes Paso H

```http
GET /api/reportes/ventas/resumen?fechaDesde=2026-01-01&fechaHasta=2026-12-31&tiendaId=1
GET /api/reportes/ventas/por-tienda
GET /api/reportes/ventas/por-canal?tiendaId=1
GET /api/reportes/pagos/resumen
GET /api/reportes/comprobantes/resumen
```

`ROLE_ADMIN` ve todo. `ROLE_ADMIN_TIENDA` y `ROLE_VENDEDOR` ven solo sus `tiendaIds`. `ROLE_CLIENTE` no consulta reportes administrativos.

## Postman final

La coleccion `docs/postman/libwill-e2e.postman_collection.json` cubre auth, catalogo, tienda, inventario, venta fisica, venta online, seguridad, auditoria, pagos con voucher, comprobantes, reportes, health y casos negativos principales.

### Descontar stock

```http
POST /api/inventario/descontar
```

```json
{
  "operacionId": "11111111-1111-1111-1111-111111111111",
  "lineaId": "L1",
  "productoId": 2,
  "tiendaId": 1,
  "cantidad": 1,
  "motivo": "Venta fisica",
  "referencia": "VENTA-001"
}
```

### Reservar stock

```http
POST /api/inventario/reservar
```

Usa el mismo formato de descuento, con motivo `Reserva online`.

### Confirmar reserva

```http
POST /api/inventario/confirmar-reserva
```

```json
{
  "operacionId": "22222222-2222-2222-2222-222222222222",
  "operacionOrigenId": "11111111-1111-1111-1111-111111111111",
  "lineaId": "L1",
  "productoId": 2,
  "tiendaId": 1,
  "cantidad": 1,
  "motivo": "Pago confirmado",
  "referencia": "VENTA-001"
}
```

### Liberar reserva

```http
POST /api/inventario/liberar-reserva
```

### Reponer stock

```http
POST /api/inventario/reponer
```

```json
{
  "operacionId": "33333333-3333-3333-3333-333333333333",
  "operacionOrigenId": "11111111-1111-1111-1111-111111111111",
  "lineaId": "L1",
  "productoId": 2,
  "tiendaId": 1,
  "cantidad": 1,
  "motivo": "Anulacion de venta",
  "referencia": "VENTA-001"
}
```

### Listar movimientos

```http
GET /api/inventario/movimientos
GET /api/inventario/tiendas/1/productos/2/movimientos
```

## Ventas

### Crear venta fisica

```http
POST /api/ventas
```

```json
{
  "operacionId": "VENTA-FISICA-000000000000000001",
  "canalVenta": "FISICA",
  "tiendaId": 1,
  "terminalId": 1,
  "metodoPago": "EFECTIVO",
  "items": [
    { "lineaId": "L1", "productoId": 2, "cantidad": 1 },
    { "lineaId": "L2", "productoId": 2, "cantidad": 1 }
  ]
}
```

Respuesta esperada: venta `CONFIRMADA/PAGADO`.

### Crear venta online

```http
POST /api/ventas
```

```json
{
  "operacionId": "VENTA-ONLINE-000000000000000001",
  "canalVenta": "ONLINE",
  "tiendaId": 1,
  "metodoPago": "TARJETA",
  "items": [
    { "lineaId": "L1", "productoId": 2, "cantidad": 1 }
  ]
}
```

Respuesta esperada: venta `PENDIENTE_PAGO/PENDIENTE` con `fechaExpiracionReserva`.

### Confirmar pago online

```http
PATCH /api/ventas/{id}/confirmar-pago
```

Respuesta esperada: venta `CONFIRMADA/PAGADO`.

### Expirar reserva

```http
PATCH /api/ventas/{id}/expirar-reserva
POST /api/ventas/expirar-reservas-vencidas
```

Respuesta esperada: venta `EXPIRADA/EXPIRADO` o resumen de lote.

### Anular venta

```http
PATCH /api/ventas/{id}/anular
```

Si estaba confirmada, repone stock. Si estaba pendiente de pago, libera reserva.

### Listar y detalle

```http
GET /api/ventas
GET /api/ventas/{id}
GET /api/ventas/{id}/detalle
```
