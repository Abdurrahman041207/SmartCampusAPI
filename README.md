## Module: 5COSC022W Client-Server Architectures

## Coursework: Smart Campus Sensor & Room Management API

## Student Name: Mohamed Rushdi Abdur Rahmna

## Student ID: 20242118/ w2153328

# Project Overview

The Smart Campus API is a robust, highly available RESTful web service designed to manage university campus infrastructure. It acts as the centralized backend for tracking physical rooms across the campus and monitoring the diverse array of sensors deployed within them (such as Temperature, CO2, and Occupancy sensors). The system also manages historical telemetry data, allowing clients to record and retrieve sensor readings dynamically.

This project is built strictly using the JAX-RS (Jakarta RESTful Web Services) specification without external frameworks like Spring Boot. To adhere to the project constraints and ensure high performance, it relies entirely on a custom, thread-safe, in-memory singleton data store utilizing ConcurrentHashMap and CopyOnWriteArrayList rather than an external database.

# Technology Stack

- Java: JDK 21( as specified in pom.xml)

- Build Tool: Maven

- Framework: JAX-RS / Jakarta REST

- Deployment Target: Payara Server

- Data Storage: In-memory collections only (ConcurrentHashMap, CopyOnWriteArrayList)

# Base URL

```bash
http://localhost:8080/SmartCampusAPI/api/v1
```

# How To Build And Run

- Clone the repository to your local machine: git clone [GitHub URL]

- Open the project folder in NetBeans IDE.

- Ensure a Jakarta EE compatible server (e.g., GlassFish or Payara) is configured in the IDE.

- Right-click the project in NetBeans and select Clean and Build (this runs mvn clean package).

- Right-click the project and select Run to deploy it to the server.

- Open the discovery endpoint in your browser or Postman: `http://localhost:8080/SmartCampusAPI/api/v1`

# Sample curl Commands

1. Discovery endpoint

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1
```

2. Create a room

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LIB-301","name":"Library Quiet Study","capacity":50,"sensorIds":[]}'
```

3. Get all rooms

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms
```

4. Get a specific room

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms/LIB-301
```

5. Try to create a sensor with an invalid linked room (expected 422)

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-999","type":"Temperature","status":"ACTIVE","currentValue":21.0,"roomId":"NO-SUCH-ROOM"}'
```

6. Create a valid sensor linked to an existing room

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-001","type":"Temperature","status":"ACTIVE","currentValue":22.5,"roomId":"LIB-301"}'
```

7. Get all sensors filtered by type

```bash
curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=Temperature"
```

8. Add a reading for an active sensor

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"id":"R-1001","timestamp":1713884400000,"value":22.5}'
```

9. Get reading history for a sensor

```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-001/readings
```

10. Try to delete a room that still has sensors assigned (expected 409)

```bash
curl -X DELETE http://localhost:8080/SmartCampusAPI/api/v1/rooms/LIB-301
```

11. Create a maintenance sensor

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-001","type":"CO2","status":"MAINTENANCE","currentValue":0.0,"roomId":"LIB-301"}'
```

12. Try to add a reading to a maintenance sensor (expected 403)

```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/CO2-001/readings \
  -H "Content-Type: application/json" \
  -d '{"id":"R-2001","timestamp":1713884500000,"value":450.0}'
```

# Report Answers

## Part 1.1 Project & Application Configuration

> **Question**
>
> In your report, explain the default lifecycle of a JAX-RS Resource class.  
> Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton?  
> Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.

**Answer:**

By default, JAX-RS resource classes follow a **per-request lifecycle**, meaning a new instance is created for every incoming HTTP request.

This design ensures statelessness at the resource level, but it also means that any data stored inside a resource instance is temporary and lost after the response is sent. Therefore, resource classes cannot be used to maintain shared application state.

To manage shared data safely, a **Singleton DataStore** must be used. Since multiple requests are handled concurrently, this shared storage must be thread-safe. Using structures such as `ConcurrentHashMap` ensures that concurrent read/write operations do not lead to race conditions, data corruption, or runtime exceptions.

---

## Part 1.2 The “Discovery” Endpoint

> **Question**
>
> Why is the provision of “Hypermedia” (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)?  
> How does this approach benefit client developers compared to static documentation?

**Answer:**

Hypermedia (HATEOAS) embeds navigational links directly within API responses, allowing clients to dynamically discover available actions and resources.

