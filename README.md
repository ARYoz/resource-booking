# Resource Booking

Multi-tenant SaaS for reserving rooms, equipment, and facilities without double-booking.

Clinics, schools, sports centers, and other organizations can use Resource Booking to publish bookable assets, accept reservations, and keep occupancy consistent when many users request the same resource at once. The current release ships a PostgreSQL-backed resource catalog, organizations, and a booking API that rejects overlapping reservations. Authentication and tenant access control are the next platform milestones.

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

A **booking** occupies one resource for a half-open time window. The start must be before the end. Two bookings conflict when each starts before the other ends. Adjacent windows, such as 10:00–11:00 and 11:00–12:00, are allowed.

### Platform capabilities

| Capability | Status |
| --- | --- |
| Resource catalog API: create, list, get, update, delete | Available |
| Request validation and HTTP status contracts | Available |
| Automated API tests | Available |
| Health endpoint | Available |
| PostgreSQL persistence | Available |
| Bookings with conflict prevention | Available |
| Organizations and resource ownership | Available |
| Organization isolation / multi-tenancy | Planned |
| Concurrent booking control for the same resource | Planned |
| Authentication and role-based access | Planned |
| Waitlists, notifications, reporting, audit logs | Planned |

![Domain model](docs/architecture/domain-model.png)

## Architecture

The current service is a Spring Boot API with a controller / service / repository split:

1. The client calls `/api/organizations`, `/api/resources`, or `/api/bookings`.
2. The controller validates input and maps HTTP status codes.
3. The service applies catalog, ownership, and occupancy rules.
4. Spring Data JPA persists organizations, resources, and bookings in PostgreSQL.
5. Actuator exposes process health at `/actuator/health`.

The target platform keeps this API boundary and adds authenticated tenant isolation, booking transactions under concurrent load, and asynchronous notifications.

```text
src/main/java/com/resourcebooking
├── ResourceBookingApplication.java
├── organization
│   ├── Organization.java
│   ├── OrganizationRepository.java
│   ├── OrganizationController.java
│   ├── OrganizationService.java
│   ├── OrganizationResponse.java
│   └── CreateOrganizationRequest.java
├── resource
│   ├── Resource.java
│   ├── ResourceRepository.java
│   ├── ResourceController.java
│   ├── ResourceService.java
│   ├── ResourceResponse.java
│   ├── CreateResourceRequest.java
│   └── UpdateResourceRequest.java
└── booking
    ├── Booking.java
    ├── BookingRepository.java
    ├── BookingController.java
    ├── BookingService.java
    ├── BookingResponse.java
    ├── CreateBookingRequest.java
    └── BookingExceptionHandler.java
```

## Tech stack

| Layer | Current | Target |
| --- | --- | --- |
| API | Java 21, Spring Boot 4.2, Bean Validation | Same |
| Persistence | PostgreSQL 16, Spring Data JPA | PostgreSQL, Flyway |
| Cache / coordination | — | Redis |
| Messaging | — | Apache Kafka |
| UI | — | React, TypeScript |
| Runtime | Local JVM, Docker for PostgreSQL | Docker, AWS |
| Quality | JUnit, MockMvc | Testcontainers, k6 |
| Operations | Spring Actuator | Prometheus, Grafana |

## Requirements

- Java 21
- Docker
- PostgreSQL 16 reachable at `localhost:5432`
- macOS, Linux, or Windows with a terminal

The repository includes the Maven Wrapper, so a separate Maven install is not required.

## Run locally

Start PostgreSQL:

```bash
docker volume create resource-booking-pgdata
docker run -d \
  --name resource-booking-db \
  --restart unless-stopped \
  -e POSTGRES_USER=resourcebooking \
  -e POSTGRES_PASSWORD=resourcebooking \
  -e POSTGRES_DB=resourcebooking \
  -p 5432:5432 \
  -v resource-booking-pgdata:/var/lib/postgresql/data \
  postgres:16
```

Create the schema once:

