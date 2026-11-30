# Aprendizaje — Mini Tasks

## Evolución del proyecto (cambios entre versiones)

| Etapa | Commits | Qué cambió |
|-------|---------|------------|
| Proyecto base | `8ea2028`, `cccaba4` | `pom.xml` con Spring Boot 4.0.5 (Web, Data JPA, H2, starter de tests), clase de arranque, `application.yaml` (H2 en memoria, `ddl-auto: create-drop`). Se retiró Flyway en `cccaba4` porque la tarea pide que aún **no** haya migración versionada. |
| Dominio | `4dfcce2` (rojo) → `5be1646` (verde) | Entidad `Task` (`id`, `title`, `done`) con `done = false` al crearse. |
| API V1 (legado) | `6ee81ca`, `eaf5590`, `6dfb2ef` (rojos) → `d2cae6c`, `4e2d9d0`, `2e6d518` (verdes) | `TaskControllerV1` en memoria: listado, creación, `GET /v1/tasks/{id}` (200 y 404). |
| Servicio | `98b0da3` (rojo) → `a9f0a42` (verde) | `TaskRepository` (JPA), `TaskResponseDTO`, `TaskNotFoundException` y `TaskService` con la regla de strip del título. |
| API V2 (slice) | `b85ae4a` (rojo) → `e6b103b` (verde) | `TaskControllerV2`: `POST /v2/tasks` → `201 + Location`, `GET /v2/tasks/{id}` → `200 / 404`. |
| Ensamblaje | `0638fff` | `TaskHttpIntegrationTest`: la petición recorre HTTP → controller → service → repository JPA → H2 y vuelve como DTO. |

## Registro rojo → verde (TDD)

| Test | Rojo observado | Cambio que lo hizo pasar |
|------|----------------|--------------------------|
| `TaskTest.newTaskShouldNotBeCompleted` | `COMPILATION ERROR: cannot find symbol: class Task` | Crear la entidad `Task` con `done = false` por defecto. |
| `TaskControllerV1Test.createsTask` / `listsTasks` | `cannot find symbol: class TaskControllerV1` | Añadir `TaskControllerV1` con `GET /v1/tasks` y `POST /v1/tasks` en memoria. |
| `TaskControllerV1Test.getsExistingTask` | `Status expected:<200> but was:<404>` — log: `No mapping for GET /v1/tasks/1` | Método `get` con `@GetMapping("/{id}")`. |
| `TaskControllerV1Test.missingTaskReturns404` | `ServletException: java.util.NoSuchElementException: No value present` (el `orElseThrow()` no tenía traducción HTTP) | Devolver `ResponseEntity`: `.map(ok).orElseGet(notFound)` → `404` sin cuerpo. |
| `TaskServiceTest.createStripsTitleEdges` y `createKeepsTitleAndDoneFalse` | `cannot find symbol: class TaskService / TaskRepository / TaskNotFoundException` (5 errores) | `TaskService.createTask` guarda `dto.title().strip()` y devuelve el `TaskResponseDTO`. |
| `TaskServiceTest.missingTaskThrowsSpecificException` | Mismo rojo de compilación | `repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id))`. |
| `TaskControllerV2Test` (3 pruebas) | `cannot find symbol: class TaskControllerV2` | `TaskControllerV2` con `POST` (`201 + Location`) y `GET` (`200 / 404`). |
| `TaskHttpIntegrationTest` | Sin rojo: es la comprobación de ensamblaje del slice ya construido | — |

Cada rojo se ejecutó con `mvn test` antes de implementar; los commits de rojo y de verde están por separado en el historial.

## Decisiones

- **Campo `done`**: el enunciado fija `done` (no `completed`) para `/v1/tasks` y `/v2/tasks`.
- **Dos APIs con distinto nivel de madurez**: V1 es el contrato legado en memoria (controlador directo, sin servicio ni JPA); V2 es el slice vertical con separación estricta de capas y DTOs. V1 devuelve la entidad en memoria tal cual; V2 nunca expone la entidad, solo `TaskResponseDTO`.
- **Sin Flyway, migración versionada ni OpenAPI**: la tarea dice que aún no se piden; el esquema lo crea Hibernate (`spring.jpa.hibernate.ddl-auto: create-drop`) sobre H2 en memoria (`jdbc:h2:mem:minitasks`).
- **La regla de negocio vive en el servicio**: el título se guarda con `String.strip()` (extremos sin espacios, interiores conservados) y `done=false`, nunca en el controlador ni en la entidad.
- **Recurso inexistente**: excepción propia `TaskNotFoundException` (dominio) traducida a `404` sin cuerpo en el controlador, sin dependencias HTTP en la capa de servicio.
- **Tipos de prueba**: unidad de dominio (`TaskTest`), MVC con `MockMvc` standalone para V1 (aisla el estado en memoria entre tests), unitaria de servicio con JUnit + Mockito (`TaskServiceTest`, repositorio simulado), `@WebMvcTest` para V2 (servicio simulado) e `@SpringBootTest` + `@AutoConfigureMockMvc` + `@Transactional` para la integración sobre H2 real (los datos se revierten al terminar).
- **Versiones**: Spring Boot 4.0.5 y Java 21, las disponibles en la máquina; las pruebas se ejecutan con `mvn test`.

## Responsabilidades de las capas

| Capa | Clase(s) | Responsabilidad |
|------|----------|-----------------|
| Controller | `TaskControllerV1`, `TaskControllerV2` | Rutas, parámetros HTTP, códigos de estado (`200`, `201`, `404`) y cabecera `Location`. No contiene reglas de negocio ni toca JPA. |
| Service | `TaskService` | Casos de uso (crear, consultar), regla del título sin espacios, traducción de "no existe" a excepción y mapeo entidad → DTO. |
| Repository | `TaskRepository` | Interfaz `JpaRepository<Task, Long>`: acceso a datos sobre H2. |
| DTO | `CreateTaskDTO` (entrada), `TaskResponseDTO` (salida) | Contrato público de la API; la entidad `Task` queda dentro de la aplicación. |
| Domain | `Task`, `TaskNotFoundException` | Persistencia (`@Entity`) y errores del dominio. |

## Cómo reproducir las pruebas

```bash
mvn test
```

Resultado: **12 pruebas, 0 fallos** (`TaskTest` 1, `TaskServiceTest` 3, `TaskControllerV1Test` 4, `TaskControllerV2Test` 3, `TaskHttpIntegrationTest` 1).
