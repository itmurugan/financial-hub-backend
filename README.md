# Financial Hub AI Backend

A comprehensive financial management backend service built with Spring Boot 3.3+ and Java 21, featuring AI-powered transaction extraction and categorization using Google Gemini API.

## Features

- **Transaction Management**: Full CRUD operations for financial transactions
- **AI-Powered Processing**: Automatic extraction from PDFs, CSVs, and images using Gemini AI
- **Smart Categorization**: Intelligent categorization of transactions
- **Multi-format Support**: Process PDFs, CSVs, text files, and images
- **RESTful API**: Complete REST API with OpenAPI documentation
- **Database Support**: H2 for development, PostgreSQL for production
- **Async Processing**: Background file processing with thread pools
- **Comprehensive Testing**: Unit and integration tests with high coverage
- **CI/CD Pipeline**: GitHub Actions for automated testing and deployment
- **Docker Support**: Containerized deployment with Docker Compose

## Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker & Docker Compose (optional)
- Google Gemini API key

### Local Development
```bash
# Clone the repository
git clone <repository-url>
cd financial-hub-backend

# Set environment variables
export GEMINI_API_KEY="your-gemini-api-key"

# Run the application (uses H2 database)
./mvnw spring-boot:run

# Access the application
curl http://localhost:8080/api/health
```

### Docker Deployment
```bash
# Set environment variables
export GEMINI_API_KEY="your-gemini-api-key"

# Start all services
docker-compose up -d

# Check logs
docker-compose logs -f app
```

## API Documentation

Once running, access the interactive API documentation at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## Database Access

### Development (H2)
- **Console**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (empty)

### Production (PostgreSQL)
- **Host**: localhost:5432
- **Database**: financialhub
- **Username**: financialhub

## Configuration

The application supports multiple profiles:
- **dev**: H2 in-memory database, debug logging
- **prod**: PostgreSQL database, optimized logging

### Environment Variables
```bash
# Required
GEMINI_API_KEY=your-gemini-api-key

# Database (production)
DB_HOST=localhost
DB_PORT=5432
DB_NAME=financialhub
DB_USERNAME=financialhub
DB_PASSWORD=your-password

# Optional
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080
```

## Architecture

```
src/
├── main/java/com/financialhub/
│   ├── config/          # Configuration classes
│   ├── controller/      # REST controllers
│   ├── service/         # Business logic
│   ├── repository/      # Data access layer
│   ├── entity/          # JPA entities
│   ├── dto/             # Data transfer objects
│   ├── mapper/          # MapStruct mappers
│   ├── exception/       # Exception handling
│   └── ai/              # AI integration
└── resources/
    ├── db/migration/    # Flyway migrations
    └── application.yml  # Configuration
```

## Testing

```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

## Future Enhancements

### Option B: Alternative Technologies

#### Database & Migration
- **Liquibase**: Replace Flyway with Liquibase for more advanced database change management
  - XML/YAML-based migrations
  - Rollback capabilities
  - Database diff generation
  - Better enterprise features

#### Caching Layer
- **Redis Integration**: Add Redis for caching and session management
  - Transaction result caching
  - File processing status caching
  - User session management
  - Rate limiting storage

#### AI Provider Alternatives
- **OpenAI API**: Alternative to Gemini for document processing
  - GPT-4 Vision for image processing
  - Structured output mode
  - Function calling capabilities
  - Better cost optimization

#### Build System
- **Gradle**: Replace Maven with Gradle for better build performance
  - Incremental builds
  - Build cache
  - Better dependency management
  - Custom task creation

### Option C: Enhanced Features

#### Authentication & Authorization
- **OAuth2 Integration**: Secure authentication with Google/GitHub/Microsoft
  - JWT token management
  - Role-based access control (RBAC)
  - API key management
  - Multi-tenant support

#### Real-time Features
- **WebSocket Integration**: Real-time updates for file processing
  - Live file processing status
  - Real-time transaction updates
  - Push notifications
  - Live dashboard updates

#### Advanced Data Processing
- **Scheduled Jobs**: Automated periodic processing
  - Bank API integrations
  - Recurring transaction detection
  - Monthly report generation
  - Data cleanup tasks

#### Monitoring & Observability
- **Audit Logging**: Comprehensive audit trail
  - User action tracking
  - Data change history
  - Compliance reporting
  - Security event logging

#### Analytics & Intelligence
- **Advanced AI Features**:
  - Spending prediction models
  - Fraud detection algorithms
  - Budget optimization suggestions
  - Financial goal tracking
  - Investment recommendations

#### Performance & Scalability
- **Microservices Architecture**: Split into focused services
  - Transaction service
  - AI processing service
  - File processing service
  - User management service
  - Gateway service

#### Enhanced Integrations
- **Bank API Connections**: Direct bank integrations
  - Open Banking APIs
  - Plaid integration
  - Yodlee integration
  - Custom bank adapters

#### Advanced File Processing
- **Enhanced OCR**: Better image and document processing
  - Tesseract OCR integration
  - Receipt parsing
  - Invoice processing
  - Multi-language support

#### Reporting & Export
- **Advanced Reporting**: Rich reporting capabilities
  - Custom report builder
  - Scheduled reports
  - Multiple export formats (PDF, Excel, CSV)
  - Data visualization endpoints

#### Mobile & API Features
- **Mobile Optimization**: Mobile-specific endpoints
  - Receipt scanning endpoints
  - Location-based categorization
  - Push notification support
  - Offline sync capabilities

#### Security Enhancements
- **Advanced Security**: Enterprise-grade security
  - Data encryption at rest
  - PII data anonymization
  - GDPR compliance features
  - Security headers middleware

## Technology Stack

### Current Implementation (Option A)
- **Framework**: Spring Boot 3.3+
- **Language**: Java 21
- **Database**: H2 (dev), PostgreSQL (prod)
- **Migration**: Flyway
- **AI**: Google Gemini API
- **Testing**: JUnit 5, Mockito, TestContainers
- **Build**: Maven
- **CI/CD**: GitHub Actions
- **Container**: Docker

### Alternative Stack (Option B)
- **Migration**: Liquibase
- **Caching**: Redis
- **AI**: OpenAI API
- **Build**: Gradle

### Enhanced Stack (Option C)
- **Auth**: OAuth2 + JWT
- **Real-time**: WebSocket
- **Monitoring**: Micrometer + Prometheus
- **Analytics**: Apache Spark
- **Message Queue**: RabbitMQ/Apache Kafka
- **API Gateway**: Spring Cloud Gateway

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run tests: `./mvnw test`
5. Submit a pull request

## License

This project is licensed under the MIT License.