# AGENTS.md - Partner Service (Servico Parceiro)

## Project Purpose
Mock partner service providing two contract-based APIs for freight quoting and price adjustments. Used as a consumer-driven contract testing example in Spring Cloud Contract ecosystem. Service operates as independent mock with pre-configured customer data.

## Architecture Overview

### Core Components
- **Frete (Freight) Service**: `ControladorFrete` - Returns shipping quotes via `/api/cotacao?cliente=<email>`
- **Precificacao (Pricing) Service**: `ControladorPrecificacao` - Returns price multipliers via `/api/ajuste?cliente=<email>`
- Both controllers use identical pattern: static `Map<String, BigDecimal>` lookup tables with three known customers (joao@alura.com, maria@alura.com, pedro@alura.com)
- Default values for unknown clients: `25.50` frete, `1.00` ajuste

### Data Flow
1. HTTP GET request with `cliente` query parameter
2. Validation: Parameter required, cannot be null/blank (returns 400 Bad Request)
3. Lookup in customer map
4. Return BigDecimal as JSON number or default value

## Testing & Contracts

### Spring Cloud Contract Integration
- **Framework**: Spring Cloud Contract v4.2.0 with JUnit 5
- **Contract Language**: Groovy DSL in `src/test/resources/contracts/{frete,precificacao}/`
- **Pattern**: 6 contracts total - 3 per service (joao, maria, pedro scenarios)
- **Test Generation**: Contracts automatically generate test classes in `target/generated-test-sources/`
- **Base Setup**: `BaseContractTest` extends all generated tests, configures RestAssuredMockMvc

### When Adding New Contracts
1. Create `.groovy` file in `src/test/resources/contracts/{service-name}/`
2. Use pattern from existing contracts: regex for consumer (request), exact value for producer (response)
3. Define request method/path + query parameters
4. Define response status + body + Content-Type header
5. Maven build auto-generates corresponding `Test` class under `target/generated-test-sources/`
6. Generated tests inherit from `BaseContractTest.java`

### Example Contract Pattern
```groovy
// Request side: use regex to allow flexibility
parameter('cliente': $(consumer(regex('joao@alura\\.com')), producer('joao@alura.com')))
// Response side: exact BigDecimal as string
body("25.50")
// Always set Content-Type
headers { header 'Content-Type', 'application/json' }
```

## Build & Deployment

### Maven Build Process
```bash
mvn clean install          # Full build with tests
mvn spring-boot:run        # Run locally (port=0 = random)
mvn clean package          # Build JAR (goes to target/)
```

### Build Artifacts
- **Main JAR**: `target/servico-parceiro-0.0.1-SNAPSHOT.jar`
- **Stubs JAR**: `target/servico-parceiro-0.0.1-SNAPSHOT-stubs.jar` (for consumer testing)
- **Generated Tests**: `target/generated-test-sources/contracts/br/com/alura/servicoparceiro/` (auto-created, don't edit)

### Docker Deployment
- Uses `eclipse-temurin:25-jre` (Java 25 runtime)
- Build requirement: Must run `mvn clean package` before Docker build
- Application runs on port 8080 inside container (randomized during tests via `server.port=0`)

## Project-Specific Conventions

### Naming Conventions
- **Controllers**: `Controlador{ServiceName}.java` (Portuguese naming - preserve this pattern)
- **Package**: Always `br.com.alura.servicoparceiro`
- **Contract files**: kebab-case describing scenario + target customer (e.g., `cotacaoFreteJoao.groovy`)

### Financial Data Handling
- Use `BigDecimal` for all monetary values (never float/double)
- Serialize directly as JSON numbers (framework handles automatically)
- Reference data: Hard-coded in static `final Map` in each controller

### API Design Pattern
- Both endpoints follow GET with query parameter pattern
- Parameter validation: Check for null/blank before lookup
- Error responses: Return 400 with JSON error object `{"erro": "message"}`
- Success responses: Return 200 with Content-Type: application/json

### Environment Configuration
- `application.properties`: Minimal - only port (0 = random for testing), app name, API docs paths
- API docs auto-generated at `/api-docs` (JSON) and `/swagger-ui.html` (UI) via SpringDoc
- No database, no external service calls, no security config needed

## Integration Points & External Dependencies

### Spring Cloud Contract Ecosystem
- Generates consumer stubs in stubs JAR for other services to test against
- Test base class pattern ensures all contract tests run in SpringBootTest context
- Maven plugin auto-discovers contracts during build

### Key Dependencies
- `spring-cloud-contract-verifier`: Contract verification + test generation
- `rest-assured spring-mock-mvc`: Integration testing without HTTP layer
- `springdoc-openapi-starter-webmvc-ui`: OpenAPI/Swagger documentation

## Critical Developer Workflows

### Adding a New Customer
1. Update map in appropriate controller: `ControladorFrete` or `ControladorPrecificacao`
   ```java
   "newcustomer@alura.com", new BigDecimal("XX.XX")
   ```
2. Create corresponding Groovy contract file with scenario name
3. Run `mvn clean install` - tests auto-generate and validate new scenario

### Debugging Contract Test Failures
1. Check generated test class in `target/generated-test-sources/contracts/`
2. Run `mvn test -Dtest=FreteTest` or `mvn test -Dtest=PrecificacaoTest`
3. Verify contract Groovy syntax matches response body format
4. Note: Generated tests inherit `BaseContractTest.setUp()` - RestAssuredMockMvc already configured

### Building for Deployment
1. `mvn clean package` - Creates both main and stubs JAR
2. Verify stubs JAR exists: `target/servico-parceiro-0.0.1-SNAPSHOT-stubs.jar`
3. Docker build can then reference main JAR (port 8080 exposed, not random)

### Testing Against Generated Contracts
- Run `mvn test` - Executes all generated contract tests
- Report: Check `target/surefire-reports/` for test results XML
- Contracts in contracts folders provide dual perspective: consumer (client expectations) + producer (server implementation)

## File Organization

- **Controllers**: `src/main/java/br/com/alura/servicoparceiro/`
- **Contracts**: `src/test/resources/contracts/{frete,precificacao}/` (Groovy DSL)
- **Test Base**: `src/test/java/br/com/alura/servicoparceiro/BaseContractTest.java`
- **Generated Tests**: `target/generated-test-sources/contracts/` (auto-created by Maven plugin)
- **Config**: `src/main/resources/application.properties` (minimal, don't over-configure)

