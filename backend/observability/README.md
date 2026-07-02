# observability

Stack compartido de observabilidad para la plataforma.

Incluye:

- Prometheus
- Loki
- Promtail
- Grafana

Este modulo no levanta Kafka ni microservicios. Solo observa servicios que ya estan disponibles.

## Archivos

- `docker-compose-dev.yml`: observabilidad para `dev`
- `docker-compose.yml`: observabilidad para `prod`
- `prometheus/prometheus-dev.yml`: targets dev por `host.docker.internal`
- `prometheus/prometheus.yml`: targets prod por nombres Docker en `ms-net`
- `grafana/provisioning`: datasources de Grafana

## Puertos

| Herramienta | DEV | PROD |
|---|---:|---:|
| Prometheus | 19090 | 29090 |
| Loki | 13100 | 23100 |
| Grafana | 13000 | 23000 |

Grafana usa:

```text
admin / admin
```

## Redes

En `dev`, observability usa una red propia:

```text
obs-dev-net
```

Los servicios dev suelen correr en el host con Maven, por eso Prometheus usa `host.docker.internal`.

En `prod`, observability usa la red externa:

```text
ms-net
```

Esa red la crea `infra`.

## Targets DEV

Prometheus dev scrapea los servicios LibWill activos:

- Config Server: `host.docker.internal:7071`
- Registry/Eureka: `host.docker.internal:7081`
- Gateway: `host.docker.internal:7091`
- Auth: `host.docker.internal:8041`
- Catalogo: `host.docker.internal:8081`
- Inventario: `host.docker.internal:8085`
- Venta: `host.docker.internal:8087`
- Tienda: `host.docker.internal:8083`
- Auditoria: `host.docker.internal:8089`

## Targets PROD

Prometheus prod usa la misma lista de jobs LibWill. En el entorno actual los targets se
mantienen por `host.docker.internal` hasta completar la normalizacion de compose PROD.

## Logs Centralizados

Promtail lee estas carpetas y envia los logs a Loki con etiqueta `service`:

- `infra/gateway/logs` -> `gateway`
- `services/auth-service/logs` -> `auth-service`
- `services/catalogo-service/logs` -> `catalogo-service`
- `services/inventario-service/logs` -> `inventario-service`
- `services/venta-service/logs` -> `venta-service`
- `services/tienda-service/logs` -> `tienda-service`
- `services/auditoria-service/logs` -> `auditoria-service`

## Levantar DEV

Puedes levantar observability antes o despues de Kafka y los microservicios. Si un target aun no existe, Prometheus lo marcara `DOWN` hasta que aparezca.

```powershell
cd C:\ms1\ProyectosMS2026\observability
docker compose -f docker-compose-dev.yml up -d
```

Accesos:

- Prometheus: `http://localhost:19090`
- Grafana: `http://localhost:13000`
- Loki: `http://localhost:13100`

## Levantar PROD

Primero debe existir `ms-net`, creada por `infra`:

```powershell
cd C:\ms1\ProyectosMS2026\infra
docker compose up -d
```

Luego Kafka y microservicios, si quieres ver sus metricas. Finalmente:

```powershell
cd C:\ms1\ProyectosMS2026\observability
docker compose up -d
```

Accesos:

- Prometheus: `http://localhost:29090`
- Grafana: `http://localhost:23000`
- Loki: `http://localhost:23100`

## Validaciones

En Prometheus, revisar:

```text
Status -> Targets
```

Para Kafka:

- dev: target `kafka-exporter-dev`
- prod: target `kafka-exporter`

Si aparece `UP`, Grafana ya puede consultar esas metricas desde Prometheus.

## Logs

```powershell
# dev
docker compose -f docker-compose-dev.yml logs -f prometheus
docker compose -f docker-compose-dev.yml logs -f grafana

# prod
docker compose logs -f prometheus
docker compose logs -f grafana
```

## Estado de avance

- [x] Prometheus dev/prod
- [x] Grafana dev/prod
- [x] Loki dev/prod
- [x] Promtail para logs centralizados
- [x] Scrape de los 9 modulos LibWill DEV
- [x] Datasource Grafana provisionado
- [ ] Dashboards versionados por servicio
- [ ] Alertas formales por ambiente
