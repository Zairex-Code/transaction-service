# transaction-service

Microservicio reactivo que mantiene el **ledger de movimientos** (append-only) de todos los productos, y actúa como **consumidor Kafka** de eventos de dominio.

## Tecnologías
Java 17 · Spring Boot 3.4.2 · WebFlux (Netty) · RxJava 3 · MongoDB Reactive · Eureka Client · Config Client · Spring Kafka (consumidor) · MapStruct · Lombok · Springdoc OpenAPI.

## Prerrequisitos
- JDK 17.
- MongoDB en `localhost:27017` (base `transaction_db`).
- Eureka en `localhost:8761`.
- Kafka en `localhost:9092` (para consumir `debit-card-payments`).

```bash
export JAVA_HOME=$HOME/.jdks/temurin-17.0.20
export PATH=$JAVA_HOME/bin:$PATH
```

## Configuración
- Puerto: **8084**
- Variables de entorno:
  - `SPRING_DATA_MONGODB_URI` (default `mongodb://localhost:27017/transaction_db`)
  - `EUREKA_SERVER_URL`, `CONFIG_SERVER_URL`
  - `KAFKA_BOOTSTRAP_SERVERS` (default `localhost:9092`)

## Ejecutar
```bash
cd transaction-service
./mvnw spring-boot:run
```
Verificar: http://localhost:8084/webjars/swagger-ui/index.html

## Endpoints (`/api/v1/movements`)
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/` | Registrar movimiento |
| GET | `/product/{productId}` | Movimientos de un producto |
| GET | `/product/{productId}/latest/{limit}` | Últimos N movimientos |
| GET | `/` | Listar todos |

## Eventos (Kafka)
- **Consumidor** `debit-card-payments`: convierte el evento en un movimiento `WITHDRAWAL` sobre la cuenta debitada.

## Tests
```bash
./mvnw test     # 18 tests
./mvnw verify   # tests + cobertura (≥80%)
```

## Cobertura y SonarQube
- Reporte HTML: `target/site/jacoco/index.html` (`mvn test`). Cobertura: 93.9%.
- SonarQube: `./mvnw sonar:sonar` con `export SONAR_TOKEN=<token>` (config ya en el pom).

## Docker
```bash
docker build -t transaction-service .
docker run -p 8084:8084 -e EUREKA_SERVER_URL=http://host.docker.internal:8761/eureka transaction-service
```
