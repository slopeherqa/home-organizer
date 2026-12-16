# Home Organizer

Aplicación de gestión doméstica para uso familiar. Funciona en un servidor de casa, dentro de la red local, y sincroniza los cambios en tiempo real entre todos los dispositivos.

> **Estado:** en desarrollo. Todavía no hay ninguna funcionalidad disponible.

## Primera versión

- **Perfiles:** cada dispositivo elige su perfil una vez, sin contraseña.
- **Tareas domésticas.**
- **Lista de la compra.**
- **Tiempo real:** un cambio en un dispositivo aparece en los demás sin recargar.

## Tecnologías

| Parte | Tecnología |
|---|---|
| Backend | Spring Boot, Java 17 y Maven |
| Comunicación | API REST y WebSockets |
| Base de datos | PostgreSQL con Spring Data JPA |
| Frontend | Flutter, para tablet Android y web |
| Despliegue | Docker Compose |
| Integración continua | GitHub Actions |

## Pruebas

- **Unitarias:** JUnit y Mockito.
- **Integración:** Testcontainers con PostgreSQL.
- **API:** REST Assured.
- **Interfaz:** herramientas de pruebas de Flutter.

## Licencia

[MIT](LICENSE)
