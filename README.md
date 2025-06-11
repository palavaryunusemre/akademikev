# Akademikev Project

## Overview
Akademikev is a Spring Boot-based Java application deployed on an Ubuntu server using Docker. It consists of a frontend and backend, orchestrated via Docker Compose, with PostgreSQL and Redis as dependencies. The application supports features like JWT authentication, OAuth2 with Google, email notifications, and integration with BigBlueButton for meeting functionalities.

## Project Structure
- **Backend**: Spring Boot application handling API requests, authentication, and data persistence.
- **Frontend**: React-based application interacting with the backend API.
- **Database**: PostgreSQL for relational data storage.
- **Cache**: Redis for caching and session management.
- **Docker**: Containerized deployment using Docker Compose.

## Prerequisites
- Docker and Docker Compose installed on an Ubuntu server.
- Java 17 for backend development.
- Node.js and npm for frontend development.
- Maven for building the backend.
- Access to a PostgreSQL database and Redis instance.
- SMTP server credentials for email functionality.
- Google OAuth2 credentials for authentication.
- BigBlueButton server URL and secret for meeting integration.

## Setup Instructions

### 1. Clone the Repository
```bash
git clone https://github.com/palavaryunusemre/akademikev
cd akademikev
```

### 2. Configure Environment
Ensure the following environment variables are set in the `docker-compose.yml` file or via a `.env` file for sensitive data:
- Database credentials (`POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB`).
- JWT secret key (`JWT_SECRET_KEY`).
- Google OAuth2 client ID and secret (`SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT-ID`, `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT-SECRET`).
- SMTP server details (`SPRING_MAIL_HOST`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`).
- BigBlueButton server URL and secret (`BBB_SERVER_URL`, `BBB_SERVER_SECRET`).
- Payment gateway credentials (`MERCHANT_ID`, `MERCHANT_KEY`, `MERCHANT_SALT`).

### 3. Docker Compose Setup
The `docker-compose.yml` file defines the services:
- **frontend**: React app running on port `8084`, built from `yunusemrepalavar/akademikev-front:v1.0.4`.
- **app**: Spring Boot backend on port `8082`, built from `yunusemrepalavar/akademikev-backend:v1.0.3`.
- **postgres**: PostgreSQL database with persistent storage.
- **redis**: Redis instance for caching.

To start the services:
```bash
docker-compose up -d
```

To stop the services:
```bash
docker-compose down
```

### 4. Build and Run Locally (Optional)
If you need to build the project locally:

#### Backend
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

#### Frontend
```bash
cd frontend
npm install
npm start
```

### 5. Access the Application
- Frontend: `http://localhost:8084`
- Backend API: `https://api.schkoll.com.tr` (or `http://localhost:8082` locally)
- Swagger UI (API documentation): `http://localhost:8082/swagger-ui.html`

## Key Features
- **Authentication**: Supports JWT-based authentication and Google OAuth2.
- **Database**: Uses PostgreSQL with JPA/Hibernate for data persistence.
- **Caching**: Redis for session management and caching.
- **Email Notifications**: Configured with SMTP for sending emails.
- **Meeting Integration**: BigBlueButton for video conferencing with a maximum of 50 participants and 60-minute duration.
- **File Uploads**: Persistent storage for uploaded images at `/var/app/images`.
- **API Documentation**: OpenAPI/Swagger for endpoint documentation.

## Dependencies
The backend is built with Spring Boot and includes the following key dependencies (see `pom.xml`):
- `spring-boot-starter-web`: For RESTful APIs.
- `spring-boot-starter-data-jpa`: For database operations.
- `spring-boot-starter-security`: For JWT and OAuth2 authentication.
- `spring-boot-starter-data-redis`: For Redis caching.
- `spring-boot-starter-mail`: For email functionality.
- `springdoc-openapi-starter-webmvc-ui`: For Swagger UI.
- `postgresql`: PostgreSQL driver.
- `jjwt`: For JWT handling.
- `lombok`: For reducing boilerplate code.

## Docker Configuration
- **Networks**: Uses `app-network` (bridge) and `npm_network` (external) for service communication.
- **Volumes**:
  - `postgres_data`: Persistent PostgreSQL data.
  - `redis_data`: Persistent Redis data.
  - `images_data`: Persistent storage for uploaded images.
- **Health Checks**:
  - PostgreSQL: Checks database readiness with `pg_isready`.
  - Redis: Verifies connectivity with `redis-cli ping`.

## Environment Variables
Key environment variables for the backend (`app` service):
- `SPRING_DATASOURCE_URL`: JDBC URL for PostgreSQL.
- `SPRING_REDIS_HOST`: Redis host.
- `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT-ID`: Google OAuth2 client ID.
- `SPRING_MAIL_HOST`: SMTP server for email.
- `BBB_SERVER_URL`: BigBlueButton server URL.
- `APP_UPLOAD_DIR`: Directory for image uploads.

## Troubleshooting
- **Database Connection Issues**: Ensure PostgreSQL is running and accessible. Check `SPRING_DATASOURCE_URL`, `POSTGRES_USER`, and `POSTGRES_PASSWORD`.
- **Redis Connection Issues**: Verify Redis is running and the `SPRING_REDIS_HOST` and `SPRING_REDIS_PORT` are correct.
- **OAuth2 Errors**: Confirm Google OAuth2 credentials and redirect URI.
- **Email Issues**: Validate SMTP credentials and ensure `SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH` and `SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE` are set correctly.
- **Docker Issues**: Check Docker logs with `docker-compose logs` for errors.

## Contributing
1. Fork the repository.
2. Create a feature branch (`git checkout -b feature/your-feature`).
3. Commit your changes (`git commit -m 'Add your feature'`).
4. Push to the branch (`git push origin feature/your-feature`).
5. Open a pull request.

## License
This project is licensed under the MIT License.
