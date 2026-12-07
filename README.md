# Spring Boot Login App

A minimal Spring Boot 3 web application with a modern, responsive login page built with Thymeleaf and secured by Spring Security.

## Requirements

- Java 17+
- Maven 3.6+

## Run

```bash
mvn spring-boot:run
```

Then open <http://localhost:8080> (redirects to `/login`).

## Build a WAR

```bash
mvn clean package
```

This produces `target/login-app.war`. It can be used two ways:

- **Standalone** (embedded Tomcat): `java -jar target/login-app.war`
- **External Tomcat 10+**: copy `login-app.war` to Tomcat's `webapps/` folder and open
  <http://localhost:8080/login-app>

## Demo accounts

| Username | Password   | Role  |
|----------|------------|-------|
| admin    | admin123   | ADMIN |
| user     | password   | USER  |

Users are defined in `src/main/resources/application.properties` under `app.users[*]`.
Passwords are BCrypt-hashed at startup.

## Routes

| Path         | Method | Description                                   |
|--------------|--------|-----------------------------------------------|
| `/`          | GET    | Redirects to `/login` or `/dashboard`         |
| `/login`     | GET    | Login page                                    |
| `/login`     | POST   | Handled by Spring Security                    |
| `/register`  | GET    | Registration (create account) page            |
| `/register`  | POST   | Validates the form, creates the user, redirects to `/login?registered=true` |
| `/dashboard` | GET    | Protected page shown after login              |
| `/logout`    | POST   | Logs out and returns to `/login?logout=true`  |

## Validation and error handling

- **Client side**: HTML5 constraints plus JavaScript checks (username 3–50 chars, password 6+ chars) with inline error messages.
- **Server side**: Spring Security verifies credentials. Wrong credentials redirect to `/login?error=true` and the page shows "Invalid username or password" while keeping the username filled in. Locked/disabled accounts get their own messages.

## Registration

New accounts are created from `/register` (full name, username, email, password + confirmation).
Validation runs on both sides: HTML5 + JavaScript in the browser, and Bean Validation on the server
(username 3-50 chars, letters/numbers/`._-` only; valid email; password 6+ chars; passwords must match;
username must not already exist). Registered users get the `USER` role and are stored in the same
in-memory `UserDetailsManager` as the demo accounts, so they are lost on restart.

## Tests

```bash
mvn test
```

## Project layout

```
src/main/java/com/example/loginapp/
  LoginAppApplication.java        # entry point
  config/SecurityConfig.java      # Spring Security filter chain + in-memory users
  config/LoginFailureHandler.java # maps auth failures to error messages
  config/AppUsersProperties.java  # binds app.users[*] from properties
  controller/AuthController.java  # /, /login, /dashboard
  controller/RegistrationController.java # /register (GET + POST)
  dto/LoginForm.java              # form backing bean with validation annotations
  dto/RegistrationForm.java       # registration form bean with validation annotations
src/main/resources/
  application.properties
  templates/login.html
  templates/register.html
  templates/dashboard.html
  static/css/style.css
```
# mySprintProject_8am_07dec26
