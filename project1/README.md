# Project 1: JavaFX Login and Registration

A JavaFX desktop application with MySQL-backed registration and login.

## What the application does

- Displays a login screen and a registration screen using FXML.
- Validates required fields, username length, password length, and matching passwords.
- Creates the configured database if it does not exist; the `users` table must already be created.
- Stores PBKDF2 password hashes rather than plain-text passwords.
- Uses prepared SQL statements to protect against SQL injection.
- Runs MySQL operations in background threads so the interface remains responsive.

## Technologies

- Java 21
- JavaFX 21
- FXML and CSS
- Maven
- MySQL Connector/J
- MySQL
- JUnit 5

## MySQL setup

1. Install MySQL and make sure the MySQL server is running.
2. Create a MySQL user that can create databases/tables. The default settings use `root`.
3. Set your MySQL password as an environment variable:

   ```powershell
   $env:DB_PASSWORD = "your_mysql_password"
   ```

4. Run the application:

   ```powershell
   .\mvnw clean javafx:run
   ```

Default database settings are in `src/main/resources/database.properties`:

```properties
db.host=login_system
db.port=3306
db.name=login_system
db.username=root
```

You can override these values with `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and `DB_PASSWORD` environment variables.

## Database setup

When registration or login is first used, `UserRepository` connects to MySQL and creates the configured database if needed:

```sql
CREATE DATABASE IF NOT EXISTS login_system;
```

Create the `users` table yourself in MySQL Workbench before using the application. It must have these columns:

```sql
`id`, `first_name`, `last_name`, `username`, `password`, and `created_at`.
```

The database is not stored in plain Java data structures. It is persistent in MySQL and remains after the application closes.

## Password security

`PasswordUtil` uses PBKDF2WithHmacSHA256 with 120,000 iterations and a unique random 16-byte salt for every password.

The database stores a value in this format:

```text
PBKDF2WithHmacSHA256:120000:<base64-salt>:<base64-derived-key>
```

`PasswordUtil.verify()` derives a key from the entered password and compares it with the stored key. The original password is never stored.

## Application flow

1. `HelloApplication` loads `login.fxml`.
2. The Login and Register buttons change scenes using their controllers.
3. `LoginController` validates input and calls `UserRepository.findByUsername()`.
4. `RegisterController` validates input and calls `UserRepository.usernameExists()` and `UserRepository.registerUser()`.
5. `UserRepository` performs parameterized JDBC queries.
6. `PasswordUtil` hashes passwords during registration and verifies them during login.

## Main source files

- `LoginController.java` — login form handling and login scene navigation.
- `RegisterController.java` — registration form handling and registration scene navigation.
- `UserRepository.java` — MySQL connection, optional database creation, and SQL queries.
- `DatabaseConfig.java` — loads database settings from properties and environment variables.
- `PasswordUtil.java` — password hashing and verification.
- `User.java` — user data returned from MySQL.
- `login.fxml` and `register.fxml` — JavaFX interfaces.
