# Circuit Breaker

Circuit Breaker es un patron de tolerancia a fallos. Evita que un servicio siga llamando de forma insistente a otro servicio que esta fallando, y permite responder con errores controlados.

## Por que se usa

En LibWill, `venta-service` depende de Auth, Catalogo, Tienda e Inventario. Si Inventario esta caido, una venta no debe fallar con un error tecnico ilegible; debe responder de forma controlada.

## Donde se usa

Principalmente en `venta-service`, dentro de la fachada de servicios externos:

- Catalogo: validar producto.
- Auth: validar cliente.
- Tienda: validar tienda.
- Inventario: consultar, descontar, reservar, liberar, confirmar reserva y reponer stock.

Tambien aplica conceptualmente en `inventario-service`, que depende de Catalogo y Tienda para validar productos y tiendas.

## Ejemplo: venta-service llamando a inventario-service

Si se intenta crear una venta fisica y `inventario-service` no responde:

1. Venta intenta consultar/descontar stock.
2. Circuit Breaker detecta fallo.
3. Se ejecuta fallback.
4. La respuesta indica que no se pudo validar o descontar stock.
5. La venta no debe guardarse como confirmada.

## Como probar

1. Levantar todos los servicios.
2. Verificar que crear venta funciona.
3. Apagar `inventario-service`.
4. Intentar crear venta fisica.
5. Observar respuesta controlada.
6. Revisar:
   - Postman: mensaje de error funcional.
   - Actuator: `/actuator/circuitbreakers`.
   - Prometheus: metricas de errores.
   - Grafana: aumento de errores/logs.
7. Volver a levantar `inventario-service`.
8. Reintentar venta.

## Resultado esperado

El sistema no debe colapsar completo por la caida de un servicio dependiente. Debe aislar el fallo, informar adecuadamente y recuperarse cuando el servicio vuelva.

