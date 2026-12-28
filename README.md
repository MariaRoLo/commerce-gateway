# Commerce Gateway

A small order platform, built in stages. The goal is an API gateway with OAuth2, service discovery and HTTPS in front of real business services.

| Stage | What | Status |
|---|---|---|
| 1 | Order service with hexagonal architecture | Done |
| 2 | API gateway and service discovery (Eureka) | Next |
| 3 | OAuth2 with Keycloak, permissions by role | Planned |
| 4 | HTTPS and Docker Compose for the whole platform | Planned |

**There is no authentication until stage 3**, so don't expose this to the internet yet.

## Order service

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> PAID
    PAID --> PREPARING
    PREPARING --> SHIPPED
    SHIPPED --> DELIVERED
    CREATED --> CANCELLED
    PAID --> CANCELLED
    PREPARING --> CANCELLED
```

The rules it enforces:

- A payment must match the order total exactly, in the same currency.
- An order can't ship without a tracking number.
- An order can't be cancelled once it has shipped. From there it is a return, not a cancellation.
- Cancelling a paid order marks it as needing a refund.
- Prices come from the catalog, never from the client, and are fixed when the order is placed.

### Structure

```
domain/            Order, Money, OrderStatus. Only the JDK.
application/       Use cases, and the ports they need. Only the domain.
adapter/in/web/    REST controller, errors as problem details
adapter/out/       JPA repository, price catalog
config/            Wires it together
```

Dependencies point inwards, and `ArchitectureTest` breaks the build if one doesn't.

### Decisions

**Why hexagonal here?** Because the order has rules worth protecting. They are tested without Spring or a database. For a CRUD with no rules, this would be too many files for no benefit.

**Why separate `Order` and `OrderEntity`?** JPA wants an empty constructor and mutable fields. The domain wants the opposite. The cost is a mapping to maintain.

**Why one endpoint per operation?** With `PUT {"status": "SHIPPED"}` the client decides the state. With `POST /shipment` it asks, and the order decides.

**What if two requests change the same order?** The version read with the order is checked when saving. If someone else saved first, the second request gets a `409` instead of overwriting.

## Run it

Needs Java 17+ and Maven. It uses in-memory H2, so data is lost on restart.

```bash
mvn verify
mvn -pl order-service spring-boot:run
```

```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": "customer-1", "items": [{"sku": "BACKPACK-01", "quantity": 1}]}'
```

For PostgreSQL, set `SPRING_PROFILES_ACTIVE=postgres`, `DB_URL`, `DB_USER` and `DB_PASSWORD`.

| Method | Path | Body |
|---|---|---|
| POST | `/api/orders` | `customerId`, `items[{sku, quantity}]` |
| GET | `/api/orders/{id}` | |
| POST | `/api/orders/{id}/payment` | `amount`, `currency` |
| POST | `/api/orders/{id}/preparation` | |
| POST | `/api/orders/{id}/shipment` | `trackingNumber` |
| POST | `/api/orders/{id}/delivery` | |
| POST | `/api/orders/{id}/cancellation` | `reason` |

Demo SKUs: `BACKPACK-01`, `BOTTLE-01`, `UMBRELLA-01`.

| Status | When |
|---|---|
| 400 | Malformed input |
| 404 | The order doesn't exist |
| 409 | The order's state doesn't allow it, or someone else changed it first |
| 422 | A business rule was broken |
