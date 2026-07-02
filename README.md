# LibWill

LibWill es un sistema de libreria y papeleria multitienda construido con microservicios. Cubre venta fisica/POS, venta online, catalogo de productos, categorias, tiendas, inventario por tienda, reservas y confirmacion de stock, pagos DEV con voucher, comprobantes internos, auditoria, seguridad JWT por roles y observabilidad con Prometheus, Grafana, Loki y Promtail.

El repositorio esta organizado como monorepo para exposicion, evaluacion universitaria y desarrollo futuro, separando backend, frontend y documentacion tecnica.

## Stack

- Backend: Java 17, Spring Boot, Spring Cloud, Maven, JPA/Hibernate, OpenFeign, Eureka, Gateway, Config Server, Actuator, Prometheus.
- Frontend: Angular 21, TypeScript, PrimeNG, PrimeIcons, Tailwind/PostCSS, Chart.js.
- Base de datos: MySQL por servicio.
- Infraestructura DEV: Docker y Docker Compose.
- Observabilidad: Prometheus, Grafana, Loki y Promtail.
- Pruebas/API: Postman en `backend/docs/postman`.

## Estructura

```text
lib_Will/
  backend/
    infra/
    services/
    observability/
    docs/
    README.md
  frontend/
    src/
    public/
    README.md
  docs/
    arquitectura/
    instalacion/
    uso-sistema/
    base-datos/
    observabilidad/
    exposicion/
    decisiones-tecnicas/
    _fuente-documentacion/
  scripts/
  .gitignore
  README.md
```

## Modulos Principales

- `config-server`: centraliza configuracion YAML.
- `registry-server`: Eureka para descubrimiento de servicios.
- `gateway`: entrada unica HTTP, CORS, validacion JWT y ruteo.
- `auth-service`: usuarios, roles, login, JWT, clientes y asistencia.
- `catalogo-service`: productos y categorias.
- `tienda-service`: tiendas, terminales POS y zonas de cobertura.
- `inventario-service`: stock por tienda, reservas, descuentos, reposiciones y reportes.
- `venta-service`: ventas POS/online, pagos DEV, comprobantes, outbox, compensaciones y reportes.
- `auditoria-service`: trazabilidad centralizada de eventos.
- `delivery-service`: solicitudes delivery, repartidores, seguimiento y entregas.

## Puertos DEV

| Componente | Puerto |
| --- | ---: |
| Config Server | 7071 |
| Eureka Registry | 7081 |
| Gateway | 7091 |
| Auth | 8041 |
| Catalogo | 8081 |
| Tienda | 8083 |
| Inventario | 8085 |
| Venta | 8087 |
| Auditoria | 8089 |
| Delivery | 8091 |
| Frontend Angular | 4200 |
| Grafana | 23000 |
| Prometheus | 29090 |
| Loki | 23100 |

## Requisitos Previos

- Java 17.
- Maven 3.9+ o Maven Wrapper incluido por servicio.
- Node.js compatible con Angular 21 y npm 10+.
- Docker Desktop / Docker Compose.
- MySQL si se ejecutan los servicios fuera de contenedores.

## Levantar Backend

Desde `backend/infra`:

```powershell
docker compose up -d
```

Luego levantar las bases/servicios de negocio segun los `docker-compose-dev.yml` de cada servicio o ejecutar cada servicio con perfil `dev`.

Orden recomendado:

1. `config-server`
2. `registry-server`
3. `gateway`
4. `auth-service`
5. `catalogo-service`
6. `tienda-service`
7. `inventario-service`
8. `venta-service`
9. `auditoria-service`
10. `delivery-service`

El gateway queda en `http://localhost:7091`.

## Levantar Frontend

Desde `frontend/`:

```powershell
npm install
npm start
```

El frontend usa `http://localhost:7091` como API en `src/environments/environment.ts`.

## Probar El Sistema

- Postman: `backend/docs/postman/libwill-e2e.postman_collection.json`.
- Ambiente DEV: `backend/docs/postman/libwill-dev.postman_environment.json`.
- Swagger por gateway: rutas tipo `/auth-service/swagger-ui/**`, `/catalogo-service/swagger-ui/**`, etc.
- Health/metrics: `/actuator/health` y `/actuator/prometheus` segun servicio.

## Usuarios Demo DEV

Definidos por seeders con perfil `dev`:

| Usuario | Password | Rol |
| --- | --- | --- |
| `admin` | `admin123` | `ROLE_ADMIN` |
| `admin.tienda` | `tienda123` | `ROLE_ADMIN_TIENDA` |
| `vendedor` | `vendedor123` | `ROLE_VENDEDOR` |
| `cliente.front` | `cliente123` | `ROLE_CLIENTE` |
| `repartidor.front` | `repartidor123` | `ROLE_REPARTIDOR` |

Estas credenciales son de desarrollo local. No deben usarse en produccion.

## Estado Actual

Proyecto academico funcional en entorno DEV, con microservicios separados, seguridad JWT, migraciones Flyway, flujos POS/online, delivery, auditoria, Postman y observabilidad. Pendientes principales: pagos reales, SUNAT, hardening de seguridad productiva, despliegue cloud y CI/CD completo.

## Roadmap

- Integrar pasarela de pago real.
- Integrar comprobantes electronicos/SUNAT.
- Agregar pipeline CI/CD.
- Mejorar secretos con vault o secret manager.
- Completar dashboards Grafana por dominio.
- Preparar despliegue productivo con HTTPS y dominio.

## Autoria

Proyecto LibWill desarrollado por Will-M7 para evaluacion academica y evolucion futura.
