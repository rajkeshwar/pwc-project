# Routing Service (POC)

Simple Spring Boot service that calculates a land route between two countries using the `cca3` codes and border data.

Build and run

```bash
mvn -DskipTests=false clean package
java -jar target/routing-service-0.0.1-SNAPSHOT.jar
# or
mvn spring-boot:run
```

How it works

- The service loads the country list and border data from `countries.json`.
- It builds an in-memory adjacency map keyed by each country's `cca3` code.
- When `/routing/{origin}/{destination}` is called, it runs a Breadth-First Search (BFS) over the border graph.
- BFS finds the shortest land route in terms of border crossings, so the first valid path returned is the minimal route.
- If origin/destination are invalid or no land route exists, the service returns HTTP 400.

Sample request

```bash
curl -sS http://localhost:8080/routing/CZE/ITA | jq
```

Expected response

```json
{ "route": ["CZE","AUT","ITA"] }
```

Run tests

```bash
mvn test
```

Notes
- The service attempts to download the full `countries.json` from the canonical repository; if unavailable it falls back to a small embedded `countries.json`.
