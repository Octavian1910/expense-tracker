# Expense Tracker — Starter Project

> **Bootcamp starter** for the 3-week Spring MVC / Thymeleaf / Hibernate / PostgreSQL course.

---

## What's pre-built

| Area | Status | Notes |
|---|---|---|
| User registration | ✅ Complete | `/auth/register` — validates, hashes password, saves to DB |
| User login / logout | ✅ Complete | `/auth/login` — Spring Security form login |
| Base Thymeleaf layout | ✅ Complete | `templates/layout/base.html` with Bootstrap 5 navbar |
| Dashboard (skeleton) | ✅ Skeleton | Shows placeholder stats — students add real data in Week 2 |
| Expense CRUD | ❌ TODO Week 2 | Students implement from scratch |
| Category CRUD | ❌ TODO Week 2 | Students implement from scratch |
| Filtering & search | ❌ TODO Week 2 | Students implement from scratch |
| CSV export | ❌ TODO Week 3 | Stretch / Week 3 task |

---

## Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 15+
- pgAdmin (optional but recommended)

---

## Setup

### 1. Create the database

Open pgAdmin (or psql) and run:

```sql
CREATE DATABASE expense_tracker;
```

### 2. Configure database credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/expense_tracker
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

### 3. Run the application

```bash
# From the project root:
./mvnw spring-boot:run
```

Or open the project in IntelliJ IDEA and click the green **Run** button.

### 4. Open in browser

Navigate to [http://localhost:8080](http://localhost:8080)

You should see the login page. Click **Create one** to register.

---

## Project Structure

```
src/main/java/com/bootcamp/expensetracker/
├── ExpenseTrackerApplication.java   ← Entry point
├── config/
│   └── SecurityConfig.java          ← Spring Security setup (pre-built)
├── controller/
│   ├── AuthController.java          ← Login + register (pre-built)
│   └── DashboardController.java     ← Dashboard skeleton (pre-built)
│   ── ExpenseController.java        ← TODO Week 2
│   └── CategoryController.java      ← TODO Week 2
├── model/
│   └── User.java                    ← User entity (pre-built)
│   ── Expense.java                  ← TODO Week 1 Day 4
│   └── Category.java                ← TODO Week 2 Day 3
├── repository/
│   └── UserRepository.java          ← User DB access (pre-built)
│   ── ExpenseRepository.java        ← TODO Week 2
│   └── CategoryRepository.java      ← TODO Week 2
└── service/
    ├── UserService.java             ← Interface (pre-built)
    └── impl/UserServiceImpl.java    ← Implementation (pre-built)
    ── ExpenseService.java           ← TODO Week 2
    └── impl/ExpenseServiceImpl.java ← TODO Week 2

src/main/resources/
├── application.properties           ← DB config (update credentials!)
├── static/
│   ├── css/style.css                ← Custom CSS
│   └── js/app.js                    ← Custom JS
└── templates/
    ├── layout/base.html             ← Master layout fragment (pre-built)
    ├── auth/
    │   ├── login.html               ← Login page (pre-built)
    │   └── register.html            ← Registration page (pre-built)
    └── dashboard/
        └── index.html               ← Dashboard skeleton (pre-built)
        ── expenses/                 ← TODO Week 2
        └── categories/              ← TODO Week 2
```

---

## Week-by-week tasks

### Week 1 — Understand the starter

- Read `SecurityConfig.java` — understand how login works
- Read `UserServiceImpl.java` — trace the registration flow
- Read `base.html` — understand the Thymeleaf layout system
- Create the `Expense` entity with Hibernate annotations
- Verify the `users` table is created in pgAdmin after first run

### Week 2 — Implement core features

1. Create `Category` and `Expense` entities with `@ManyToOne` relationship
2. Create `ExpenseRepository` and `CategoryRepository`
3. Create `ExpenseService` interface + `ExpenseServiceImpl`
4. Create `ExpenseController` with full CRUD (5 routes)
5. Create Thymeleaf templates: `expenses/list.html`, `expenses/form.html`
6. Add validation annotations to `Expense`, show errors in the form
7. Implement category dropdown in the expense form
8. Add filtering by category, date range, and keyword
9. Replace placeholder stats in `dashboard/index.html` with real data

### Week 3 — Polish and harden

1. Add `@PreAuthorize` to service methods (user can only edit their own data)
2. Add `@ControllerAdvice` global exception handler
3. Add flash messages (success/error) using `RedirectAttributes`
4. Implement CSV export using OpenCSV
5. Write unit tests for `ExpenseServiceImpl`
6. Write a `@WebMvcTest` controller slice test
7. Polish the UI with Bootstrap components and responsive layout

---

## Running tests

```bash
./mvnw test
```

Tests use H2 in-memory database — no Postgres needed.

---

## Tips for students

- **Always scope database queries to the logged-in user.** Use `SecurityContextHolder` to get the current username, then filter all repository queries by that user.
- **Never put business logic in controllers.** Controllers handle HTTP; services handle logic; repositories talk to the database.
- **Check pgAdmin** after every JPA change — `spring.jpa.hibernate.ddl-auto=update` auto-updates the schema.
- **Use `redirect:/expenses` after POST** (Post/Redirect/Get pattern) to prevent duplicate form submissions on browser refresh.
