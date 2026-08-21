# Expense Tracker

A full-stack web application for managing personal expenses, built with Java and Spring Boot.

## Features

- User registration and authentication
- Expense management
  - Create, edit and delete expenses
  - Filter expenses by category, date range and keyword
- Category management
- Tag management
- Budget management
- Dashboard with expense statistics
- Reports:
  - Category Spending Report
  - Tag Spending Report
  - Monthly Spending Trend
  - Payment Methods Report
  - Budget vs Actual Report
- CSV export for reports
- Internationalisation support
  - English
  - Romanian
- Global exception handling
- Unit, controller and integration tests

## Technologies

- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- Hibernate
- Thymeleaf
- PostgreSQL
- Maven
- Bootstrap
- JUnit

## Project Structure

The application follows a layered architecture:

```text
controller  -> Handles HTTP requests
service     -> Contains business logic
repository  -> Handles database access
model       -> Defines application entities
mapper      -> Maps data between different representations
