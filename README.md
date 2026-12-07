# Spring Security 6 Deep-Dive & Authentication Workshop (Boot 3)

[![Java 17](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot 3.3.4](https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security 6](https://img.shields.io/badge/Spring_Security-6.x-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![OAuth2 / OIDC](https://img.shields.io/badge/OAuth2_/_OIDC-Google_Identity-4285F4?style=for-the-badge&logo=google&logoColor=white)](https://developers.google.com/identity/protocols/oauth2)
[![Gradle](https://img.shields.io/badge/Gradle-Build_Tool-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org/)

A hands-on, enterprise-oriented **Spring Security 6** workshop demonstrating custom authentication architecture, composite filter chains, OAuth2/OIDC integration, and rate-limiting decoration in **Spring Boot 3.3+** and **Java 17**.

This project represents a complete migration and architectural upgrade from the Devoxx workshop (originally Java 11 / Spring Boot 2 / `javax.*`) to **Java 17 / Spring Boot 3 / Jakarta EE (`jakarta.*`)**.

---

## Table of Contents

- [Executive Summary & Technical Highlights](#executive-summary--technical-highlights)
- [Architecture & Security Filter Chain](#architecture--security-filter-chain)
- [Authentication Mechanisms & Use Cases](#authentication-mechanisms--use-cases)
- [Technical Stack & Dependencies](#technical-stack--dependencies)
- [Project Directory Structure](#project-directory-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Google Cloud OAuth2 Setup](#google-cloud-oauth2-setup)
  - [Configuration](#configuration)
  - [Build and Run](#build-and-run)
- [Testing Endpoints & Authentication Matrix](#testing-endpoints--authentication-matrix)
- [Key Security Concepts Demonstrated](#key-security-concepts-demonstrated)
- [Troubleshooting](#troubleshooting)
- [Credits & Attribution](#credits--attribution)

---

## Executive Summary & Technical Highlights

This project demonstrates deep internal knowledge of Spring Security's architecture beyond basic boilerplate:

- **Custom Security DSL (`AbstractHttpConfigurer`):** Implemented `RobotAccountConfigurer` to register custom filters and providers fluently inside `HttpSecurity`.
- **Non-Standard Header Authentication:** Dedicated `RobotAccountFilter` extracting custom headers (`x-robot-password`) and constructing custom `Authentication` tokens.
- **Provider Chain Customization:** Multiple `AuthenticationProvider` implementations (`DanielAuthenticationProvider`, `RobotAuthenticationProvider`) working alongside default username/password providers.
- **Dynamic Post-Processing & Rate Limiting:** Intercepting internal Spring Security beans via `ObjectPostProcessor` to decorate the OIDC Authorization Code provider with an in-memory sliding window rate limiter.
- **Multi-Protocol Support:** Form Login, HTTP Basic Auth, Custom HTTP Headers, and OAuth2/OIDC Social Login coexisting seamlessly in a single `SecurityFilterChain`.
- **Standardized In-Memory Session Management:** Employs embedded Tomcat container-managed sessions (`JSESSIONID`) without external session stores.

---

## Architecture & Security Filter Chain

```mermaid
graph TD
    Client[HTTP Client / Browser / cURL] --> FilterChain[SecurityFilterChain]

    subgraph SecurityFilterChain["Spring Security 6 Filter Chain"]
        direction TB
        F1["RobotAccountFilter (custom header x-robot-password)"]
        F2["UsernamePasswordAuthenticationFilter (Form Login)"]
        F3["BasicAuthenticationFilter (HTTP Basic)"]
        F4["OAuth2LoginAuthenticationFilter (Google OIDC)"]
        F5["AuthorizationFilter (authorizeHttpRequests)"]

        F1 --> F2 --> F3 --> F4 --> F5
    end

    subgraph AuthManager["ProviderManager (AuthenticationManager)"]
        AP1["RobotAuthenticationProvider"]
        AP2["DanielAuthenticationProvider"]
        AP3["DaoAuthenticationProvider (InMemoryUserDetailsManager)"]
        AP4["RateLimitedAuthenticationProvider (Decorating OidcAuthorizationCodeAuthenticationProvider)"]
    end

    F1 -. delegates .-> AP1
    F2 -. delegates .-> AP2
    F2 -. delegates .-> AP3
    F3 -. delegates .-> AP3
    F4 -. delegates .-> AP4
    F5 --> Endpoints["HelloWorldController (/ & /private)"]
```

---

## Authentication Mechanisms & Use Cases

| Authentication Type | Principal / Identity | Credentials / Parameters | Description / Purpose |
| :--- | :--- | :--- | :--- |
| **Standard User (Form & Basic)** | `user` (`ROLE_USER`) | `password` | In-memory authentication via `InMemoryUserDetailsManager`. |
| **Special Admin User** | `daniel` (`ROLE_admin`) | *Any password* | Custom `DanielAuthenticationProvider` granting instant admin access. |
| **Custom Robot (Header)** | `Mr Robot` (`ROLE_robot`) | Header: `x-robot-password: beep-boop` | Header-based machine authentication via `RobotAccountFilter`. |
| **Google OAuth2 / OIDC** | Authenticated Google user | Google Cloud OAuth2 Client | Social identity federation extracting full name from `OidcUser`. |
| **Rate-Limited OIDC** | Authenticated Google user | 1 attempt / 60 sec per user | Rejects login spam using `RateLimitedAuthenticationProvider`. |

---

## Technical Stack & Dependencies

| Component | Version / Spec | Purpose |
| :--- | :--- | :--- |
| **Language** | Java 17 | Core runtime (Modern LTS features) |
| **Framework** | Spring Boot 3.3.4 | Core framework and auto-configuration |
| **Security Framework** | Spring Security 6.x | Lambda DSL security configuration & filter chain |
| **Identity / Social** | `spring-boot-starter-oauth2-client` | Google OpenID Connect / OAuth2 integration |
| **Web Runtime** | `spring-boot-starter-web` | REST endpoints and embedded Apache Tomcat |
| **Jakarta EE** | Jakarta Servlet 6.0 | Modern `jakarta.servlet.*` namespace API |
| **Build Tool** | Gradle | Build, dependency, and packaging management |

---

## Project Directory Structure

```text
spring-security-workshop-boot3/
├── src/
│   ├── main/
│   │   ├── java/wf/garnier/devoxx/
│   │   │   ├── DevoxxApplication.java                      # Spring Boot Entry Point
│   │   │   ├── SecurityConfig.java                         # Main SecurityFilterChain Configuration
│   │   │   ├── HelloWorldController.java                   # Public & Private REST Endpoints
│   │   │   │
│   │   │   ├── DanielAuthenticationProvider.java           # Custom Provider: Password-agnostic Admin
│   │   │   ├── RobotAuthentication.java                    # Custom Authentication Token
│   │   │   ├── RobotAuthenticationProvider.java            # Custom Provider: Header Token Validator
│   │   │   ├── RobotAccountFilter.java                     # Custom Filter: Extracts 'x-robot-password'
│   │   │   ├── RobotAccountConfigurer.java                 # Custom AbstractHttpConfigurer DSL
│   │   │   │
│   │   │   ├── RateLimitedAuthenticationProvider.java      # Decorator: Sliding Window Rate Limiter
│   │   │   └── RateLimiteAuthenticationProviderProcessor.java # ObjectPostProcessor for OIDC Provider
│   │   │
│   │   └── resources/
│   │       ├── application-example.yml                     # Configuration template (Credentials)
│   │       └── application.yml                             # Local config (Git-ignored)
│   │
│   └── test/
│       └── java/wf/garnier/devoxx/                         # Integration & Unit Tests
│
├── build.gradle                                            # Gradle build configuration
├── settings.gradle                                         # Project name settings
└── README.md
```

> **Note on Views & Static Resources:**
> This application is built as a lightweight REST/API service. It does not use server-side template engines like Thymeleaf. Default login/logout views are rendered automatically by Spring Security's built-in default page generator. Security rules for `/css/**`, `/js/**`, `/images/**`, and `/favicon.ico` allow standard Spring Boot static resource handling without authentication.

---

## Getting Started

### Prerequisites

- **Java Development Kit (JDK) 17+**
- **Gradle 7.x+** (or use the included wrapper `./gradlew`)
- **Google Cloud Console account** (for OAuth2 login testing)

### Google Cloud OAuth2 Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/).
2. Navigate to **APIs & Services** > **Credentials**.
3. Create an **OAuth 2.0 Client ID** (Application type: **Web application**).
4. Add the Authorized Redirect URI:
   ```text
   http://localhost:8080/login/oauth2/code/google
   ```
5. Note your **Client ID** and **Client Secret**.

### Configuration

Create your `application.yml` from the provided example template:

```bash
cp src/main/resources/application-example.yml src/main/resources/application.yml
```

Edit `src/main/resources/application.yml`:
```yaml
logging.level:
  org.springframework.security: TRACE

spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: YOUR_GOOGLE_CLIENT_ID_HERE
            client-secret: YOUR_GOOGLE_CLIENT_SECRET_HERE
```

### Build and Run

#### Via Gradle CLI
```bash
./gradlew bootRun
```

#### Via IntelliJ IDEA
Open the **Gradle tool window** (`View` > `Tool Windows` > `Gradle`) and navigate to:
`Tasks` > `application` > `bootRun`.

---

## Testing Endpoints & Authentication Matrix

### 1. Public Endpoint (No Auth)

- **Browser URL:** [http://localhost:8080/](http://localhost:8080/)
- **cURL:**
  ```bash
  curl -i http://localhost:8080/
  ```

**Expected Response:**  
`HTTP 200 OK` &mdash; `Hello World!`

---

### 2. HTTP Basic Authentication

```bash
curl -i -u user:password http://localhost:8080/private
```

**Expected Response:**  
```text
Welcome to this very private page, ~[user]~! 🥳🎉🍾
```

---

### 3. Custom Robot Header Authentication

```bash
curl -i --header "x-robot-password: beep-boop" http://localhost:8080/private
```

**Expected Response:**  
```text
Welcome to this very private page, ~[Mr Robot]~! 🥳🎉🍾
```

*Test failure with invalid password:*
```bash
curl -i --header "x-robot-password: wrong-password" http://localhost:8080/private
```
**Expected Response:** `HTTP 401 Unauthorized` &mdash; `You are not Mr Robot...`

---

### 4. Form-Based Login (Browser)

1. Open your browser and navigate to: [http://localhost:8080/private](http://localhost:8080/private)
2. Spring Security intercepts the unauthenticated request and redirects to the default login page: [http://localhost:8080/login](http://localhost:8080/login)

#### Scenario A (Standard User):
- **Username:** `user`
- **Password:** `password`
- **Expected Response:**
  ```text
  Welcome to this very private page, ~[user]~! 🥳🎉🍾
  ```

#### Scenario B (Admin Provider):
- **Username:** `daniel`
- **Password:** *Any password*
- **Expected Response:**
  ```text
  Welcome to this very private page, ~[daniel]~! 🥳🎉🍾
  ```

---

### 5. Google OAuth2 / OpenID Connect & Rate Limiting

1. Navigate to: [http://localhost:8080/login](http://localhost:8080/login)
2. Click the **Google** login link.
3. Authenticate with your Google account.
4. Upon successful login, you are redirected to `/private` where your name is dynamically resolved via `OidcUser.getFullName()`.

**Expected Response:**  
```text
Welcome to this very private page, ~[John Doe]~! 🥳🎉🍾
```

**Rate Limiting Verification:**  
If you log out and attempt to re-authenticate with Google more than once within **60 seconds**, the custom `RateLimitedAuthenticationProvider` intercepts the request:
```text
BadCredentialsException: Cannot log in right now: rate limited
```

---

## Key Security Concepts Demonstrated

### 1. Extending Spring Security DSL with `AbstractHttpConfigurer`
Instead of cluttering the `SecurityConfig` bean, custom configuration logic is encapsulated cleanly:
```java
http.with(new RobotAccountConfigurer(), robot -> robot
    .password("beep-boop")
    .password("boop-beep")
);
```

### 2. ObjectPostProcessor for Bean Decoration
Shows how to tap into Spring Security's internal builder lifecycle to wrap framework-created beans (such as `OidcAuthorizationCodeAuthenticationProvider`) with custom cross-cutting concerns (Rate Limiting) without replacing standard configuration.

### 3. Container vs. Distributed Sessions
- Sessions in this module are **in-memory** and managed directly by the embedded **Tomcat** container via the standard `JSESSIONID` cookie.
- Demonstrates clear separation between in-memory single-node sessions and distributed session stores (like Spring Session with Redis).

---

## Troubleshooting

| Symptom | Cause | Solution |
| :--- | :--- | :--- |
| `Cannot log in right now: rate limited` | OAuth2 login was attempted more than once within 60 seconds. | Wait 60 seconds before initiating another Google login (intentional security rate-limiting). |
| `redirect_uri_mismatch` on Google login | Authorized redirect URI in Google Cloud Console is incorrect. | Ensure `http://localhost:8080/login/oauth2/code/google` is added under Authorized Redirect URIs. |
| `invalid_client` error | Missing or invalid Client ID / Secret in `application.yml`. | Verify credentials in `src/main/resources/application.yml`. |
| Sessions lost on restart | In-memory session lifecycle. | Expected behavior for container-managed in-memory sessions (`JSESSIONID`). |

---

## Credits & Attribution

- **Original Workshop:** Based on the Devoxx Spring Security Workshop by [Daniel Garnier-Moiroux](https://github.com/Kehrlann).
- **Modernization & Upgrade:** Upgraded to **Java 17**, **Spring Boot 3.3.4**, and **Spring Security 6** using modern Lambda DSL configurations and Jakarta EE standards.
```