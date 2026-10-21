# ms-barriodigital-bff

Backend for Frontend de la plataforma **BarrioDigital**.

## Descripción

Centraliza la comunicación entre Angular y los microservicios internos usando `RestClient`.

El BFF no contiene lógica principal de negocio ni posee una base de datos propia.

## Responsabilidades

- Recibir solicitudes desde AWS API Gateway.
- Validar información de seguridad.
- Propagar el JWT validado a los servicios internos.
- Consumir APIs REST internas.
- Adaptar respuestas para Angular.
- Centralizar acceso desde el frontend.
- Aplicar Resilience4j en llamadas críticas.

## Stack tecnológico

- Java
- Spring Boot
- Spring Security
- Spring MVC y `RestClient`
- Maven
- REST / JSON
- JWT
- Eureka Client
- Resilience4j
- Spring Boot Actuator
- Docker

## Puerto

```text
8080
```

## Arquitectura

```text
controller -> service -> client -> RestClient -> microservicio
```

Cada cliente usa un CircuitBreaker independiente de Resilience4j. Los nombres
`request-ms`, `catalog-ms`, `crews-ms`, `audit-ms` y `report-ms` se resuelven
mediante Eureka.

## Microservicios consumidos

```text
ms-barriodigital-requests
ms-barriodigital-catalog
ms-barriodigital-crews
ms-barriodigital-audit
ms-barriodigital-report
```

El BFF no se comunica directamente con RabbitMQ ni Kafka.

## Seguridad

- Spring Security Resource Server valida JWT mediante el JWKS configurado.
- `JwtRoleConverter` traduce los claims `cognito:groups` y `roles` a authorities
  `ROLE_*`; conserva también los scopes estándar.
- Para crear solicitudes y consultar `/requests/me`, el BFF obtiene el `sub`
  del JWT autenticado y lo envía al MS Requests en `X-Citizen-Id`. Este header es
  interno y Requests no debe exponerse directamente.
- Las rutas de requests propios (`/requests/me`) solo se exponen a `CITIZEN`.
- La consulta de un trámite por ID se limita a `ADMIN` y `OPERATOR`, ya que la
  API interna aún no aplica autorización por pertenencia del ciudadano.

Roles:

```text
ADMIN
OPERATOR
CITIZEN
AUDITOR
```

## Endpoints principales

Todos usan el prefijo `/api/v1` y requieren JWT:

| Recurso | Roles |
| --- | --- |
| `/requests`, `/requests/{id}`, cambio de estado | `ADMIN`, `OPERATOR` |
| Crear solicitud y `/requests/me` | `CITIZEN` |
| `/procedure-types` y disponibilidad (lectura) | `ADMIN`, `OPERATOR`, `CITIZEN` |
| Crear/actualizar tipo de trámite o cupo | `ADMIN` |
| `/crews` y asignaciones (lectura) | `ADMIN`, `OPERATOR` |
| Crear cuadrilla | `ADMIN` |
| Crear asignación | `ADMIN`, `OPERATOR` |
| Timeline de auditoría | `ADMIN`, `AUDITOR` |
| Reportes | `ADMIN` |

El detalle de rutas, payloads y respuestas está en el contrato OpenAPI
`barriodigital-contracts/openapi/bff.openapi.yaml`.

## Persistencia

```text
Sin base de datos
```

## Service Discovery

El BFF y los microservicios que consume deben estar registrados en Eureka.
Por defecto, el servidor Eureka es `http://localhost:8761/eureka/`.

## Resiliencia

```text
Resilience4j
```

Se utilizará principalmente en llamadas REST entre el BFF y servicios internos.
Circuitos separados se configuran para Requests, Catalog, Crews, Audit y Report.
Un circuito abierto o dependencia inaccesible responde `503`; un error 5xx de
un servicio responde `502`.

## Observabilidad

- Spring Boot Actuator.
- Health checks.
- Logs.
- Métricas.
- Amazon CloudWatch.

## Estructura esperada

```text
src/
├── main/
│   ├── java/
│   │       └── cl/brarriodigital/bff/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── client/
│   │       ├── dto/
│   │       ├── security/
│   │       ├── service/
│   │       └── exception/
│   └── resources/
│       └── application.properties
└── test/
```

## Ejecución

Configura `JWT_JWK_SET_URI` con el JWKS del User Pool de Cognito y asegúrate de
tener Eureka disponible y los MS registrados. Para ejecución local se pueden
sobrescribir los IDs de servicio con `REQUESTS_SERVICE_URL`,
`CATALOG_SERVICE_URL`, `CREWS_SERVICE_URL`, `AUDIT_SERVICE_URL` y
`REPORT_SERVICE_URL`; con balanceo Eureka, esos valores deben referirse a
servicios registrados en Eureka.

```bash
./mvnw.cmd spring-boot:run
```

`EUREKA_SERVER_URL` cambia la URL del registro. `CORS_ALLOWED_ORIGINS` acepta
orígenes separados por coma; por defecto permite `http://localhost:4200`.

## Docker

```bash
docker build -t barriodigital/bff:1.0.0 .
```

## Estrategia Git

```text
main
develop
feature/*
fix/*
```

## Estado

🚧 Proyecto en etapa inicial de diseño e implementación.
