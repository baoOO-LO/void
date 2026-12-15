# Source learning guide

- `spring-app/src/main/java/com/etiqa/emoney/EmoneyApplication.java` starts Spring Boot.
- `.../security/LoginController.java` serves login/home/admin pages and switches the session demo role.
- `.../demo/DemoWorkflowStore.java` holds temporary in-memory demo users, requests, notifications, and audit events.
- `.../reinvestment/ReinvestmentController.java` serves product/reinvestment pages and submits a review request.
- `.../compliance/ComplianceController.java` displays the review queue and records approval/rejection decisions.
- `.../notification/NotificationController.java` displays messages created by review actions.
- `spring-app/src/main/resources/templates/` contains Thymeleaf views. Look for `th:text`, `th:each`, `th:href`, and `th:action` to see how model data is rendered and forms are submitted.
- `spring-app/src/main/resources/templates/layout.html` defines shared navigation and styling.
- `spring-app/src/test/java/com/etiqa/emoney/MvcViewsTest.java` checks view rendering and dynamic classroom workflows with MockMvc.

Demo role switching and workflow state are for classroom presentation. They are not credential authentication, production authorization, or durable database storage.
