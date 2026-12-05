# Graph Report - demo  (2026-12-04)

## Corpus Check
- cluster-only mode — file stats not available

## Summary
- 184 nodes · 342 edges · 10 communities (9 shown, 1 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 18 edges (avg confidence: 0.82)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8fa311fc`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthenticationIntegrationTests.java
- AuthService.java
- User
- AuthController.java
- SecurityConfig.java
- JwtAuthenticationFilter.java
- GlobalExceptionHandler.java
- mvnw
- DemoApplication.java
- contabilidade.saas:demo

## God Nodes (most connected - your core abstractions)
1. `User` - 16 edges
2. `AuthService` - 12 edges
3. `AuthenticationIntegrationTests` - 11 edges
4. `JwtService` - 11 edges
5. `UserRepository` - 10 edges
6. `GlobalExceptionHandler` - 10 edges
7. `RegisterRequest` - 9 edges
8. `AuthController` - 9 edges
9. `JwtAuthenticationFilter` - 9 edges
10. `LoginRequest` - 7 edges

## Surprising Connections (you probably didn't know these)
- `AuthenticationIntegrationTests` --references--> `UserRepository`  [EXTRACTED]
  src/test/java/contabilidade/saas/demo/auth/AuthenticationIntegrationTests.java → src/main/java/contabilidade/saas/demo/user/repository/UserRepository.java
- `AuthController` --references--> `AuthService`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/auth/controller/AuthController.java → src/main/java/contabilidade/saas/demo/auth/service/AuthService.java
- `JwtAuthenticationFilter` --references--> `JwtService`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/security/JwtAuthenticationFilter.java → src/main/java/contabilidade/saas/demo/security/JwtService.java
- `UserRepository` --references--> `User`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/user/repository/UserRepository.java → src/main/java/contabilidade/saas/demo/user/entity/User.java
- `AuthService` --references--> `JwtService`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/auth/service/AuthService.java → src/main/java/contabilidade/saas/demo/security/JwtService.java

## Import Cycles
- None detected.

## Communities (10 total, 1 thin omitted)

### Community 0 - "AuthenticationIntegrationTests.java"
Cohesion: 0.11
Nodes (22): assertthat, autowired, csrf, email, header, jsonpath, mediatype, notblank (+14 more)

### Community 1 - "AuthService.java"
Cohesion: 0.11
Nodes (19): claims, date, duration, instant, javax.crypto.SecretKey, jwts, keys, optional (+11 more)

### Community 2 - "User"
Cohesion: 0.11
Nodes (11): column, generatedvalue, id, jakarta.persistence.Entity, jakarta.persistence.PrePersist, jakarta.persistence.PreUpdate, jakarta.persistence.Table, localdatetime (+3 more)

### Community 3 - "AuthController.java"
Cohesion: 0.13
Nodes (14): httpheaders, org.springframework.http.ResponseCookie, org.springframework.security.web.csrf.CsrfToken, org.springframework.web.bind.annotation.GetMapping, org.springframework.web.bind.annotation.PostMapping, org.springframework.web.bind.annotation.RequestMapping, org.springframework.web.bind.annotation.RestController, requestbody (+6 more)

### Community 4 - "SecurityConfig.java"
Cohesion: 0.12
Nodes (18): abstracthttpconfigurer, bcryptpasswordencoder, cookiecsrftokenrepository, corsconfiguration, httpmethod, httpstatusentrypoint, list, org.springframework.context.annotation.Bean (+10 more)

### Community 5 - "JwtAuthenticationFilter.java"
Cohesion: 0.16
Nodes (13): ioexception, jakarta.servlet.FilterChain, jakarta.servlet.http.Cookie, jakarta.servlet.http.HttpServletRequest, jakarta.servlet.http.HttpServletResponse, org.springframework.stereotype.Component, org.springframework.web.filter.OncePerRequestFilter, Override (+5 more)

### Community 6 - "GlobalExceptionHandler.java"
Cohesion: 0.28
Nodes (11): linkedhashmap, loggerfactory, map, org.slf4j.Logger, org.springframework.dao.DataIntegrityViolationException, org.springframework.http.ResponseEntity, org.springframework.web.bind.annotation.ExceptionHandler, org.springframework.web.bind.annotation.RestControllerAdvice (+3 more)

### Community 7 - "mvnw"
Cohesion: 0.38
Nodes (8): mvnw script, clean(), die(), exec_maven(), hash_string(), set_java_home(), trim(), verbose()

### Community 8 - "DemoApplication.java"
Cohesion: 0.50
Nodes (3): org.springframework.boot.autoconfigure.SpringBootApplication, springapplication, DemoApplication

## Knowledge Gaps
- **1 isolated node(s):** `contabilidade.saas:demo`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 55 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **1 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `User` to `AuthenticationIntegrationTests.java`, `AuthService.java`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Why does `JwtService` connect `AuthService.java` to `User`, `JwtAuthenticationFilter.java`?**
  _High betweenness centrality (0.097) - this node is a cross-community bridge._
- **Why does `JwtAuthenticationFilter` connect `JwtAuthenticationFilter.java` to `AuthService.java`, `SecurityConfig.java`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **What connects `contabilidade.saas:demo` to the rest of the system?**
  _1 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthenticationIntegrationTests.java` be split into smaller, more focused modules?**
  _Cohesion score 0.10574712643678161 - nodes in this community are weakly interconnected._
- **Should `AuthService.java` be split into smaller, more focused modules?**
  _Cohesion score 0.10837438423645321 - nodes in this community are weakly interconnected._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.1076923076923077 - nodes in this community are weakly interconnected._