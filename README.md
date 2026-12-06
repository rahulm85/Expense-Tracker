# Expense Tracker

A full-stack Expense Tracker built with **Java, Spring Boot, Spring Data JPA, Hibernate, MySQL, HTML, CSS and JavaScript**.

The application allows users to add income and expense transactions, view transaction history, delete transactions, and see automatically calculated income, expense and net-balance totals.

## Features

- Add income and expense transactions
- View transaction history, newest first
- Delete a transaction
- Calculate total income, total expenses and net balance in the frontend
- Persist transaction records in MySQL
- Validate transaction descriptions, amounts and types
- REST API communication between Java backend and JavaScript frontend

## Technology stack

- Frontend: HTML, CSS, JavaScript
- Backend: Java 17, Spring Boot 3.5.4, Spring Web
- Persistence: Spring Data JPA, Hibernate
- Database: MySQL
- Build tool: Maven

## Project structure

```text
src/
  main/
    java/com/expensetracker/
      ExpenseTrackerApplication.java
      controller/
        TransactionController.java
      dto/
        TransactionRequest.java
        TransactionResponse.java
      model/
        Transaction.java
        TransactionType.java
      repository/
        TransactionRepository.java
      service/
        TransactionService.java
    resources/
      application.properties
      static/
        index.html
        style.css
        script.js
pom.xml
schema.sql
```

## Prerequisites

- JDK 17 or later
- Maven
- MySQL Server

## Run locally

1. Create the database and table by running `schema.sql` in MySQL.
2. Open `src/main/resources/application.properties`.
3. Set your MySQL username and password, or provide the environment variables `DB_USERNAME` and `DB_PASSWORD`. The database URL can be overridden with `DB_URL`.
4. From the project root, run:

   ```bash
   mvn spring-boot:run
   ```

5. Open `http://localhost:8080`.

The frontend is served by Spring Boot from `src/main/resources/static`, so the frontend and API use the same origin.

## REST API

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/transactions` | Retrieve all transactions |
| POST | `/api/transactions` | Create a transaction |
| DELETE | `/api/transactions/{id}` | Delete a transaction |

Example request body for creating a transaction:

```json
{
  "description": "Monthly salary",
  "amount": 25000.00,
  "type": "income"
}
```

The `type` value must be `income` or `expense`.

## How it works

The browser sends HTTP requests using the JavaScript Fetch API. Spring MVC routes the requests to the controller. The service layer contains the application logic, and the Spring Data JPA repository reads and writes transaction entities in MySQL through Hibernate.

The original Node.js/Express backend has been replaced by the Spring Boot backend.
