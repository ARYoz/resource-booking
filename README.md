# Resource Booking

Multi-tenant SaaS for reserving rooms, equipment, and facilities without double-booking.

Clinics, schools, sports centers, and other organizations can use Resource Booking to publish bookable assets, accept reservations, and keep occupancy consistent when many users request the same resource at once. The current release ships the resource catalog API. Persistence, bookings, and tenant isolation are the next platform milestones.

![System overview](docs/architecture/system-overview.png)

## Product

A **resource** is any asset that can be reserved for a time window and must not be assigned to two parties at the same time.

| Organization | Typical resources |
| --- | --- |
| Clinic | Treatment room, imaging device, consultation slot |
| School | Classroom, laboratory, projector |
| Sports center | Court, studio, loanable equipment |
| Hospitality | Table, private room, event space |

Inventory items that are consumed or sold, such as food stock, sit outside this model. Resource Booking is built around occupancy, not warehouse counts.

### Platform capabilities

| Capability | Status |
| --- | --- |
| Resource catalog API: create, list, get, update, delete | Available |
| Request validation and HTTP status contracts | Available |
| Automated API tests | Available |
| Health endpoint | Available |
| PostgreSQL persistence | Planned |
| Bookings with conflict prevention | Planned |
| Organization isolation / multi-tenancy | Planned |
| Concurrent booking control for the same resource | Planned |
| Authentication and role-based access | Planned |
| Waitlists, notifications, reporting, audit logs | Planned |

![Domain model](docs/architecture/domain-model.png)

## Architecture

The current service is a Spring Boot API with a clear controller / service split:

1. The client calls `/api/resources`.
2. The controller validates input and maps HTTP status codes.
3. The service applies catalog rules and stores resources in memory.
4. Actuator exposes process health at `/actuator/health`.

The target platform keeps this API boundary and adds durable storage, tenant isolation, booking transactions, and asynchronous notifications.

```text
src/main/java/com/resourcebooking
├── ResourceBookingApplication.java
└── resource
    ├── ResourceController.java
    ├── ResourceService.java
    ├── ResourceResponse.java
    ├── CreateResourceRequest.java
    └── UpdateResourceRequest.java
```

## Tech stack

| Layer | Current | Target |
| --- | --- | --- |
| API | Java 21, Spring Boot 4.2, Bean Validation | Same |
| Persistence | In-memory catalog | PostgreSQL, Flyway |
| Cache / coordination | — | Redis |
| Messaging | — | Apache Kafka |
| UI | — | React, TypeScript |
| Runtime | Local JVM | Docker, AWS |
| Quality | JUnit, MockMvc | Testcontainers, k6 |
| Operations | Spring Actuator | Prometheus, Grafana |

## Requirements

- Java 21
- macOS, Linux, or Windows with a terminal

The repository includes the Maven Wrapper, so a separate Maven install is not required.

## Run locally

```bash
git clone https://github.com/ARYoz/resource-booking.git
cd resource-booking
./mvnw spring-boot:run
```

The API starts on [http://localhost:8080](http://localhost:8080).

Confirm the process is healthy:

```bash
curl http://localhost:8080/actuator/health
```

Expected response:

```json
{"status":"UP"}
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## API

Base path: `/api/resources`

| Method | Path | Success | Failure |
| --- | --- | --- | --- |
| `GET` | `/api/resources` | `200` list | — |
| `GET` | `/api/resources/{id}` | `200` resource | `404` if missing |
| `POST` | `/api/resources` | `201` created resource | `400` if `name` or `type` is blank |
| `PUT` | `/api/resources/{id}` | `200` updated resource | `400` invalid body, `404` if missing |
| `DELETE` | `/api/resources/{id}` | `204` no content | `404` if missing |

### Create a resource

```bash
curl -i -X POST http://localhost:8080/api/resources \
  -H "Content-Type: application/json" \
  -d '{"name":"Room A","type":"room"}'
```

```json
{"id":1,"name":"Room A","type":"room"}
```

### List resources

```bash
curl http://localhost:8080/api/resources
```

### Get one resource

```bash
curl -i http://localhost:8080/api/resources/1
```

### Update a resource

```bash
curl -i -X PUT http://localhost:8080/api/resources/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Room B","type":"room"}'
```

### Delete a resource

```bash
curl -i -X DELETE http://localhost:8080/api/resources/1
```

Catalog data is currently held in memory and resets when the process stops.

## Tests

```bash
./mvnw test
```

The suite covers successful catalog operations, missing resources, and rejected blank names.

## Roadmap

1. Persist resources in PostgreSQL.
2. Add bookings and reject overlapping reservations.
3. Isolate data by organization.
4. Make concurrent booking of the same resource safe under load.
5. Add authentication, waitlists, notifications, and reporting.
