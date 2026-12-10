# Online Bookstore Management System

A full-stack Online Bookstore Management System built using Java, Spring Boot, MySQL, React, and TypeScript.

The application provides a platform where customers can browse books, manage shopping carts, place orders, make simulated payments, and submit reviews. Administrators can manage books, categories, orders, inventory, stock alerts, and sales reports.

## Features

### Customer Features
- Customer registration and login.
- Login using email address or mobile number.
- JWT-based authentication.
- Browse and search books.
- Filter books by category.
- View book details and reviews.
- Add books to shopping cart.
- Update and remove cart items.
- Checkout and simulated payment processing.
- View order history and order details.
- Submit book reviews.
- View and manage notifications.

### Admin Features
- Secure administrator login.
- Manage books (Create, Read, Update, Delete).
- Manage book categories.
- View and manage customer orders.
- Update order status.
- View inventory overview.
- Increase or decrease book stock.
- Configure low-stock thresholds.
- View inventory movement history.
- Monitor low-stock alerts.
- View sales analytics.
- View top-selling books.

### Security and Reliability
- JWT-based authentication.
- Role-based authorization for CUSTOMER and ADMIN.
- Password encryption.
- Request validation.
- Centralized exception handling.
- Inventory management during order processing.
- Stock restoration following failed payments.
- Logging and application health monitoring.

## Technology Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| Backend Build | Maven |
| Security | Spring Security, JWT |
| Database | MySQL 8 |
| ORM | Spring Data JPA / Hibernate |
| Frontend | React, TypeScript |
| Frontend Build | Vite |
| Styling | Tailwind CSS |
| HTTP Client | Axios |
| Routing | React Router |
| Icons | Lucide React |
| API Testing | Postman |
| IDE | IntelliJ IDEA |

## Project Structure

The project contains two main applications:

```text
Online-Bookstore-Management-System/
│
├── online-bookstore/                 # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw.cmd
│
├── online-bookstore-frontend/        # React frontend
│   ├── src/
│   │   ├── components/
│   │   ├── context/
│   │   ├── pages/
│   │   └── services/
│   ├── package.json
│   └── vite.config.ts
│
└── README.md
```

Adjust folder names if your local project uses a different structure.

## Prerequisites

Install the following before running the application:

- Java Development Kit 21
- MySQL 8
- Node.js and npm
- IntelliJ IDEA or another Java IDE
- Git

## Database Setup

1. Start MySQL Server.
2. Create the database:

```sql
CREATE DATABASE online_bookstore;
```

3. Configure the database connection in the backend application's configuration.
4. Set your MySQL username and password.
5. Configure the JPA schema-management setting according to your existing database setup.

Do not commit real database passwords or other credentials.

## Backend Setup

Open the backend project folder in IntelliJ IDEA or a terminal.

Configure the required database and JWT settings using your local environment configuration.

Run the application on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Run backend tests:

```powershell
.\mvnw.cmd clean test
```

The backend API is configured to run on:

```text
http://localhost:8080
```

## Frontend Setup

Open another terminal and navigate to the frontend folder.

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend is available at:

```text
http://localhost:5173
```

Create a production frontend build:

```bash
npm run build
```

## Main API Modules

| Module | API Base Path |
|---|---|
| Authentication | `/api/auth` |
| Books | `/api/books` |
| Categories | `/api/categories` |
| Cart | `/api/cart` |
| Reviews | `/api/reviews` |
| Notifications | `/api/notifications` |
| Admin Orders | `/api/admin/orders` |
| Admin Inventory | `/api/admin/inventory` |
| Admin Analytics | `/api/admin/analytics` |

Refer to the backend controllers and configured API documentation for individual endpoint details.

## Authentication

The application uses JWT authentication.

The login endpoint accepts an email address or mobile number along with a password.

After successful authentication, the backend returns a JWT and the user's role.

- CUSTOMER users access customer features.
- ADMIN users access administrative features.

Protected API requests must include the JWT in the Authorization header:

```text
Authorization: Bearer YOUR_ACCESS_TOKEN
```

## Testing

The application has been tested using:

- Backend automated tests with Maven.
- API testing using Postman.
- Frontend build verification.
- Customer end-to-end workflows.
- Admin end-to-end workflows.
- Authentication and authorization checks.
- Negative API testing.
- Cart, order, payment, and inventory workflows.

## Future Enhancements

Potential future improvements include:

- Docker-based deployment.
- Cloud hosting.
- Automated CI/CD pipeline.
- Email notifications.
- Payment gateway integration.
- Book cover image uploads.
- Advanced reporting and analytics.

## Author

Developed as a full-stack software engineering project to demonstrate Java backend development, REST API design, database integration, authentication, inventory management, and React frontend development.

Home Page of Book Website:
<img width="1642" height="961" alt="image" src="https://github.com/user-attachments/assets/661628d4-88e2-439a-aa4e-aba0ce7e0395" />

Admin Page:
<img width="1595" height="860" alt="image" src="https://github.com/user-attachments/assets/8b2098b0-466b-428c-8365-014c5e5154f2" />

Customer Page:
<img width="1735" height="955" alt="image" src="https://github.com/user-attachments/assets/6afa1c83-7427-461d-8c51-56ca09281d69" />

