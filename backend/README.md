# Backend - Insurance Sales Platform

Spring Boot 3.x backend application with multi-module architecture.

## Architecture

### Multi-Module Structure

```
backend/
├── backend-core/          # Domain models, entities, DTOs
├── backend-repository/    # Data access layer (Spring Data JPA)
├── backend-service/       # Business logic layer
└── backend-api/          # REST API and main application
```

### Technology Stack

- **Framework**: Spring Boot 3.2.2
- **Java**: 17+
- **Build Tool**: Maven
- **Database**: PostgreSQL with PGVector
- **AI Integration**: Spring AI with OpenAI
- **Security**: Spring Security with JWT
- **Documentation**: Springdoc OpenAPI
- **Monitoring**: Spring Actuator + Prometheus

## Module Dependencies

```
backend-api
  ├── backend-service
  │     ├── backend-repository
  │     │     └── backend-core
  │     └── backend-core
  └── backend-core
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 15+ with PGVector extension running
- OpenAI API key

### Build the Project

```bash
cd backend
mvn clean install
```

### Run the Application

```bash
# Using Maven
mvn spring-boot:run -pl backend-api

# Or using the JAR
java -jar backend-api/target/backend-api-0.2.0.jar
```

### Configuration

Copy `.env.example` to `.env` in the root directory and configure:

```env
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=insurance_platform
DB_USER=postgres
DB_PASSWORD=postgres

# OpenAI
OPENAI_API_KEY=your-api-key-here

# JWT
JWT_SECRET=your-secret-key-here
```

## API Documentation

Once the application is running, access:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## Module Details

### backend-core

Contains:
- **Entities**: JPA entity classes mapped to database tables
- **Enums**: Type-safe enumerations for statuses, roles, etc.
- **DTOs**: Data Transfer Objects for API responses
- **Base Classes**: Common base entity with audit fields

Key Entities:
- `User`: System users (admin, manager, agent)
- `Lead`: Prospect information
- `Product`: Insurance products with vector embeddings
- `ProductCategory`: Product categorization
- `CallSchedule`: AI voice call scheduling
- `Recommendation`: AI-generated product recommendations

### backend-repository

Contains:
- **JPA Repositories**: Spring Data repositories for all entities
- **Custom Queries**: Complex query methods
- **Vector Search**: PGVector similarity search for RAG

Key Repositories:
- `UserRepository`
- `LeadRepository`
- `ProductRepository` (with vector search)
- `ProductCategoryRepository`

### backend-service

Will contain:
- Business logic services
- AI integration services (OpenAI chat, embeddings)
- Email service
- Call orchestration service
- Recommendation engine

### backend-api

Contains:
- **REST Controllers**: API endpoints
- **Security Configuration**: JWT authentication
- **Exception Handling**: Global error handling
- **Main Application**: Spring Boot entry point

## Database Integration

### Connection

The application uses HikariCP for connection pooling with the following settings:

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
```

### Schema Management

- **Strategy**: `validate` in production, `update` in development
- **Migrations**: Manual SQL scripts in `database/schema.sql`
- **No Auto-DDL**: Schema is managed separately for safety

## Spring AI Integration

### OpenAI Configuration

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        model: gpt-4-turbo-preview
      embedding:
        model: text-embedding-3-small
```

### Usage

```java
@Autowired
private ChatClient chatClient;

@Autowired
private EmbeddingClient embeddingClient;
```

## Security

### JWT Authentication

- Token-based authentication
- Configurable expiration (default: 24 hours)
- Role-based access control (ADMIN, MANAGER, AGENT)

### Endpoints

- Public: `/api/auth/**`
- Protected: All other endpoints require authentication

## Vector Search (RAG)

### Product Embeddings

Products are embedded using OpenAI's `text-embedding-3-small` model (1536 dimensions).

### Similarity Search

```java
productRepository.findSimilarProducts(queryEmbedding, limit);
```

Uses cosine similarity with PGVector's `<=>` operator.

## Testing

### Run Tests

```bash
mvn test
```

### Test Structure

```
src/test/java/
├── repository/    # Repository integration tests
├── service/       # Service unit tests
└── api/          # API integration tests
```

## Build and Deployment

### Build JAR

```bash
mvn clean package -DskipTests
```

Output: `backend-api/target/backend-api-0.2.0.jar`

### Run with Profile

```bash
# Development
java -jar -Dspring.profiles.active=dev backend-api.jar

# Production
java -jar -Dspring.profiles.active=prod backend-api.jar
```

### Docker Build

```bash
# From backend directory
docker build -t insurance-platform-api:0.2.0 .
```

## Monitoring and Health

### Actuator Endpoints

- **Health**: http://localhost:8080/actuator/health
- **Metrics**: http://localhost:8080/actuator/metrics
- **Prometheus**: http://localhost:8080/actuator/prometheus

## Logging

### Configuration

```yaml
logging:
  level:
    com.insurance.platform: INFO
    org.hibernate.SQL: DEBUG  # Development only
```

### Log Files

- Location: `./logs/application.log`
- Rotation: Handled by logback

## Common Commands

```bash
# Clean build
mvn clean install

# Skip tests
mvn clean install -DskipTests

# Run specific module
mvn spring-boot:run -pl backend-api

# Update dependencies
mvn versions:display-dependency-updates

# Format code
mvn spotless:apply
```

## Troubleshooting

### Database Connection Issues

1. Verify PostgreSQL is running: `docker-compose ps`
2. Check connection settings in application.yml
3. Verify PGVector extension: `SELECT * FROM pg_extension WHERE extname = 'vector';`

### Build Failures

1. Clean Maven cache: `mvn dependency:purge-local-repository`
2. Update dependencies: `mvn clean install -U`
3. Check Java version: `java -version` (must be 17+)

### API Not Starting

1. Check port 8080 is available
2. Verify all environment variables are set
3. Check logs in `logs/application.log`

## Next Steps

1. Implement service layer classes
2. Create REST controllers for Lead and Product management
3. Implement JWT authentication
4. Add AI voice integration
5. Create recommendation engine
6. Implement email service

## Contributing

See main project README for contribution guidelines.
