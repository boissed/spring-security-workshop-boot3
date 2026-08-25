# Spring Security Workshop - Boot 3

A comprehensive Spring Security demonstration project showcasing multiple authentication mechanisms including form-based login, OAuth2/OIDC (Google), Basic Authentication, and custom authentication providers. This project is an **upgrade of the `spring-security-workshop-code` module**, migrating from **Java 11/Spring Boot 2** to **Java 17/Spring Boot 3** with Jakarta EE.

## Project Description

This application demonstrates Spring Security configurations including:

- **Multiple authentication mechanisms** (Form login, OAuth2/OpenID Connect with Google, Basic Auth, Custom Robot authentication)
- **In-memory session management** (standard Tomcat container sessions)
- **Custom authentication providers** (DanielAuthenticationProvider, RobotAuthenticationProvider)
- **OAuth2 rate limiting** to prevent excessive login attempts
- **In-memory user storage** for demonstration purposes

The application includes both public and private pages, with various authentication methods to access protected resources. This is a workshop/tutorial project focused on demonstrating Spring Security authentication mechanisms.

**Note**: This module uses **in-memory sessions** managed by Tomcat (cookie: `JSESSIONID`). It does NOT include database persistence, Spring Session, JOOQ, or advanced session management.

## Tech Stack

### Core Technologies

- **Java**: 17
- **Spring Boot**: 3.x
- **Jakarta EE**: `jakarta.*` imports (upgraded from `javax.*`)
- **Build Tool**: Gradle

### Key Dependencies

- **Spring Security 6.x** (Boot 3 compatible)
- **Spring OAuth2 Client** - Google OpenID Connect integration
- **Thymeleaf** - Server-side template engine (if used for views)
- **Embedded Tomcat** - Servlet container with standard in-memory session management

### What This Module Does NOT Include

- ❌ Spring Session (no database-backed sessions)
- ❌ JOOQ or JPA (no database operations)
- ❌ Custom IP validation filters
- ❌ Database-backed user roles or permissions
- ❌ Persistent session storage

This is a **simplified workshop module** demonstrating Spring Security authentication mechanisms with in-memory users and sessions.

## Project Structure

### Main Source Structure

**Java Package:** `wf.garnier.devoxx`

- `SecurityConfig.java` - Main security configuration
- `DanielAuthenticationProvider.java` - Custom admin authentication
- `RobotAuthenticationProvider.java` - Robot authentication via headers
- `RateLimiteAuthenticationProviderProcessor.java` - OAuth2 rate limiting

### Resources

**Configuration:**
- `application.yml` - Main application configuration

**Templates** (Thymeleaf):
- `login.html` - Custom login page
- `dashboard.html` - User dashboard after login
- `private.html` - Protected page

**Static Resources:**
- `css/` - Stylesheets
- `js/` - JavaScript files
- `images/` - Image assets

### Build Files

- `build.gradle` - Gradle build configuration
- `settings.gradle` - Gradle settings
- `gradlew` / `gradlew.bat` - Gradle wrapper scripts

## Prerequisites

### Required Software

- **Java 17** or higher (required for Spring Boot 3 and Jakarta EE)
- **Gradle 7.x+** (or use the included Gradle wrapper)
- **IDE** (recommended): IntelliJ IDEA, Eclipse, or VS Code with Java extensions

### Optional but Recommended

- **Git** - For version control
- **Postman or cURL** - For testing REST endpoints
- **Modern Web Browser** - Chrome, Firefox, Edge, or Safari

### Google Cloud Console Setup

For OAuth2/OIDC authentication with Google:

