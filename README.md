# ms-barriodigital-bff

Backend for Frontend de la plataforma BarrioDigital.

## Responsabilidad

Actúa como capa de entrada específica para el frontend Angular, centralizando la comunicación entre el cliente y los microservicios internos.

Sus principales responsabilidades son:

- Recibir solicitudes provenientes de AWS API Gateway.
- Validar y propagar información de seguridad.
- Integrarse con Spring Security.
- Componer respuestas provenientes de distintos microservicios.
- Adaptar DTOs y respuestas para el frontend Angular.
- Evitar que el frontend dependa directamente de la estructura interna de los microservicios.

> Este componente no debe contener lógica principal de negocio.

## Stack

- Java
- Spring Boot
- Spring Security
- Maven
- REST / JSON
- Docker

## Puerto local

```text
8080
