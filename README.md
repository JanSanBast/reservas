# Reservas de pistas

[![CI](https://github.com/JanSanBast/reservas/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/JanSanBast/reservas/actions/workflows/ci.yml)

API REST para gestionar las reservas de las pistas de un club deportivo, hecha con Java y Spring Boot.

Es un proyecto personal en desarrollo. Permite crear y cancelar reservas y ver qué horas tiene libres cada pista. Aunque dos personas pidan la misma pista en el mismo instante, solo una la consigue. También calcula la ocupación de cada pista por semana. Lo siguiente son los usuarios y permisos.

## Tecnologías

- Java 25 y Spring Boot 4.2
- PostgreSQL, arrancado con Docker Compose
- Spring Data JPA (Hibernate)
- Flyway para las migraciones de la base de datos
- Maven
- springdoc-openapi (Swagger UI) para la documentación de la API
- JUnit, AssertJ y Testcontainers para las pruebas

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

Cuando la consola muestre `Started ReservasApplication`, abre <http://localhost:8080/swagger-ui.html>. Ahí puedes ver todos los endpoints y probarlos desde el navegador.

Para borrar los datos y empezar de cero, para la aplicación y ejecuta `docker compose down -v`.

## Pruebas

Con Docker en marcha:

```bash
# Windows
.\mvnw.cmd test

# Linux o macOS
sh mvnw test
```

Las pruebas del horario y de los huecos libres son Java puro. Las de crear y cancelar reservas usan un PostgreSQL real que Testcontainers arranca y borra solo. GitHub Actions las ejecuta todas en cada push.

## Endpoints

| Método | Ruta | Devuelve |
| --- | --- | --- |
| `GET` | `/pistas` | Las pistas con su deporte, ordenadas por nombre |
| `GET` | `/deportes` | Los deportes, ordenados por nombre |
| `GET` | `/socios` | Los socios, ordenados por nombre |
| `GET` | `/socios/{id}/reservas` | Las reservas de un socio, por fecha |
| `GET` | `/pistas/{id}/disponibilidad?fecha=2027-01-15` | Los huecos libres de una pista ese día |
| `GET` | `/informes/ocupacion?fechaInicio=2027-01-11&fechaFin=2027-01-31` | El porcentaje de ocupación de cada pista por semana |
| `POST` | `/reservas` | La reserva creada (`201`) |
| `POST` | `/reservas/{id}/cancelacion` | Nada (`204`) |

Ejemplo de respuesta de `/pistas`:

```json
[
  { "id": 1, "nombre": "Pista 1", "deporte": "Pádel" },
  { "id": 3, "nombre": "Pista 3", "deporte": "Tenis" }
]
```

Para crear una reserva se envía este JSON a `/reservas`. La duración va en minutos:

```json
{ "idPista": 1, "idSocio": 1, "inicio": "2027-01-15T10:30:00", "minutos": 90 }
```

Con esa reserva, la disponibilidad de la pista queda así:

```json
{
  "idPista": 1,
  "nombrePista": "Pista 1",
  "fecha": "2027-01-15",
  "huecosLibres": [
    { "inicio": "2027-01-15T08:00:00", "fin": "2027-01-15T10:30:00" },
    { "inicio": "2027-01-15T12:00:00", "fin": "2027-01-15T22:00:00" }
  ]
}
```

## Reglas de las reservas

- El club abre de 8:00 a 22:00, y la reserva tiene que caber entera en ese horario.
- Empiezan en punto o a y media, y duran 60 o 90 minutos.
- No se puede reservar en el pasado.
- Una pista no puede tener dos reservas que se solapen. Dos seguidas sí.
- Cada socio puede tener como máximo dos reservas futuras confirmadas.
- Se puede cancelar hasta 24 horas antes, y una sola vez.

Los errores llegan en formato `ProblemDetail`:

| Código | Cuándo |
| --- | --- |
| `400` | La petición no es válida, por ejemplo si la hora está fuera del horario |
| `404` | No existe el socio, la pista o la reserva |
| `422` | La petición es válida pero incumple una regla, por ejemplo si hay un solape |

## Reservas simultáneas

Comprobar una regla y después guardar no basta cuando llegan dos peticiones a la vez. Entre los dos pasos puede colarse la otra:

| Momento | Ana | Bea |
| --- | --- | --- |
| 1 | ¿Está libre la pista? Sí | |
| 2 | | ¿Está libre la pista? Sí |
| 3 | Guarda su reserva | |
| 4 | | Guarda su reserva |

`@Transactional` no lo evita, porque Bea no ve la reserva de Ana hasta que la transacción de Ana termina. El problema afecta a dos reglas y cada una se resuelve de forma distinta:

- **Una pista no puede tener reservas solapadas: restricción de exclusión en PostgreSQL.** Funciona como un `UNIQUE`, pero compara rangos de tiempo. La regla la garantiza la base de datos, también si alguien inserta datos sin pasar por la API. Las reservas canceladas no cuentan.
- **Un socio no puede superar dos reservas futuras: bloqueo pesimista.** Aquí hay que contar filas, y una restricción de exclusión no sirve para eso. Antes de contar se bloquea la fila del socio con `SELECT ... FOR UPDATE`. La segunda petición del mismo socio espera a que termine la primera y ya cuenta su reserva.

Además, al crear una reserva se bloquea también la fila de la pista. Sin ese bloqueo, dos peticiones idénticas podían insertar a la vez y quedarse esperando la una a la otra, y PostgreSQL cortaba una con un `deadlock`. Con él, la segunda espera su turno antes de comprobar nada. Siempre se bloquea primero al socio y después la pista, para que no se pueda formar una espera circular.

La comprobación de solape en Java se mantiene: en el caso normal da un error claro sin llegar a intentar el `INSERT`.

`ReservasSimultaneasTest` lanza dos peticiones a la vez para cada regla y lo repite 50 veces.

**Limitación conocida:** el límite por socio solo se aplica a través de la API. Quien inserte reservas directamente en la base de datos puede saltárselo.

## Informe de ocupación

Para cada pista y semana, calcula las horas reservadas sobre las horas en que el club está abierto. Una semana completa tiene 98 horas. Si el periodo empieza o acaba a mitad de semana, solo cuentan los días incluidos. Las pistas sin reservas salen con un 0 y las reservas canceladas no cuentan.

### Rendimiento

El informe busca las reservas por fecha, así que se probó un índice en `reserva(inicio)`. Estos son los tiempos de la consulta con 102.200 reservas, medidos con `EXPLAIN ANALYZE`:

| Periodo | Sin índice | Con índice |
| --- | --- | --- |
| Una semana | 6,4 ms (`Seq Scan`) | 1,5 ms (`Index Scan`) |
| Un año, en una sola consulta | 53 ms (`Seq Scan`) | 55 ms (`Seq Scan`) |

En una semana, el índice evita leer casi toda la tabla y la consulta tarda unas cuatro veces menos. Con el año entero PostgreSQL no lo usa: todas las reservas entran en el periodo, así que leer la tabla de una vez es más barato que pasar por el índice.

Al informe le sirve siempre, porque hace una consulta por semana.

Para repetir la medición, los datos están en `scripts/datos_de_prueba.sql`.

## Modelo de datos

```mermaid
erDiagram
    DEPORTE ||--o{ PISTA : "se juega en"
    PISTA ||--o{ RESERVA : "se reserva en"
    SOCIO ||--o{ RESERVA : "hace"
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
    RESERVA {
        bigint id PK
        bigint id_socio FK
        bigint id_pista FK
        varchar estado_reserva
        timestamp inicio
        timestamp fin
        timestamp creada_en
    }
```

## Estructura

El código se organiza por funcionalidad: `pista`, `deporte`, `socio`, `reserva`, `disponibilidad` e `informe`. Lo que comparten, como los errores y el horario del club, está en `comun`. La petición sigue el mismo camino:

`Controller` (HTTP) → `Service` (lógica) → `Repository` (base de datos)

Las tablas se definen en `src/main/resources/db/migration`.

## Decisiones de diseño

- **`deporte` es una tabla, no un texto en `pista`.** La clave foránea impide que una pista tenga un deporte que no existe.
- **`pista` no guarda si está disponible.** Todas las pistas se pueden usar siempre, y si una está ocupada depende de sus reservas.
- **Flyway crea las tablas y Hibernate solo las valida.** Así los cambios del esquema quedan en archivos SQL versionados.
- **`/pistas` carga el deporte en la misma consulta.** Con `@EntityGraph` se evita el problema N+1, es decir, una consulta extra por cada deporte.
- **Los huecos libres se calculan, no se guardan.** Salen de las reservas confirmadas del día, así que siempre están al día.
- **Cancelar no borra la reserva.** Cambia su estado a `CANCELADA`, y así el historial se conserva y el hueco vuelve a quedar libre.
- **La API devuelve `record` propios en lugar de las entidades.** Se puede cambiar una tabla sin cambiar la respuesta de la API.

## Próximos pasos

- [x] Consultar pistas, deportes y socios
- [x] Crear y cancelar reservas, con sus reglas y pruebas
- [x] Impedir que dos personas reserven la misma pista a la vez
- [x] Informe de ocupación por pista y semana
- [ ] Usuarios y permisos
