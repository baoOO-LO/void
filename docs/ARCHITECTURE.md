# Architecture

## Assignment-facing Spring MVC progress app

```mermaid
flowchart TD
  Browser[Browser] --> Routes[Spring MVC routes]
  Routes --> Controllers[Module controllers M1–M8]
  Controllers --> Fixtures[DemoViewData fixtures]
  Controllers --> Workflow[DemoWorkflowStore in-memory state]
  Workflow --> Session[Session demo role]
  Controllers --> Views[Thymeleaf templates]
  Views --> Bootstrap[Shared Bootstrap layout]
  Bootstrap --> Browser
  Config[MySQL JDBC configuration] -. not connected .-> Database[(MySQL)]
```

The Spring application is the assignment-facing MVC/Thymeleaf front end. A classroom-only workflow supports role switching, reinvestment approve/reject decisions, customer notifications, role changes, and audit events. Real credential authentication, production authorization, service/DAO layers, and MySQL persistence remain incomplete.
