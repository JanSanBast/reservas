# Reservas de pistas

API REST para gestionar las reservas de las pistas de un club deportivo, hecha con Java y Spring Boot.

Es un proyecto personal en desarrollo. Ahora mismo permite consultar pistas, deportes y socios. Lo siguiente es crear y cancelar reservas.

## Tecnologías

- Java 25 y Spring Boot 4.2
- PostgreSQL, arrancado con Docker Compose
- Spring Data JPA (Hibernate)
- Flyway para las migraciones de la base de datos
- Maven

## Cómo arrancarlo

Necesitas **Java 25** y **Docker** en marcha. No hace falta instalar PostgreSQL ni Maven.

Clona el repositorio, entra en su carpeta y ejecuta:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux o macOS
sh mvnw spring-boot:run
```

Spring Boot arranca PostgreSQL con Docker y Flyway crea las tablas con datos de ejemplo. La primera vez tarda más porque descarga las dependencias y la imagen de PostgreSQL.

Cuando la consola muestre `Started ReservasApplication`, abre <http://localhost:8080/pistas>.

Para borrar los datos y empezar de cero, para la aplicación y ejecuta `docker compose down -v`.

## Endpoints

| Método | Ruta | Devuelve |
| --- | --- | --- |
| `GET` | `/pistas` | Las pistas con su deporte, ordenadas por nombre |
| `GET` | `/deportes` | Los deportes, ordenados por nombre |
| `GET` | `/socios` | Los socios, ordenados por nombre |

Ejemplo de respuesta de `/pistas`:

```json
[
  { "id": 1, "nombre": "Pista 1", "deporte": "Pádel" },
  { "id": 3, "nombre": "Pista 3", "deporte": "Tenis" }
]
```

## Modelo de datos

```mermaid
erDiagram
    DEPORTE ||--o{ PISTA : "se juega en"
    DEPORTE {
        bigint id PK
        varchar nombre UK
    }
    PISTA {
        bigint id PK
        varchar nombre UK
        bigint id_deporte FK
    }
    SOCIO {
        bigint id PK
        varchar nombre
        varchar email UK
    }
```

## Estructura

El código se organiza por funcionalidad: `pista`, `deporte` y `socio`. En cada paquete, la petición sigue el mismo camino:

`Controller` (HTTP) → `Service` (lógica) → `Repository` (base de datos)

Las tablas se definen en `src/main/resources/db/migration`.

## Decisiones de diseño

- **`deporte` es una tabla, no un texto en `pista`.** La clave foránea impide que una pista tenga un deporte que no existe.
- **`pista` no guarda si está disponible.** Todas las pistas se pueden usar siempre, y si una está ocupada dependerá de sus reservas.
- **Flyway crea las tablas y Hibernate solo las valida.** Así los cambios del esquema quedan en archivos SQL versionados.
- **`/pistas` carga el deporte en la misma consulta.** Con `@EntityGraph` se evita el problema N+1, es decir, una consulta extra por cada deporte.
- **La API devuelve `record` propios en lugar de las entidades.** Se puede cambiar una tabla sin cambiar la respuesta de la API.

## Próximos pasos

- [x] Consultar pistas, deportes y socios
- [ ] Crear y cancelar reservas, con sus reglas y pruebas
- [ ] Impedir que dos personas reserven la misma pista a la vez
- [ ] Informe de ocupación por pista y semana
- [ ] Usuarios y permisos
