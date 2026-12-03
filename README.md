# LinkVault

## 1. Project overview

**LinkVault** is an empty Spring Boot starter project created as the starting point for a hands-on URL shortener workshop. It provides the basic Maven configuration, required dependencies, PostgreSQL placeholder settings, and application entry point so you can focus on building the application step by step during the session.

---

## 2. Prerequisites

Make sure you have the following installed before starting:

- **Java 21** (JDK 21)
- **Maven** (or use the included Maven Wrapper `./mvnw`)
- **PostgreSQL** (running locally or accessible via network)
- **IDE (Recommended):** [IntelliJ IDEA](https://www.jetbrains.com/idea/) (Community or Ultimate Edition)

---

## 3. Project setup

1. **Clone or open the project**
   - If using Git, clone the repository and navigate into the `linkvault-starter` directory:
     ```bash
     cd linkvault-starter
     ```
   - Or open the `linkvault-starter` folder directly in IntelliJ IDEA (`File` -> `Open...` -> select `pom.xml` or the `linkvault-starter` directory).

2. **Create a PostgreSQL database**
   - Make sure PostgreSQL is running, and create a database named `linkvault` (for example, using `psql` or pgAdmin):
     ```sql
     CREATE DATABASE linkvault;
     ```

3. **Configure PostgreSQL credentials**
   - Open `src/main/resources/application.properties` and update the datasource URL, username, and password to match your local PostgreSQL setup:
     ```properties
     spring.application.name=linkvault

     # PostgreSQL Configuration
     spring.datasource.url=jdbc:postgresql://localhost:5432/linkvault
     spring.datasource.username=postgres
     spring.datasource.password=postgres

     # JPA / Hibernate Configuration
     spring.jpa.hibernate.ddl-auto=update
     spring.jpa.show-sql=true
     ```

---

## 4. How to run the project

### Using the terminal

Run the following commands from the `linkvault-starter` root directory:

```bash
# Check Java version
java -version

# Check Maven version
mvn -version

# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

> **Note (Windows):** Use `mvnw.cmd` instead of `./mvnw`.

### Using IntelliJ IDEA

1. Open the `linkvault-starter` folder in IntelliJ IDEA and wait for Maven to finish importing dependencies.
2. Ensure the Project SDK is set to **Java 21** (`File` -> `Project Structure` -> `Project`).
3. Open `src/main/java/com/linkvault/LinkVaultApplication.java`.
4. Click the green **Run** icon next to the `main` method (or right-click the file and select **Run 'LinkVaultApplication'**).

Once started, the application will be running on `http://localhost:8080` (with Swagger UI available at `http://localhost:8080/swagger-ui.html` once endpoints are added).

---

## 5. How to stop the application

- **In the terminal:** Press `Ctrl + C` to gracefully stop the running Spring Boot application.
- **In IntelliJ IDEA:** Click the red **Stop** button in the Run tool window.

---

## 6. Project structure

```text
linkvault-starter/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties  # Maven Wrapper configuration
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── linkvault/
│   │   │           └── LinkVaultApplication.java  # Main Spring Boot entry point
│   │   └── resources/
│   │       └── application.properties             # Application and PostgreSQL configuration
│   └── test/
│       └── java/
│           └── com/
│               └── linkvault/
│                   └── LinkVaultApplicationTests.java  # Basic Spring context load test
├── .gitignore                        # Files and folders ignored by Git
├── mvnw                              # Maven Wrapper script (macOS/Linux)
├── mvnw.cmd                          # Maven Wrapper script (Windows)
├── pom.xml                           # Maven project configuration and dependencies
└── README.md                         # Project setup and run instructions
```

---

## 7. Important note

This starter repository intentionally contains **no application functionality**. Students are expected to create all controllers, services, repositories, entities, DTOs, exception handlers, and other application components themselves during the workshop.
