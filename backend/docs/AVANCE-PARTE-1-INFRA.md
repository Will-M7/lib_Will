# Avance Parte 1 - Infraestructura LibWill

> Documento historico. `cliente-service` fue retirado en la Fase 3.

## Estructura creada

```text
LibWill-Microservicios/
├── infra/
│   ├── config-server/
│   ├── registry-server/
│   ├── gateway/
│   └── config-repo/
├── services/
├── observability/
└── docs/
```

## Puertos definidos

| Componente | Perfil | Puerto |
| --- | --- | --- |
| Config Server | native/dev | 7071 |
| Registry Server | dev | 7081 |
| Gateway | dev | 7091 |

## Servicios de infraestructura

- `config-server`: Spring Cloud Config Server en modo `native`, leyendo configuraciones locales desde `infra/config-repo`.
- `registry-server`: Eureka Server para registro y descubrimiento de servicios.
- `gateway`: Spring Cloud Gateway preparado para enrutar futuros servicios de LibWill.
- `observability`: base clonada desde el repositorio de clase para Prometheus, Grafana, Loki y Promtail.

## Comandos DEV

Ejecutar cada comando en una terminal distinta.

### Config Server

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\config-server"
.\mvnw.cmd spring-boot:run
```

Si el Maven Wrapper falla en esta maquina, usar Maven instalado:

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\config-server"
mvn spring-boot:run
```

### Registry Server

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\registry-server"
.\mvnw.cmd spring-boot:run
```

Alternativa:

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\registry-server"
mvn spring-boot:run
```

### Gateway

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\gateway"
.\mvnw.cmd spring-boot:run
```

Alternativa:

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra\gateway"
mvn spring-boot:run
```

## URLs de prueba

- Config Server: `http://localhost:7071/application/dev`
- Config Server Gateway DEV: `http://localhost:7071/gateway/dev`
- Config Server Registry DEV: `http://localhost:7071/registry-server/dev`
- Eureka Dashboard: `http://localhost:7081`
- Gateway Health: `http://localhost:7091/actuator/health`

## Docker Compose

Queda preparado en `infra/docker-compose.yml` para levantar `config-server`, `registry-server` y `gateway` con los puertos DEV `7071`, `7081` y `7091`.

```powershell
cd "D:\Aplicaciones_distribuidas\LibWill-Microservicios\infra"
docker compose up --build
```

Para esta parte se prioriza la ejecucion con Maven en modo DEV.

## Problemas encontrados

- La ruta indicada con espacio, `D:\Aplicaciones distribuidas\LibWill-Microservicios`, no existe en esta maquina. Se trabajo en la ruta disponible del workspace: `D:\Aplicaciones_distribuidas\LibWill-Microservicios`.
- La carpeta inicial estaba vacia.
- En esta maquina, `mvnw.cmd` fallo antes de iniciar Maven con un error de PowerShell: `No se puede indizar en una matriz nula`. La compilacion y ejecucion se validaron con Maven instalado (`mvn`) y Java 17.

## Pendientes para la Parte 2

- Crear los microservicios de libreria en `services/`.
- Completar configuraciones especificas de `auth-service`, `catalogo-libros-service`, `cliente-service`, `inventario-service` y `venta-service`.
- Registrar los microservicios en Eureka.
- Validar rutas reales en Gateway cuando existan los endpoints.
- Integrar observabilidad con los servicios cuando ya existan.
