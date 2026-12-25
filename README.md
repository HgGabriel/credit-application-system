# Credit Application System

[![CI](https://github.com/HgGabriel/credit-application-system/actions/workflows/ci.yml/badge.svg)](https://github.com/HgGabriel/credit-application-system/actions/workflows/ci.yml)

REST API in Kotlin and Spring Boot to register customers, request credit and get an automatic analysis.
A credit is **approved** when its monthly installment fits in 30% of the customer's monthly income, and **rejected** otherwise.

## Stack

- Kotlin 1.9 and Spring Boot 3.2 (Web, Data JPA, Validation)
- H2 in memory with Flyway migrations
- BCrypt for passwords (`spring-security-crypto`)
- Swagger UI with springdoc-openapi
- JUnit 5, MockK and MockMvc for tests, GitHub Actions for CI

## Running locally

You need JDK 17 or newer.

```bash
cd credit-application-system
./gradlew bootRun
```

The API starts at `http://localhost:8080`.

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:credit_application_system_db`)

### With Docker

```bash
cd credit-application-system
docker build -t credit-application-system .
docker run -p 8080:8080 credit-application-system
```

The image runs the `demo` profile: data lives in memory and resets on every restart, and the H2 console is off.
`render.yaml` deploys the same image to Render's free plan, where the root URL opens Swagger UI.

## Endpoints

| Method | Path | What it does |
| --- | --- | --- |
| POST | `/api/customers` | Register a customer |
| GET | `/api/customers/{id}` | Find a customer |
| PATCH | `/api/customers/{id}` | Update name, income and address |
| DELETE | `/api/customers/{id}` | Delete a customer and their credits |
| POST | `/api/credits` | Request a credit, which is analysed on the spot |
| GET | `/api/credits?customerId={id}` | List the credits of a customer |
| GET | `/api/credits/{creditCode}?customerId={id}` | Find one credit of a customer |

### Example

```bash
curl -X POST localhost:8080/api/customers -H "Content-Type: application/json" -d '{
  "firstName": "Ana", "lastName": "Souza", "cpf": "28475934625",
  "email": "ana@example.com", "password": "12345678", "income": 5000,
  "zipCode": "01001-000", "street": "Rua Exemplo, 10"
}'

curl -X POST localhost:8080/api/credits -H "Content-Type: application/json" -d '{
  "creditValue": 12000, "dayFirstInstallment": "2027-01-14",
  "numberOfInstallments": 12, "customerId": 1
}'
```

Use a first installment date within the next 3 months. The second call answers with `"installmentValue": 1000.00` and `"status": "APPROVED"`, since 1,000 is below 30% of 5,000.

## Business rules

- CPF and email must be valid and unique (409 if already registered).
- Password with at least 8 characters, stored as a BCrypt hash and never returned.
- Credit: value above zero, 1 to 48 installments, first installment in the future and at most 3 months away.
- A credit code is only shown to the customer who owns it; anyone else gets 404.

Errors share one format:

```json
{
  "title": "Bad Request! Check the documentation",
  "timestamp": "2026-12-25T17:40:59.78",
  "status": 400,
  "exception": "BusinessException",
  "details": { "cause": "The first installment must be within 3 months" }
}
```

## Tests

```bash
cd credit-application-system
./gradlew test
```

39 tests: the credit rule on its own, the services with MockK, the repository with an H2 database, and every endpoint with MockMvc.
