# Avance Parte 8 - Observabilidad

## Componentes

- Prometheus: metricas Actuator.
- Grafana: visualizacion.
- Loki y Promtail: centralizacion de logs.

## Servicios monitoreados

| Servicio | Target DEV | Job Prometheus |
|---|---|---|
| gateway | `host.docker.internal:7091` | `libwill-gateway` |
| auth-service | `host.docker.internal:8041` | `libwill-auth-service` |
| catalogo-service | `host.docker.internal:8081` | `libwill-catalogo-service` |
| inventario-service | `host.docker.internal:8085` | `libwill-inventario-service` |
| venta-service | `host.docker.internal:8087` | `libwill-venta-service` |

Promtail identifica los logs de Catalogo con `job=catalogo-service` y
`service=catalogo-service`, leyendo `services/catalogo-service/logs`.

## Ejecucion

```powershell
cd D:\Aplicaciones_distribuidas\LibWill-Microservicios\observability
docker compose -f docker-compose-dev.yml up -d
```

URLs DEV:

- Prometheus: `http://localhost:19090`
- Targets: `http://localhost:19090/targets`
- Grafana: `http://localhost:13000`
- Loki: `http://localhost:13100/ready`

## Pendientes

- Configurar salida a archivo homogenea en todos los servicios.
- Crear dashboards para JVM, HTTP, errores y disponibilidad.
