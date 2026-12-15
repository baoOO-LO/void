# Verification report

## Spring MVC demo checks (15 Dec 2026)

Command: `mvn -f spring-app/pom.xml test`

- **Passed:** 4 tests total (application context plus 3 MVC tests).
- MVC tests render the contract view routes and exercise session demo roles, reinvestment submission, approval and rejection, rejection reasons, customer notifications, audit events, and admin role changes.
- Tests use MockMvc; the application was not launched in a browser for this check.
- Demo state is in memory. These checks do not verify MySQL persistence, gateway integration, real credential authentication, or real payment processing.
