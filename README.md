# Dispatch Management System
This project is a Spring Boot application designed to manage delivery orders and a fleet of vehicles. It generates an optimized dispatch plan by ingesting new orders and vehicle data, performing necessary data validation, and exposing the final plan through a REST API.

## 📂 Project Structure
```
src/main/java/com/example/demo
│
├── controllers/
│   └── DispatchController.java
│
├── entities/
│   ├── OrderEntity.java
│   └── VehicleEntity.java
│
├── enums/
│   └── Priority.java
│
├── repositories/
│   ├── OrderRepo.java
│   └── VehicleRepo.java
│
├── services/
│   ├── OrderService.java
│   ├── VehicleService.java
│   └── DispatchPlanService.java
│
└── DemoApplication.java

src/test/java/com/example/demo
│
└── controllers/
└── DispatchControllerTest.java
```

## ⚙️ Setup Instructions

### 1. Clone the Repository

To get started, clone the project from GitHub and navigate into the directory:

```
git clone https://github.com/your-username/dispatch-management.git
cd dispatch-management
```

### 2. Configure Database

Create a new database in your PostgreSQL or MySQL instance. The example below uses PostgreSQL.

```
CREATE DATABASE dispatch_db;
```

Next, update the `src/main/resources/application.properties` file with your specific database credentials:

```
spring.datasource.url=jdbc:postgresql://localhost:5432/dispatch_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### 3. Build and Run

From the project root, use Maven Wrapper to build the project and run the application.

```
./mvnw clean install
./mvnw spring-boot:run
```

The application will now be running and accessible at: `http://localhost:8080`.