1. Create a Google Cloud account at [console.cloud.google.com](https://console.cloud.google.com)
2. Create a new project (or select existing)
3. Enable **Google+ API** or **Google Identity Services**
4. Create **OAuth 2.0 credentials**:
    - Navigate to **APIs & Services** > **Credentials**
    - Click **Create Credentials** > **OAuth 2.0 Client ID**
    - Application type: **Web application**
    - Add authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
    - Save the **Client ID** and **Client Secret** for configuration

### Environment Setup

Ensure `JAVA_HOME` is set correctly:

```bash
# Linux/Mac
echo $JAVA_HOME

# Windows
echo %JAVA_HOME%
```

Verify Java version:
```bash
java -version
# Should show version 17 or higher
```

## Configuration

### Application Configuration File

**Important:** The `application.yml` file contains sensitive OAuth2 credentials and is not included in the repository.

1. Copy the template file:
   ```bash
   cp src/main/resources/application-example.yml src/main/resources/application.yml
   ```

2. Edit `src/main/resources/application.yml` and replace the placeholders with your actual Google OAuth2 credentials:
    - `YOUR_GOOGLE_CLIENT_ID_HERE` → Your Google Client ID
    - `YOUR_GOOGLE_CLIENT_SECRET_HERE` → Your Google Client Secret

3. **Never commit** the actual `application.yml` file to version control!


### Environment Variables
Set the following environment variables before running:
**Google OAuth2 Credentials:**

```bash
# Linux/Mac
export GOOGLE_CLIENT_ID="your-actual-client-id"
export GOOGLE_CLIENT_SECRET="your-actual-client-secret"

# Windows CMD
set GOOGLE_CLIENT_ID=your-actual-client-id
set GOOGLE_CLIENT_SECRET=your-actual-client-secret

# Windows PowerShell
$env:GOOGLE_CLIENT_ID="your-actual-client-id"
$env:GOOGLE_CLIENT_SECRET="your-actual-client-secret"
```

### In-Memory User Credentials

The application includes a default in-memory user for testing:

- **Username:** `user`
- **Password:** `password`
- **Role:** `ROLE_USER`


### Robot Authentication Password

Custom header-based authentication is configured with:

- **Header:** `x-robot-password`
- **Passwords:** `beep-boop` or `boop-beep`

### Google OAuth2 Configuration

**Redirect URI** (configured in Google Cloud Console):
`http://localhost:8080/login/oauth2/code/google`

**Important:** Ensure this exact URI is added to your Google OAuth2 Client's authorized redirect URIs.
### Security Notes
- **Never commit** actual credentials to version control
- Use environment variables or external configuration for sensitive data
- The password prefix is for demo purposes only - **do not use in production** `{noop}`
- For production, use proper password encoders like BCrypt

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd spring-security-workshop-code-boot3
```
### 2. Configure Environment Variables
Set your Google OAuth2 credentials:

```bash
# Linux/Mac
export GOOGLE_CLIENT_ID="your-actual-client-id"
export GOOGLE_CLIENT_SECRET="your-actual-client-secret"

# Windows CMD
set GOOGLE_CLIENT_ID=your-actual-client-id
set GOOGLE_CLIENT_SECRET=your-actual-client-secret

# Windows PowerShell
$env:GOOGLE_CLIENT_ID="your-actual-client-id"
$env:GOOGLE_CLIENT_SECRET="your-actual-client-secret"
```

### 3. Build the Project
Using Gradle wrapper (recommended):
`./gradlew clean build`

### 4. Run the Application
**Option A: Using Gradle Command Line**
`./gradlew bootRun`

**Option B: Using IntelliJ IDEA Gradle Window**

1. Open the **Gradle** panel (right side of IDE)
2. Navigate to: `spring-security-workshop-code-boot3` > `Tasks` > `application` > `bootRun`
3. Double-click to run

**Option C: Using the JAR File**
`java -jar build/libs/spring-security-workshop-code-boot3-*.jar`

### 5. Access the Application

Open your browser and navigate to:

- **Home/Public page:** http://localhost:8080/
- **Login page:** http://localhost:8080/login
- **Private page** (requires authentication): http://localhost:8080/private

### 6. Test Authentication

Try the different authentication methods:

**Form Login:**

1. Go to http://localhost:8080/private
2. Enter username: `user`
3. Enter password: `password`

**Google OAuth2:**

- Click the "Login with Google" button on the login page
- Authenticate with your Google account

**Basic Authentication (via cURL):**

```bash
curl -u user:password http://localhost:8080/private
```

**Robot Authentication (via cURL):**

```bash
curl --header "x-robot-password: beep-boop" http://localhost:8080/private
```
**Expected response:**

`Welcome to this very private page, ~[Mr Robot]~! 🥳🎉🍾`

## API Endpoints

### Public Endpoints (No Authentication Required)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Public home page - "Hello World!" |
| GET | `/login` | Login page (form & Google OAuth2 button) |
| GET | `/login-error` | Login error page |
| GET | `/error` | Error page |

### Protected Endpoints (Authentication Required)

| Method | Endpoint | Description | Required Role |
|--------|----------|-------------|---------------|
| GET | `/private` | Private page | Authenticated user |

### Authentication Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/login` | Process login form |
| GET | `/oauth2/authorization/google` | Initiate Google OAuth2 login |
| GET | `/login/oauth2/code/google` | OAuth2 callback URL |
| POST | `/logout` | Logout |

## Additional Resources

### Tutorial Video

- **Devoxx YouTube Tutorial**: [Spring Security Workshop](https://www.youtube.com/watch?v=iJ2muJniikY&ab_channel=Devoxx)

### Related Documentation

- **Spring Security Docs**: https://spring.io/projects/spring-security
- **Spring Boot Reference**: https://docs.spring.io/spring-boot/docs/current/reference/html/
- **Spring Session**: https://spring.io/projects/spring-session
- **JOOQ Documentation**: https://www.jooq.org/doc/latest/manual/

### Original Project

This is an upgraded version of the `spring-security-workshop-code` module:

- **Original**: Java 11 + Spring Boot 2
- **This Version**: Java 17 + Spring Boot 3 + Jakarta EE

## Security Features Summary

✅ **Authentication Methods**

- Form-based login with in-memory user (`user` / `password`)
- OAuth2/OIDC (Google) with rate limiting
- HTTP Basic Authentication
- Custom header-based Robot authentication (`x-robot-password`)
- Custom Daniel authentication provider (accepts any password for user `daniel`)

✅ **Session Management**

- **In-memory sessions** managed by Tomcat container
- Cookie name: `JSESSIONID` (standard servlet container cookie)
- Sessions are **NOT** persisted to database
- Sessions lost on server restart

**Note**: This module does not use Spring Session. For database-backed session examples with Redis or JDBC, see the `spring-session` modules in the parent repository.

✅ **Custom Authentication Providers**

- `DanielAuthenticationProvider` - Special admin user that accepts any password
- `RobotAuthenticationProvider` - Header-based authentication with configurable passwords
- `RateLimitedAuthenticationProvider` - Wrapper to prevent OAuth2 login spam

✅ **OAuth2 Rate Limiting**

- Prevents excessive Google login attempts
- Rate-limited OAuth2 authentication (1 attempt per 60 seconds)
- Custom `RateLimiteAuthenticationProviderProcessor` for OIDC providers

✅ **Security Configuration**

- Custom DSL for Robot account configuration (`RobotAccountConfigurer`)
- HTTP Basic authentication support
- Form-based login with custom pages
- OAuth2/OIDC integration with Google

## What This Module Does NOT Include

❌ **Spring Session** - No database-backed session persistence  
❌ **JOOQ or JPA** - No database operations or ORM  
❌ **IP Validation Filters** - No IP-based session validation  
❌ **Database User Storage** - Users are in-memory only  
❌ **Persistent Sessions** - Sessions are lost on restart  
❌ **Advanced CSRF Configuration** - Uses Spring Security defaults

This is a **workshop/demonstration module** focused on showcasing different Spring Security authentication mechanisms with minimal dependencies.

## Troubleshooting

### Common Issues

**Issue: "Rate limited" error on Google login**

- **Cause**: OAuth2 rate limiting is configured to prevent multiple login attempts
- **Solution**: Wait 60 seconds between login attempts
- **Note**: This is intentional security behavior

**Issue: Sessions lost after server restart**

- **Cause**: Sessions are stored in memory (not persisted)
- **Solution**: This is expected behavior - sessions are not persisted to database
- **Note**: For persistent sessions, use Spring Session modules like `spring-session-sample-boot-redis`

**Issue: CSRF token validation fails**

- **Cause**: Missing or invalid CSRF token
- **Solution**:
    1. Ensure cookies are enabled in browser
    2. Verify `CookieCsrfTokenRepository` is configured
    3. For forms: Thymeleaf automatically includes `_csrf` token
    4. For AJAX: Read token from `XSRF-TOKEN` cookie and send as `X-XSRF-TOKEN` header

**Issue: OAuth2 redirect URI mismatch**

- **Cause**: Redirect URI in Google Cloud Console doesn't match application configuration
- **Solution**:
    1. Verify Google Cloud Console has: `http://localhost:8080/login/oauth2/code/google`
    2. Ensure the port matches your server configuration
    3. Check for typos in the URI

**Issue: Application won't start - Port 8080 already in use**

- **Cause**: Another application is using port 8080
- **Solution**:
    1. Stop the other application using port 8080
    2. Or change port in `application.yml`: `server.port: 8081`

**Issue: Google OAuth2 login fails with "invalid_client"**

- **Cause**: Incorrect client ID or client secret
- **Solution**:
    1. Verify environment variables are set correctly
    2. Check for extra spaces or quotes in the credentials
    3. Regenerate credentials in Google Cloud Console if necessary

### Debug Mode

Enable debug logging for Spring Security:

```yaml
logging:
  level:
    org.springframework.security: DEBUG
    wf.garnier.devoxx: DEBUG
```

### Checking Application Health
Verify the application is running:
`curl http://localhost:8080/`

Expected: Redirect to login page or public content

## Production Considerations
⚠️ **Important: This is a workshop/demonstration project**
Before deploying to production, consider:
1. **Remove in-memory users**: Use database-backed authentication
2. **Secure password storage**: Never use prefix in production `{noop}`
3. **Environment variables**: Store all sensitive data in environment variables or secrets management
4. **HTTPS**: Always use HTTPS in production
5. **CORS**: Configure proper CORS policies for your domains
6. **Rate limiting**: Implement comprehensive rate limiting
7. **Logging**: Configure appropriate logging levels (remove DEBUG)
8. **Session timeout**: Adjust based on security requirements
9. **Database**: Use production-grade database with proper backup strategy
10. **Security headers**: Review and adjust CSP and other security headers

## License
See the `LICENSE` file in the project root.
## Contributing
This is a workshop project based on the Devoxx tutorial. For the latest updates and contributions, refer to the original workshop materials.
**Last Updated**: 2026-08-24
**Spring Boot Version**: 3.x
**Java Version**: 17