# Ale y Leo Artesanías · Backend

API REST y panel de administración de la tienda Ale y Leo Artesanías (MVP DSY1105, Duoc UC).

## Stack

- Java 17, Spring Boot 3.3.5, Gradle (Kotlin DSL)
- Spring Data JPA, Flyway (V1 a V7)
- H2 en memoria para desarrollo, PostgreSQL (Neon) en producción
- Spring Security: JWT (jjwt 0.12.6) para la API, form login + CSRF para el panel
- Thymeleaf + Bootstrap 5 para el panel admin
- ZXing para códigos QR, springdoc-openapi para Swagger
- JUnit 5, Mockito, MockMvc

## Arquitectura

Hexagonal con DDD, un paquete por contexto:

| Contexto | Contenido |
|---|---|
| `catalogo` | productos, categorías, búsqueda, QR |
| `cuentas` | registro, login, perfil |
| `favoritos` | favoritos por usuario |
| `ventas` | carrito, pedidos y estados |
| `shared` | seguridad, errores, panel admin, configuración |

Cada contexto separa `domain` (modelo y puertos), `application` (casos de uso) e `infrastructure` (REST, web, persistencia).

## Ejecutar en local

```bash
./gradlew bootRun
