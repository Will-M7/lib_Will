# Observabilidad

LibWill usa Prometheus, Grafana, Loki, Promtail y Actuator.

## URLs

- Prometheus: `http://localhost:19090`
- Grafana: `http://localhost:13000`
- Loki ready: `http://localhost:13100/ready`
- Eureka: `http://localhost:7081`
- Gateway: `http://localhost:7091`

## Prometheus

Prometheus recolecta metricas desde `/actuator/prometheus`.

Targets esperados en DEV:

- Gateway: `host.docker.internal:7091`
- Auth: `host.docker.internal:8041`
- Catalogo: `host.docker.internal:8081`
- Tienda: `host.docker.internal:8083`
- Inventario: `host.docker.internal:8085`
- Venta: `host.docker.internal:8087`

URL de verificacion:

```text
http://localhost:19090/targets
```

## Grafana

Grafana visualiza metricas y logs. Datasources provisionados:

- Prometheus: `http://prometheus:9090`
- Loki: `http://loki:3100`

Dashboards recomendados:

- Latencia HTTP por servicio.
- Tasa de errores 4xx/5xx.
- Estado de JVM.
- Uso de memoria y threads.
- Circuit Breaker por servicio.
- Logs por `traceId` o nombre de servicio.

## Loki y Promtail

Promtail lee logs y los envia a Loki. Loki permite buscar logs desde Grafana Explore.

Consulta sugerida en Grafana:

```logql
{job=~".*venta.*"}
```

## Actuator

Endpoints utiles:

- `/actuator/health`
- `/actuator/prometheus`
- `/actuator/metrics`
- `/actuator/circuitbreakers`
- `/actuator/circuitbreakerevents`

## Como generar trafico

1. Ejecutar login.
2. Listar productos y tiendas.
3. Crear ingreso de inventario.
4. Crear venta fisica.
5. Crear venta online.
6. Confirmar o expirar reserva.
7. Revisar Prometheus targets y Grafana Explore.

