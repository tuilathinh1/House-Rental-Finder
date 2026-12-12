# Backend Spring Boot

The backend provides the API, business rules, authorization and MySQL access. See the [main README](../README.md) for setup.

Run `mvn test` from `backend/`. The Java tests use an isolated H2 database; verify the real MySQL environment separately.

`src/main/java/com/university/houserental/` contains controllers, services, repositories, entities, DTOs, configuration and exception handling. `src/main/resources/` contains configuration and legacy Thymeleaf pages; `src/test/` contains tests. `pom.xml` declares Maven dependencies.