This reduces reliance on static documentation and prevents tight coupling between client and server. Instead of hardcoding endpoint URLs, clients can follow links provided in responses, making the system more flexible and resilient to backend changes.

---

## Part 2.1 Room Resource Implementation

> **Question**
>
> When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects?  
> Consider network bandwidth and client-side processing.

**Answer:**

Returning only IDs minimizes payload size, reducing network bandwidth usage and improving performance for large datasets. However, it forces clients to make additional requests to retrieve full details, leading to the **N+1 request problem**.

Returning full objects increases payload size but allows clients to access all required data in a single request, reducing overall network calls and improving usability in many scenarios.

---

## Part 2.2 Room Deletion & Safety Logic

> **Question**
>
> Is the DELETE operation idempotent in your implementation?  
> Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.

**Answer:**

Yes, the DELETE operation is idempotent.

When a room is deleted, the first request removes the resource and returns a success response (e.g., `204 No Content`). If the same DELETE request is sent again, the resource is already absent, so the server state remains unchanged.

The API still returns a valid response, ensuring that repeated identical requests do not produce different outcomes, which satisfies idempotency.

---

## Part 3.1 Sensor Resource & Integrity

> **Question**
>
> We explicitly use the `@Consumes(MediaType.APPLICATION_JSON)` annotation on the POST method.  
> Explain the technical consequences if a client attempts to send data in a different format, such as `text/plain` or `application/xml`.  
> How does JAX-RS handle this mismatch?

**Answer:**

The `@Consumes(MediaType.APPLICATION_JSON)` annotation restricts the endpoint to accept only JSON payloads.

If a client sends data in an unsupported format such as `text/plain` or `application/xml`, JAX-RS automatically rejects the request before it reaches the resource method and returns an **HTTP 415 Unsupported Media Type** response.

This enforces strict API contracts and reduces the need for manual validation logic.

---

## Part 3.2 Filtered Retrieval & Search

> **Question**
>
> You implemented this filtering using `@QueryParam`. Contrast this with an alternative design where the type is part of the URL path (e.g., `/api/v1/sensors/type/CO2`).  
> Why is the query parameter approach generally considered superior for filtering and searching collections?

**Answer:**

Query parameters are more suitable for filtering because they are optional and flexible. Clients can include or omit them without changing the endpoint structure.

In contrast, path parameters imply a fixed hierarchy and make filtering rigid. Query parameters also allow multiple filters to be combined easily (e.g., `?type=CO2&status=ACTIVE`), making the API more scalable and easier to extend.

---

## Part 4.1 Sub-Resource Locator Pattern

> **Question**
>
> Discuss the architectural benefits of the Sub-Resource Locator pattern.  
> How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., `sensors/{id}/readings/{rid}`) in one massive controller class?

**Answer:**

The Sub-Resource Locator pattern improves modularity by delegating nested resource handling to dedicated classes.

Instead of placing all logic in a single large controller, responsibilities are split into smaller, focused components. This prevents the creation of a “God class” and makes the codebase easier to maintain, test, and extend.

It also aligns with the Single Responsibility Principle and keeps complex nested logic isolated.

---

## Part 5.2 Dependency Validation (422)

> **Question**
>
> Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?

**Answer:**

HTTP 422 is more accurate because the request itself is structurally valid, but contains semantically incorrect data.

In this case, the JSON payload is well-formed, but the referenced resource (e.g., `roomId`) does not exist. A 404 implies the endpoint itself is missing, whereas 422 correctly indicates that the server understands the request but cannot process it.

---

## Part 5.4 Global Safety Net (500)

> **Question**
>
> From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers.  
> What specific information could an attacker gather from such a trace?

**Answer:**

Exposing stack traces is a serious security risk because it reveals internal implementation details such as class names, package structures, frameworks, and execution flow.

Attackers can use this information to identify vulnerabilities, target specific components, and craft more effective exploits. A global exception handler prevents this by returning sanitized error responses.

---

## Part 5.5 Logging Filters

> **Question**
>
> Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting `Logger.info()` statements inside every single resource method?

**Answer:**

JAX-RS filters centralize cross-cutting concerns like logging, ensuring that all requests and responses are consistently handled in one place.

This avoids repetitive code, reduces the risk of missing logging in certain endpoints, and keeps business logic clean and focused. It also makes the system easier to maintain and extend.
