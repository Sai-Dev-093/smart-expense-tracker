# Smart Expense Tracker

A full-stack expense management application built using Java, Spring Boot, MySQL, HTML, CSS, and JavaScript. It helps users manage daily transactions, monitor spending, set budgets, and track their financial activities.

## Live Application

> ⚠️ **Deployment Availability Notice**
>
> This project is hosted using free-tier and trial-based hosting services. Live application and API links may become temporarily unavailable or stop working when free trial credits expire or hosting providers change their free-tier policies. The source code remains available in this GitHub repository.

| Component | Link |
|---|---|
| **Live frontend** | [Smart Expense Tracker](https://smart-expense-tracker-s91h.netlify.app/) |
| **Backend API base URL** | `https://smart-expense-tracker-production-133daf8a.up.railway.app` *(API host; the root path is not a public web page and may return HTTP 401)* |
| **API documentation** | [Swagger UI](https://smart-expense-tracker-production-133daf8a.up.railway.app/swagger-ui/index.html) |
| **OpenAPI specification** | [OpenAPI JSON](https://smart-expense-tracker-production-133daf8a.up.railway.app/v3/api-docs) |
| **Source code** | [GitHub repository](https://github.com/Sai-Dev-093/smart-expense-tracker) |

The frontend is hosted on Netlify. The Spring Boot backend and MySQL database are hosted on Railway. The backend base URL is an API host, not a browser homepage; opening its root path directly may return HTTP 401 because application routes require authentication. Use Swagger UI to explore the API. Protected endpoints require a valid JWT obtained through the login API.

## Features

### User Authentication
- User registration and login
- Password hashing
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
- View category-wise expense summaries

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
| Netlify | Frontend hosting |
| Railway | Backend and database hosting |

## Project Structure

```text
smart-expense-tracker/
│
├── frontend/
│   ├── css/
│   │   └── tracker.css
│   ├── js/
│   │   ├── auth.js
│   │   └── tracker.js
│   ├── index.html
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

Before running the application locally, install:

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

Start your local MySQL server and create a database:

```sql
CREATE DATABASE expense_tracker;
```

Use the database name configured in your local database URL.

### 3. Configure Environment Variables

The backend reads database credentials and the JWT signing secret from environment variables. For Windows PowerShell, set the following values in the same terminal session from which you will run Spring Boot:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/expense_tracker"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
$env:JWT_SECRET="YOUR_BASE64_ENCODED_JWT_SECRET"
```

Replace the placeholders with your own values. The JWT secret must be Base64-encoded. Never commit real database passwords or JWT secrets to GitHub.

### 4. Run the Backend

From the project root, execute:

```powershell
.\mvnw.cmd clean install
```

Then start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs locally at:

```text
http://localhost:8080
```

### 5. Run the Frontend Locally

Open the `frontend` folder in VS Code and run the frontend using a local development server, such as the Live Server extension.

For local development, ensure the frontend API base URL points to `http://localhost:8080` and that the backend CORS configuration allows the local frontend origin. The deployed frontend uses the Railway backend URL.

## API Documentation

When running locally, Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

The local OpenAPI JSON specification is available at:

```text
http://localhost:8080/v3/api-docs
```

For the deployed backend, use the [live Swagger UI](https://smart-expense-tracker-production-133daf8a.up.railway.app/swagger-ui/index.html) or [live OpenAPI JSON](https://smart-expense-tracker-production-133daf8a.up.railway.app/v3/api-docs).

Swagger UI documents the available REST APIs, request parameters, response formats, and authentication requirements. To test protected endpoints, register or log in to obtain a JWT, then use Swagger's **Authorize** control.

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
