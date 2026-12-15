# Development steps and presentation notes

## 1. Align the application with the course stack

- **What changed:** made Spring MVC and Thymeleaf the single project front end; removed the Vite/JavaScript entry, scripts, dependencies, and source files.
- **Purpose:** keep the submitted application aligned with the required MVC/template stack.
- **Presentation:** “The application uses Spring MVC controllers and Thymeleaf templates; the previous JavaScript prototype has been removed.”

## 2. Add module controllers and views

- **What changed:** added controller route groups and Thymeleaf pages for the agreed modules, with shared navigation and Bootstrap styling.
- **Purpose:** let the instructor navigate the module pages through server-rendered views.
- **Presentation:** “Each controller maps a URL to a Thymeleaf view. Shared layout keeps the pages consistent.”

## 3. Make role and compliance workflows demonstrable

- **What changed:** added session-based demo role switching, reinvestment request submission, officer approve/reject actions, required rejection reasons, notifications, and audit events. Admin role changes also appear in the audit trail.
- **Purpose:** demonstrate more than static screens: actions change request status and related records.
- **Presentation:** “A customer submits an order; an officer reviews it; the customer sees the outcome, and compliance can inspect the audit trail.”

## 4. Verify the Spring application

- **Command:** `mvn -f spring-app/pom.xml test`
- **Result:** 4 tests passed, covering application context, view routes, review/notification/audit updates, and admin role changes.
- **Limit:** state is in memory. Real authentication, service/DAO integration, MySQL persistence, gateway calls, and wallet deduction are not implemented.

## Run in VS Code

Open the project folder, then run the Maven command above in the integrated terminal to start the demo. `pnpm install` is no longer needed because the Vite/JavaScript project has been removed.
