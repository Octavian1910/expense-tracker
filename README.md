# Expense Tracker

This project was developed during my university practical training as part of a team project.

The application is an expense management system built using Java and Spring Boot. During the practical training, I worked on implementing reporting features and related functionality.

## My Contributions

The features implemented by me include:

### Tag Spending Report

* Implemented the Tag Spending Report
* Added filtering by date range
* Added validation for invalid date ranges
* Added CSV export functionality
* Implemented the service, repository queries and report data mapping required for the feature
* Added the corresponding Thymeleaf page

### Category Spending Report

* Implemented filtering by date range
* Added CSV export functionality
* Implemented report calculations, including totals and percentages
* Added handling for invalid date ranges

### Internationalisation

* Added Romanian and English translations for the Tag Spending Report page

### Bug Fixes and Improvements

* Fixed issues related to date filtering
* Fixed the `window` variable issue
* Updated the implementation to work correctly with the project's existing architecture

## Technologies Used

* Java 17
* Spring Boot
* Spring MVC
* Spring Data JPA
* Hibernate
* Thymeleaf
* PostgreSQL
* Maven
* Bootstrap

## Running the Project

### 1. Create the database

```sql
CREATE DATABASE expense_tracker;
```

### 2. Create the configuration file

Create the following file:

```text
src/main/resources/application.properties
```

Example configuration:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/expense_tracker
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
```

The `application.properties` file is not included in this repository because it contains local database credentials.

### 3. Run the application

From the project root, run:

```bash
./mvnw spring-boot:run
```

### 4. Open the application

Open the following address in your browser:

```text
http://localhost:8080
```
