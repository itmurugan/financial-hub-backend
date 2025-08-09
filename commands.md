# Financial Hub AI Backend - Commands

## Development Commands

### Build & Run
```bash
# Build the application
./mvnw clean compile

# Run the application (dev profile with H2)
./mvnw spring-boot:run

# Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Package the application
./mvnw clean package

# Run the packaged jar
java -jar target/financial-hub-ai-0.0.1-SNAPSHOT.jar
```

### Testing
```bash
# Run all tests
./mvnw test

# Run tests with coverage
./mvnw clean test jacoco:report

# Run only unit tests
./mvnw test -Dtest="*Test"

# Run only integration tests
./mvnw test -Dtest="*IT"

# Run specific test class
./mvnw test -Dtest=TransactionServiceTest
```

### Database
```bash
# Access H2 console (dev profile)
# Navigate to: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:testdb
# Username: sa
# Password: (leave empty)

# Run Flyway migrations manually
./mvnw flyway:migrate

# Clean database (dev only)
./mvnw flyway:clean

# Check migration status
./mvnw flyway:info
```

### Docker Commands
```bash
# Build Docker image
docker build -t financial-hub-ai .

# Run with Docker Compose
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop services
docker-compose down

# Remove volumes (reset database)
docker-compose down -v
```

### Development Tools
```bash
# Format code
./mvnw spotless:apply

# Check code style
./mvnw spotless:check

# Generate MapStruct mappers
./mvnw compile

# Start application in debug mode
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

### API Documentation
```bash
# Access Swagger UI
http://localhost:8080/swagger-ui.html

# Access API docs JSON
http://localhost:8080/api-docs

# Access application health
http://localhost:8080/actuator/health
```

### Environment Variables
```bash
# Required for production
export GEMINI_API_KEY="your-gemini-api-key"
export DB_HOST="localhost"
export DB_PORT="5432"
export DB_NAME="financialhub"
export DB_USERNAME="financialhub"
export DB_PASSWORD="your-password"

# Optional
export SPRING_PROFILES_ACTIVE="prod"
export SERVER_PORT="8080"
```

## API Endpoints

### Transactions
- `GET /api/transactions` - Get all transactions (paginated)
- `GET /api/transactions/{id}` - Get transaction by ID
- `POST /api/transactions` - Create new transaction
- `PUT /api/transactions/{id}` - Update transaction
- `DELETE /api/transactions/{id}` - Delete transaction
- `GET /api/transactions/search?q={term}` - Search transactions
- `GET /api/transactions/filter?startDate=&endDate=&type=` - Filter transactions
- `GET /api/transactions/totals?type=&startDate=&endDate=` - Get totals

### Categories
- `GET /api/categories` - Get all categories
- `GET /api/categories/{id}` - Get category by ID
- `GET /api/categories/type/{type}` - Get categories by type
- `POST /api/categories` - Create new category
- `PUT /api/categories/{id}` - Update category
- `DELETE /api/categories/{id}` - Delete category

### File Upload
- `POST /api/files/upload` - Upload file for processing
- `GET /api/files/{id}/status` - Check file processing status

### Health
- `GET /api/health` - Application health check
- `GET /actuator/health` - Spring Actuator health