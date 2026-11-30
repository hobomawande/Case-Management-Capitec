Capitec Booking System – Backend

A Spring Boot REST API for managing appointments, users, staff and booking operations. The application provides secure authentication, role-based access control, database migration management and email integration.

🚀 Technologies
Technology	Purpose
Java 21	Programming language
Spring Boot	Backend framework
Spring Web	REST API development
Spring Data JPA	Database persistence
Spring Security	Application security
JWT	Authentication and authorization
PostgreSQL	Relational database
Flyway	Database schema migrations
Hibernate	ORM and entity management
Spring Mail	Email notifications
Lombok	Boilerplate code reduction
Maven	Dependency and build management
Docker	Application containerization
📋 Prerequisites

Before running the application, ensure you have:

Java Development Kit (JDK) 21
Maven 3.9+
PostgreSQL 15+ (if running without Docker)
Docker Desktop or Docker Engine
Git
IntelliJ IDEA or another Java IDE
📁 Project Structure
text
capitec-booking-system/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── za/co/capitec/
│   │   │       └── Case_management/
│   │   │           ├── Config/
│   │   │           ├── Controller/
│   │   │           ├── DTO/
│   │   │           ├── Entity/
│   │   │           ├── Repository/
│   │   │           ├── Services/
│   │   │           ├── Security/
│   │   │           └── CaseManagementApplication.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/
│   │           └── migration/
│   │
│   └── test/
│
├── Dockerfile
├── .dockerignore
├── .env
├── .env.example
├── .gitignore
├── pom.xml
└── README.md

⚙️ Environment Configuration

The application uses environment variables to manage sensitive configuration.

Create a .env file in the project root directory.

env
# ==========================================
# DATABASE CONFIGURATION
# ==========================================

DB_URL=jdbc:postgresql://localhost:5432/capitec_booking
DB_USERNAME=postgres
DB_PASSWORD=your_database_password

# ==========================================
# JWT CONFIGURATION
# ==========================================

JWT_SECRET=your_secure_jwt_secret
JWT_EXPIRATION=900

# ==========================================
# EMAIL CONFIGURATION
# ==========================================

MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_email_app_password
MAIL_FROM=your_verified_sender_email

# ==========================================
# APPLICATION CONFIGURATION
# ==========================================

APP_PORT=8082
ALLOWED_ORIGINS=http://localhost:4200


Important:

Never commit your actual .env file.
Use .env.example as a template for other developers.
Configure a compatible environment loader, such as spring-dotenv, or supply environment variables externally.
Never expose database passwords, JWT secrets or email credentials.
🗄️ Database Setup

The application uses PostgreSQL as its primary database.

1. Create the database sql
   CREATE DATABASE capitec_booking;

2. Configure database credentials


3. Database migrations

Flyway manages database schema creation and updates.

Migration scripts are located in:

text
src/main/resources/db/migration/


Example migration naming convention:

text
V1__create_users_table.sql
V2__create_staff_table.sql
V3__create_appointments_table.sql
V4__create_bookings_table.sql


Flyway automatically executes pending migrations when the application starts.

Hibernate is configured with:

properties
spring.jpa.hibernate.ddl-auto=validate


This ensures Hibernate validates the database structure against the application's JPA entities rather than automatically modifying the schema.

🔐 Security

The application uses Spring Security and JWT-based authentication.

Security features include:

JWT authentication.
Role-based access control.
Protected REST endpoints.
Secure password handling.
Authentication and authorization filters.

Configured account roles include:

ADMIN – Administrator.
STAFF – Staff member.
CUSTOMER – Customer.

JWT expiration is configurable:

env
JWT_EXPIRATION=900


The value represents seconds (15 minutes).

📧 Email Configuration

The application supports email integration through Spring Mail.

Current SMTP configuration uses Gmail:

env
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_gmail_app_password
MAIL_FROM=your_verified_sender_email


▶️ Running Locally
1. Clone the repository
   bash
   git clone https://github.com/hobomawande/Case-Management-Capitec.git

2. Navigate to the project
   bash
   cd capitec-booking-system

3. Configure  variables

Ensure your database configurations corresponds to your local postgres credentials.

4. Build the application
   bash
   mvn clean install

5. Run the application
   bash
   mvn spring-boot:run


Alternatively, run the main application class from your IDE:

text
CaseManagementApplication.java

🐳 Docker Deployment

The application supports Docker containerization using a multi-stage Docker build.

The Dockerfile uses Java 21 and Maven to build the application, then runs the packaged JAR using a lightweight Java 21 runtime image.

1. Build the Docker image

From the project root:

bash
docker build -t capitec-booking-system .

2. Run the Docker container
   bash
   docker run -d \
   --name capitec-booking \
   -p 8082:8082 \
   --env-file .env \
   capitec-booking-system


Note: If PostgreSQL runs directly on your Mac, update DB_URL in .env to:

env
DB_URL=jdbc:postgresql://host.docker.internal:5432/capitec_booking


If PostgreSQL runs in another Docker container, use its service or container hostname and connect both containers through the same Docker network.

3. Verify the running container
   bash
   docker ps

4. View application logs
   bash
   docker logs -f capitec-booking

5. Stop the container
   bash
   docker stop capitec-booking

6. Start the container
   bash
   docker start capitec-booking

7. Remove the container
   bash
   docker rm -f capitec-booking

8. Remove the Docker image
   bash
   docker rmi capitec-booking-system

🧪 Running Tests

Execute the test suite using:

bash
mvn test


Build the application without running tests:

bash
mvn clean package -DskipTests

🌐 Application Configuration
Configuration	Value
Application name	capitec-booking-system
Java version	21
Backend port	8082
API base URL	http://localhost:8082
Frontend origin	http://localhost:4200
Database	PostgreSQL
Database name	capitec_booking
Time zone	Africa/Johannesburg
📝 Logging

The application uses SLF4J with Lombok for application logging.

Example:

java
@Slf4j
@Service
public class AppointmentService {

    public void processAppointment() {
        log.info("Processing appointment");
        log.debug("Validating appointment details");
        log.warn("Appointment requires attention");
        log.error("Appointment processing failed");
    }
}


Supported logging levels:

INFO
DEBUG
WARN
ERROR

Hibernate SQL and database connection logging can be disabled independently.

🔒 Git and Docker Security

Ensure your .gitignore contains:

gitignore
# Environment files
.env
.env.*
!.env.example

# Maven
target/

# IDE
.idea/
*.iml
.vscode/

# Operating system
.DS_Store


Ensure your .dockerignore contains:

dockerignore
.env
.env.*
!.env.example

.git
.gitignore

.idea
.vscode
*.iml

target
.DS_Store


🚀 Deployment Considerations

Before deploying to another environment:

Install Java 21 or use the provided Docker image.
Configure PostgreSQL and create the application database.
Configure production environment variables.
Configure the production database connection URL.
Configure a secure JWT secret.
Configure production email credentials.
Restrict CORS to trusted frontend origins.
Ensure HTTPS is enabled.
Run database migrations.
Never expose credentials in source control or application logs.

👨‍💻 Development Guidelines

Recommended development practices:

Use constructor-based dependency injection.
Separate controllers, services and repositories.
Use DTOs for API request and response objects.
Manage database changes through Flyway.
Use meaningful application logging.
Validate incoming API requests.
Follow secure coding practices.
Keep environment-specific configuration outside source control.