```sql
CREATE TABLE organization (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE resource (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    organization_id BIGINT NOT NULL REFERENCES organization(id)
);

CREATE TABLE booking (
    id BIGSERIAL PRIMARY KEY,
    resource_id BIGINT NOT NULL REFERENCES resource(id),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL
);
```

Then start the API:

```bash
git clone https://github.com/ARYoz/resource-booking.git
cd resource-booking
./mvnw spring-boot:run
```

The API starts on [http://localhost:8080](http://localhost:8080). Local connection settings live in `src/main/resources/application.properties`.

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

### Organizations

Base path: `/api/organizations`

| Method | Path | Success | Failure |
| --- | --- | --- | --- |
| `GET` | `/api/organizations` | `200` list | — |
| `GET` | `/api/organizations/{id}` | `200` organization | `404` if missing |
| `GET` | `/api/organizations/{id}/resources` | `200` resources for that organization | `404` if the organization is missing |
| `POST` | `/api/organizations` | `201` created organization | `400` if `name` is blank |

#### Create an organization

```bash
curl -i -X POST http://localhost:8080/api/organizations \
  -H "Content-Type: application/json" \
  -d '{"name":"North Clinic"}'
```

```json
{"id":1,"name":"North Clinic"}
```

#### List resources for one organization

```bash
curl http://localhost:8080/api/organizations/1/resources
```

### Resources

Base path: `/api/resources`

| Method | Path | Success | Failure |
| --- | --- | --- | --- |
| `GET` | `/api/resources` | `200` list | — |
| `GET` | `/api/resources/{id}` | `200` resource | `404` if missing |
| `POST` | `/api/resources` | `201` created resource | `400` if `name` or `type` is blank, `404` if the organization is missing |
| `PUT` | `/api/resources/{id}` | `200` updated resource | `400` invalid body, `404` if missing |
| `DELETE` | `/api/resources/{id}` | `204` no content | `404` if missing |

#### Create a resource

```bash
curl -i -X POST http://localhost:8080/api/resources \
  -H "Content-Type: application/json" \
  -d '{"organizationId":1,"name":"Room A","type":"room"}'
```

```json
{"id":1,"organizationId":1,"name":"Room A","type":"room"}
```

#### List resources

```bash
curl http://localhost:8080/api/resources
```

#### Get one resource

```bash
curl -i http://localhost:8080/api/resources/1
```

#### Update a resource

```bash
curl -i -X PUT http://localhost:8080/api/resources/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Room B","type":"room"}'
```

#### Delete a resource

```bash
curl -i -X DELETE http://localhost:8080/api/resources/1
```

### Bookings

Base path: `/api/bookings`

| Method | Path | Success | Failure |
| --- | --- | --- | --- |
| `GET` | `/api/bookings` | `200` list | — |
| `GET` | `/api/bookings/{id}` | `200` booking | `404` if missing |
| `POST` | `/api/bookings` | `201` created booking | `400` invalid window or body, `404` if the resource is missing, `409` if the resource is already booked |
| `DELETE` | `/api/bookings/{id}` | `204` no content | `404` if missing |

#### Create a booking

```bash
curl -i -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"resourceId":1,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}'
```

```json
{"id":1,"resourceId":1,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}
```

A second request for the same resource and overlapping window returns `409 Conflict`.

#### List bookings

```bash
curl http://localhost:8080/api/bookings
```

#### Get one booking

```bash
curl -i http://localhost:8080/api/bookings/1
```

#### Cancel a booking

```bash
curl -i -X DELETE http://localhost:8080/api/bookings/1
```

Catalog and booking data persist in PostgreSQL across process restarts.

## Tests

Tests run against the local PostgreSQL database and clear catalog rows between cases.

```bash
./mvnw test
```

The suite covers organization creation and lookup, resources owned by an organization, catalog operations, missing resources, rejected blank names, booking creation, booking listing, booking lookup, booking cancellation, invalid time windows, missing resources, overlapping reservations, adjacent bookings, and zero-length windows.

## Roadmap

1. Add authentication and enforce tenant access control.
2. Make concurrent booking of the same resource safe under load.
3. Add waitlists, notifications, and reporting.
