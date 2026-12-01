# HelpDeskPro - Enterprise IT Service Desk & Incident Management System

## 🌐 Live Demo & Video Walkthrough

- **Live Application:** [https://helpdeskpro-it-service-management.onrender.com](https://helpdeskpro-it-service-management.onrender.com)
- **Video Demo:** *(Drag and drop your `.mp4` demo video directly into the GitHub README editor to embed the player here)*

> **Note:** Hosted on Render's free tier—if the service has been idle, the first request may take ~40–50 seconds to wake up.

### 🔑 Demo Login Credentials

| Role | Email | Password | Capabilities |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@helpdeskpro.com` | `Admin@123` | Manage users, assign technicians, monitor SLA compliance, view analytics |
| **Employee** | `employee@helpdeskpro.com` | `Employee@123` | Raise incidents & service requests, track status, verify resolution |
| **Technician (Hardware)** | `tech@helpdeskpro.com` | `Tech@123` | Resolve assigned hardware tickets, log root-cause notes, manage queue |


> **Report. Assign. Resolve. Improve.**
> Full-stack Java Web (MVC) ITSM platform built with **Jakarta Servlets, JSP, JSTL, JDBC, MySQL 8, Bootstrap 5, and Chart.js**.

## Key Features
* **RBAC & Security:** Employee, Technician, and Admin portals with jBCrypt password hashing, ordered Servlet Filters (EncodingFilter -> CsrfFilter -> AuthenticationFilter -> AuthorizationFilter), PreparedStatement queries, JSTL XSS escaping, and IDOR checks.
* **Incident & SLA Engine:** Auto-generated INC-YYYY-XXXX ticket numbers, priority-based SLA deadlines (CRITICAL, HIGH, MEDIUM, LOW), overdue detection, and full audit history.
* **Problem-Based Specialist Routing:** Category-matched specialist routing across Hardware, Software, Network, Access & Security, Email & Collaboration, and Printer & Peripherals.
* **ACID Transactions & Notes:** Multi-table atomic JDBC transactions (	ickets, 	icket_assignments, 	icket_history, 
otifications), public replies, and SQL-filtered Internal IT Notes.
* **Notifications, Feedback & Analytics:** Unread alert badges, 1-5 star employee ratings, Chart.js KPI dashboards, Technician Leaderboard, and CSV export.

## Tech Stack
* **Backend:** Java 17+, Jakarta Servlet 6.0, JDBC, jBCrypt 0.4, JUnit 5
* **Frontend:** HTML5, CSS3 Animations, JavaScript (ES6+), JSP, JSTL 3.0, Bootstrap 5.3, Chart.js 4.4
* **Database & Server:** MySQL 8.0 (13 normalized tables), Apache Tomcat 10.1, Apache Maven 3.9

## Local Setup
1. Run database/schema.sql, database/sample_data.sql, and database/migrate_specialty.sql in MySQL 8.
2. Copy src/main/resources/db.properties.example to src/main/resources/db.properties and set your MySQL password.
3. Run mvn clean package and deploy 	arget/HelpDeskPro.war to Apache Tomcat 10.1 (http://localhost:8080/HelpDeskPro/).

## Application Screenshots

### login portal
![login portal](docs/screenshots/01-login-portal.png)

### employee portal
![employee portal](docs/screenshots/02-employee-portal.png)

### create ticket form
![create ticket form](docs/screenshots/03-create-ticket-form.png)

### admin command center
![admin command center](docs/screenshots/04-admin-command-center.png)

### manage technicians
![manage technicians](docs/screenshots/05-manage-technicians.png)

### technician workspace
![technician workspace](docs/screenshots/06-technician-workspace.png)

### ticket detail history
![ticket detail history](docs/screenshots/07-ticket-detail-history.png)

### reports kpis analytics
![reports kpis analytics](docs/screenshots/08-reports-kpis-analytics.png)
