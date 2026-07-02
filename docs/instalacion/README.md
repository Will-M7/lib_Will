# Instalacion DEV

## Requisitos

- Java 17.
- Maven 3.9+.
- Node.js compatible con Angular 21.
- npm 10+.
- Docker Desktop.

## Backend

```powershell
cd backend/infra
docker compose up -d
```

Luego levantar cada servicio de negocio desde `backend/services/<servicio>` con perfil `dev` o usando sus compose DEV.

## Frontend

```powershell
cd frontend
npm install
npm start
```

## Observabilidad

```powershell
cd backend/observability
docker compose up -d
```

## Validacion Rapida

- Gateway: `http://localhost:7091/actuator/health`.
- Eureka: `http://localhost:7081`.
- Frontend: `http://localhost:4200`.
- Grafana: `http://localhost:23000`.
