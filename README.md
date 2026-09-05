# ms-barriodigital-bff

Backend for Frontend (BFF) de la plataforma **BarrioDigital**, encargado de centralizar y adaptar la comunicación entre el frontend Angular y los microservicios internos.

## Descripción

BarrioDigital es una plataforma para la gestión de trámites comunales y atención vecinal.

Este componente funciona como capa de experiencia específica para el frontend Angular. Se encuentra detrás de AWS API Gateway y permite desacoplar al cliente de la estructura interna de microservicios.

El BFF no debe contener la lógica principal del negocio.

## Responsabilidades

- Recibir solicitudes provenientes de AWS API Gateway.
- Validar y propagar la identidad del usuario.
- Aplicar autorización mediante Spring Security.
- Consumir APIs internas de los microservicios.
- Componer información proveniente de varios servicios.
- Adaptar DTOs y respuestas a las necesidades del frontend.
- Centralizar manejo de errores provenientes de servicios internos.
- Evitar que Angular dependa directamente de los microservicios.

## Stack tecnológico

- Java
- Spring Boot
- Spring Security
- Spring Web
- Maven
- REST / JSON
- OAuth 2.0 / OpenID Connect
- JWT
- Resilience4j
- Eureka Client
- Spring Boot Actuator
- Docker

## Arquitectura

Flujo principal:

```text
Angular
   ↓
Amazon Cognito
   ↓ JWT
AWS API Gateway
   ↓
ms-barriodigital-bff
   ↓
Microservicios de dominio
```

## Microservicios consumidos

El BFF podrá comunicarse con:

- `ms-barriodigital-requests`
- `ms-barriodigital-catalog`
- `ms-barriodigital-crews`
- `ms-barriodigital-audit`
- `ms-barriodigital-report`

Los servicios `notify` y `documents` funcionan principalmente mediante mensajería asíncrona y no requieren inicialmente exposición hacia el BFF.

## Puerto local

```text
8080
```

## API

Las APIs públicas estarán versionadas bajo:

```text
/api/v1
```

Ejemplos futuros:

```http
GET /api/v1/dashboard
GET /api/v1/requests
GET /api/v1/requests/{requestId}
GET /api/v1/procedure-types
GET /api/v1/crews
GET /api/v1/audit/requests/{requestId}/timeline
GET /api/v1/reports/kpis
```

Los endpoints definitivos serán establecidos mediante contrato OpenAPI antes de su implementación.

## Seguridad

La arquitectura considera:

- Amazon Cognito como proveedor de identidad.
- OAuth 2.0 / OpenID Connect.
- JWT.
- Autorización basada en roles (RBAC).
- AWS API Gateway como punto único de entrada.
- Spring Security en backend.
- HTTPS/TLS para comunicaciones externas.

Roles iniciales:

```text
ADMIN
OPERATOR
CITIZEN
AUDITOR
```

## Resiliencia

Las llamadas a microservicios internos podrán utilizar Resilience4j para implementar:

- Circuit Breaker.
- Timeout.
- Retry cuando corresponda.
- Fallback controlado.

## Observabilidad

El servicio utilizará:

- Spring Boot Actuator.
- Health checks.
- Logs estructurados.
- Métricas.
- Integración futura con Amazon CloudWatch.
- `traceId`.
- `correlationId`.

## Variables de entorno

Ejemplo:

```env
SERVER_PORT=8080
COGNITO_ISSUER_URI=
EUREKA_SERVER_URL=
REQUESTS_SERVICE_URL=
CATALOG_SERVICE_URL=
CREWS_SERVICE_URL=
AUDIT_SERVICE_URL=
REPORT_SERVICE_URL=
```

Los secretos no deben almacenarse dentro del repositorio.

## Contratos

Los contratos oficiales estarán disponibles en:

```text
barriodigital-contracts
```

Principalmente mediante:

- OpenAPI 3.x.
- JSON Schema cuando corresponda.

## Estructura esperada

```text
src/
├── main/
│   ├── java/
│   │   └── cl/duoc/barriodigital/bff/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── client/
│   │       ├── dto/
│   │       ├── exception/
│   │       ├── security/
│   │       └── service/
│   └── resources/
│       └── application.yml
└── test/
```

## Ejecución local

Cuando el proyecto Spring Boot sea generado:

```bash
./mvnw spring-boot:run
```

o:

```bash
mvn spring-boot:run
```

## Docker

El servicio será preparado para ejecución mediante Docker.

Ejemplo futuro:

```bash
docker build -t barriodigital/bff:1.0.0 .
```

## CI/CD

El repositorio utilizará GitHub Actions para:

1. Compilación.
2. Pruebas.
3. Análisis de calidad.
4. Análisis de vulnerabilidades.
5. Construcción de imagen Docker.
6. Publicación en Amazon ECR.
7. Despliegue.

Herramientas consideradas:

- GitHub Actions
- SonarQube
- Snyk
- Docker
- Amazon ECR

## Estrategia Git

Ramas principales:

```text
main
develop
feature/*
fix/*
```

Flujo:

```text
feature/* → develop → main
```

## Estado

🚧 Proyecto en etapa inicial de diseño y construcción.
