# Smart Expense Tracker

A full-stack expense management application built using Java, Spring Boot, MySQL, HTML, CSS, and JavaScript. It helps users manage their daily transactions, monitor spending, set budgets, and track their financial activities.

## Features

### User Authentication
- User registration and login
- Password encryption
- JWT-based authentication
- Protected API endpoints

### Transaction Management
- Add, view, update, and delete transactions
- Search and filter transactions
- Pagination and sorting
- Input validation

### Budget Management
- Create and manage budgets
- Track spending against budgets

### Dashboard
- View financial summaries
- Monitor income and expenses
- Track overall financial activity

### Backend Features
- RESTful APIs using Spring Boot
- Layered architecture (Controller, Service, Repository)
- DTO-based request and response handling
- Global exception handling
- Bean validation
- Spring Security and JWT
- MySQL database integration
- Swagger / OpenAPI documentation
- JUnit and Mockito testing

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot | Backend framework |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| Spring Data JPA | Database operations |
| MySQL | Relational database |
| HTML | Frontend structure |
| CSS | Frontend styling |
| JavaScript | Frontend functionality |
| Maven | Dependency and build management |
| JUnit 5 | Unit testing |
| Mockito | Mock testing |
| Swagger / OpenAPI | API documentation |

## Project Structure

```text
expense-tracker/
│
├── frontend/
│   ├── css/
│   │   └── tracker.css
│   ├── js/
│   │   ├── auth.js
│   │   └── tracker.js
│   ├── login.html
│   ├── register.html
│   └── tracker.html
│
├── src/
│   ├── main/
│   │   ├── java/com/expensetracker/expensetracker/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Requirements

Before running the application, install:

- Java 17 or later
- MySQL
- Git

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/Sai-Dev-093/smart-expense-tracker.git
cd smart-expense-tracker
```

### 2. Configure MySQL

Start your MySQL server and create the database.

```sql
CREATE DATABASE your_database_name;
```

Use the database name configured in your `application.properties`.

### 3. Configure Environment Variables

The application uses environment variables for sensitive credentials.

For Windows PowerShell:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
$env:JWT_SECRET="YOUR_JWT_SECRET"
```

Set these values using your own credentials. Never commit actual passwords or JWT secrets to GitHub.

### 4. Run the Backend

From the project root, execute:

```powershell
.\mvnw.cmd clean install
```

Then start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### 5. Run the Frontend

Open the `frontend` folder in VS Code and run the frontend using a local development server, such as the Live Server extension.

Make sure the frontend API base URL and the backend CORS configuration match your local development setup.

## API Documentation

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON documentation:

```text
http://localhost:8080/v3/api-docs
```

The documentation provides details about the available REST APIs, request parameters, response formats, and authentication requirements.

## Testing

Run the test suite using:

```powershell
.\mvnw.cmd clean test
```

The project includes tests for controllers, services, repositories, security, exception handling, and integration scenarios.

## Security

- Passwords are stored using password hashing.
- JWT is used for stateless authentication.
- Protected endpoints require valid authentication.
- Sensitive configuration values are supplied through environment variables.

## Future Improvements

- Cloud deployment
- Additional financial analytics
- Enhanced reporting and visualizations
- Improved mobile responsiveness
## Application Screenshots

### Login Page

![Login Page](screenshots/Login%20Page.png)

### Registration Page

![Registration Page](screenshots/Register%20Page.png)

## Author

**Sai Biswanath Nayak**

GitHub: [Sai-Dev-093](https://github.com/Sai-Dev-093)

---
