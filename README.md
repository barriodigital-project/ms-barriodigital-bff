# ms-barriodigital-bff

Backend for Frontend de la plataforma **BarrioDigital**.

## Descripción

Centraliza la comunicación entre Angular y los microservicios internos.

El BFF no contiene lógica principal de negocio ni posee una base de datos propia.

## Responsabilidades

- Recibir solicitudes desde AWS API Gateway.
- Validar información de seguridad.
- Propagar JWT.
- Consumir APIs REST internas.
- Adaptar respuestas para Angular.
- Centralizar acceso desde el frontend.
- Aplicar Resilience4j en llamadas críticas.

## Stack tecnológico

- Java
- Spring Boot
- Spring Security
- Spring Web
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
Angular
   ↓
AWS API Gateway
   ↓
BFF
   ├── Requests
   ├── Catalog
   ├── Crews
   ├── Audit
   └── Report
```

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

- Amazon Cognito.
- JWT.
- Spring Security.
- RBAC.

Roles:

```text
ADMIN
OPERATOR
CITIZEN
AUDITOR
```

## Persistencia

```text
Sin base de datos
```

## Service Discovery

```text
Eureka
```

## Resiliencia

```text
Resilience4j
```

Se utilizará principalmente en llamadas REST entre el BFF y servicios internos.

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
│   │   └── cl/duoc/barriodigital/bff/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── client/
│   │       ├── dto/
│   │       ├── security/
│   │       ├── service/
│   │       └── exception/
│   └── resources/
│       └── application.yml
└── test/
```

## Contratos

```text
barriodigital-contracts/openapi/bff.openapi.yaml
```

## Ejecución

```bash
./mvnw spring-boot:run
```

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
