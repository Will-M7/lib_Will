# Observabilidad

La observabilidad esta en `backend/observability`.

## Componentes

- Prometheus: scrape de metricas Actuator.
- Grafana: visualizacion de metricas y logs.
- Loki: almacenamiento/consulta de logs.
- Promtail: recoleccion de logs de servicios.

## Puertos

- Grafana: `23000`.
- Prometheus: `29090`.
- Loki: `23100`.

## Levantar

Primero debe existir la red `ms-net`, creada por la infraestructura principal.

```powershell
cd backend/observability
docker compose up -d
```

## Metricas

Los servicios exponen:

```text
/actuator/health
/actuator/prometheus
```

Metricas importantes:

- disponibilidad de servicios;
- latencia HTTP;
- errores 4xx/5xx;
- uso de JVM;
- metricas de circuit breaker en inventario y venta;
- eventos operativos de ventas, pagos, reservas, compensaciones y outbox.

## Notas

El archivo `prometheus.yml` referencia algunos puertos productivos/alternos y `prometheus-dev.yml` replica la configuracion disponible. Antes de una demo, validar que los targets coincidan con los puertos realmente levantados.
