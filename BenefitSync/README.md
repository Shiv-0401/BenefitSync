# BenefitSync

BenefitSync is a portfolio-quality mock employee benefits enrollment portal. It includes an employee dashboard, plan enrollment workflow, confirmation screen, and admin analytics dashboard backed by a Spring Boot REST API with in-memory data.

## Tech Stack

- Frontend: React, JavaScript, Bootstrap, Recharts, Vite
- Backend: Java 17, Spring Boot, Spring Web, Bean Validation
- Data: In-memory sample employees, plans, and enrollments
- Tests: JUnit 5 service unit tests

## Project Structure

```text
BenefitSync/
  README.md
  .gitignore
  backend/
    pom.xml
    src/
      main/
        java/com/benefitsync/api/
          BenefitSyncApiApplication.java
          controller/
            ApiExceptionHandler.java
            BenefitController.java
          dto/
            AdminStatsResponse.java
            EnrollmentRequest.java
            EnrollmentResponse.java
            PlanCatalogResponse.java
          model/
            BenefitPlan.java
            Employee.java
            Enrollment.java
            PlanType.java
          service/
            AdminStatsService.java
            BenefitDataStore.java
            EnrollmentService.java
            PlanService.java
        resources/
          application.properties
      test/java/com/benefitsync/api/service/
        AdminStatsServiceTest.java
        EnrollmentServiceTest.java
  frontend/
    package.json
    vite.config.js
    eslint.config.js
    index.html
    public/
    src/
      App.jsx
      main.jsx
      styles.css
      components/
        ErrorState.jsx
        LoadingState.jsx
        MetricCard.jsx
        NavigationBar.jsx
        PlanOption.jsx
      data/
        employee.js
      pages/
        AdminDashboard.jsx
        Confirmation.jsx
        Dashboard.jsx
        Enrollment.jsx
      services/
        api.js
```

## API Endpoints

- `GET /api/plans` returns health, dental, and vision plan catalogs.
- `POST /api/enrollment` submits enrollment selections.
- `GET /api/enrollment/current` returns the active employee enrollment.
- `GET /api/admin/stats` returns admin metrics and chart-ready statistics.

## Prerequisites

- Java 17 or newer
- Maven 3.9 or newer
- Node.js 18 or newer
- npm 9 or newer

## Run the Backend

```bash
cd backend
mvn spring-boot:run
```

The API runs at `http://localhost:8080`.

## Run Backend Tests

```bash
cd backend
mvn test
```

## Run the Frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

The React app runs at `http://localhost:5173`.

## Frontend Environment

The frontend defaults to `http://localhost:8080/api`. To point it at another API URL, create `frontend/.env`:

```bash
VITE_API_BASE_URL=http://localhost:8080/api
```

## Portfolio Notes

This project is organized to demonstrate full-stack skills:

- Clean REST API contracts using DTOs
- Service layer with unit tests
- In-memory sample business data
- Responsive employee and admin views
- Live enrollment cost calculator
- Recharts analytics for plan popularity and monthly cost trends
- Loading and error states for realistic API communication
