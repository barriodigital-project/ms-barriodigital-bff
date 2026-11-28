# ms-barriodigital-bff

Backend for Frontend de BarrioDigital. Es la fachada HTTP para la aplicación
web y mantiene la autenticación y autorización fuera de los microservicios de
dominio. No contiene persistencia propia ni lógica central del trámite.

## Responsabilidades

- Validar firma JWT mediante `JWT_JWK_SET_URI`, issuer, expiración,
  `token_use=access` y `client_id` del app client.
- Convertir scopes y claims `cognito:groups`/`roles` a authorities `ROLE_*`.
- Aplicar roles por operación.
- Propagar el bearer token a los servicios downstream.
- Propagar el `sub` del JWT a Requests mediante `X-Citizen-Id` en las rutas
  ciudadanas.
- Adaptar las respuestas REST y aplicar Circuit Breakers por dependencia.

Cognito emite los access tokens que valida el BFF. Los grupos `ADMIN`,
`OPERATOR` y `CITIZEN` se convierten en los roles Spring correspondientes.
El BFF no crea tokens ni configura recursos de AWS.

## Dependencias

```text
Browser → BFF → Requests, Catalog, Crews, Report
                    │
                    └── Requests → Catalog

Eureka resuelve request-ms, catalog-ms, crews-ms y report-ms.
```

El BFF no depende de Audit/Notify y no consume RabbitMQ, Kafka ni SQS.

## Rutas y autorización

Todas las rutas `/api/v1` requieren JWT. `/actuator/health` es público.

| Rutas | Roles |
|---|---|
| `GET /requests`, `GET /requests/{id}`, `PATCH /requests/{id}/status` | `ADMIN`, `OPERATOR` |
| `GET /requests/me`, `POST /requests` | `CITIZEN` |
| Lecturas de `/procedure-types` y disponibilidad | `ADMIN`, `OPERATOR`, `CITIZEN` |
| Crear/actualizar tipos y modificar cupos | `ADMIN` |
| Lecturas de `/crews` y `/crew-assignments` | `ADMIN`, `OPERATOR` |
| Crear cuadrilla | `ADMIN` |
| Crear asignación | `ADMIN`, `OPERATOR` |
| `/reports/**` | `ADMIN` |

El BFF no expone DELETE de Requests ni Catalog. El detalle de rutas, esquemas
y códigos HTTP está en
[`bff.openapi.yaml`](../barriodigital-contracts/openapi/bff.openapi.yaml).

## Configuración

| Variable | Propósito | Predeterminado |
|---|---|---|
| `EUREKA_SERVER_URL` | Registro Eureka | `http://localhost:8761/eureka/` |
| `REQUESTS_SERVICE_URL` | ID/URI lógico de Requests | `http://request-ms` |
| `CATALOG_SERVICE_URL` | ID/URI lógico de Catalog | `http://catalog-ms` |
| `CREWS_SERVICE_URL` | ID/URI lógico de Crews | `http://crews-ms` |
| `REPORT_SERVICE_URL` | ID/URI lógico de Report | `http://report-ms` |
| `JWT_JWK_SET_URI` | JWKS de validación JWT | URL local solo para desarrollo |
| `JWT_ISSUER_URI` | Issuer permitido en el claim `iss` | `http://localhost:8089` en local |
| `JWT_CLIENT_ID` | App client permitido en access tokens | `local-test-client` en local |
| `CORS_ALLOWED_ORIGINS` | Orígenes web permitidos | `http://localhost:4200` |

Con balanceo Eureka, las URLs de servicios deben apuntar a sus nombres
registrados, no a `localhost`. Para el entorno Docker se usan los valores
definidos en [`compose.yaml`](../barriodigital-infra/compose.yaml).

Los Circuit Breakers tienen instancias independientes para Requests, Catalog,
Crews y Report. El BFF responde 503 ante dependencia no disponible/circuito
abierto y 502 ante respuestas 5xx de un servicio downstream.

## Ejecución y pruebas

Desde PowerShell en este directorio:

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd clean verify
```

La ejecución requiere Eureka y los servicios que se consulten. El workspace
completo se levanta con
[`compose-up.ps1`](../barriodigital-infra/scripts/compose-up.ps1). Las pruebas
de seguridad cubren solicitud no autenticada, rol no permitido, acceso ADMIN
y propagación del sujeto ciudadano.

## Puerto y salud

- HTTP: `8080`
- Actuator: `/actuator/health`, `/actuator/info`, `/actuator/metrics`

La imagen Docker utiliza Java 21 JRE y usuario no root. Las instrucciones
locales y de despliegue están en
[`README de infraestructura`](../barriodigital-infra/README.md).
