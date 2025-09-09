# User Register API (Spring Boot + Lombok + MySQL)

Simple API to register a user with fields: `id`, `name`, `age`. Uses Lombok and Spring Data JPA.
**Table name is exactly `user`** (quoted with backticks for MySQL).

## Requirements
- Java 17+
- Maven 3.9+
- MySQL 8+
- (IDE note) Lombok plugin enabled

## Setup
1. Create a MySQL database (or use auto-create via JDBC URL):
   ```sql
   CREATE DATABASE userdb;
   ```
2. Edit `src/main/resources/application.properties` with your MySQL username/password.
3. Build and run:
   ```bash
   mvn spring-boot:run
   ```

## API
- **POST** `/api/users` — register a user
  - Request body:
    ```json
    { "name": "Alice", "age": 25 }
    ```
  - Response:
    ```json
    { "id": 1, "name": "Alice", "age": 25 }
    ```

## Notes
- The entity maps to the table name ``user`` using:
  ```java
  @Table(name = "`user`")
  ```
  because `user` is a reserved keyword in MySQL.
- Hibernate `ddl-auto=update` will create/update the table schema automatically.
