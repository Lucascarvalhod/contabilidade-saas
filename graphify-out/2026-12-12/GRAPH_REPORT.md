# Graph Report - demo  (2026-12-12)

## Corpus Check
- 26 files · ~8,591 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: .properties 5, (none) 4, .example 1)

## Summary
- 245 nodes · 431 edges · 13 communities (11 shown, 2 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 26 edges (avg confidence: 0.82)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `232490a0`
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
- PLANO DE IMPLEMENTAÇÃO — AUTENTICAÇÃO COM SPRING BOOT
- 3. Arquitetura obrigatória

## God Nodes (most connected - your core abstractions)
1. `PLANO DE IMPLEMENTAÇÃO — AUTENTICAÇÃO COM SPRING BOOT` - 24 edges
2. `User` - 16 edges
3. `AuthenticationIntegrationTests` - 15 edges
4. `AuthService` - 14 edges
5. `JwtService` - 13 edges
6. `GlobalExceptionHandler` - 12 edges
7. `UserRepository` - 10 edges
8. `AuthController` - 9 edges
9. `RegisterRequest` - 9 edges
10. `JwtAuthenticationFilter` - 9 edges

## Surprising Connections (you probably didn't know these)
- `14. Tratamento global de exceções` --references--> `GlobalExceptionHandler`  [INFERRED]
  DOCS/TASK-AUTHENTICATION.md → src/main/java/contabilidade/saas/demo/auth/exception/GlobalExceptionHandler.java
- `AuthController` --references--> `AuthService`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/auth/controller/AuthController.java → src/main/java/contabilidade/saas/demo/auth/service/AuthService.java
- `JwtAuthenticationFilter` --references--> `JwtService`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/security/JwtAuthenticationFilter.java → src/main/java/contabilidade/saas/demo/security/JwtService.java
- `AuthenticationIntegrationTests` --references--> `JwtService`  [EXTRACTED]
  src/test/java/contabilidade/saas/demo/auth/AuthenticationIntegrationTests.java → src/main/java/contabilidade/saas/demo/security/JwtService.java
- `UserRepository` --references--> `User`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/user/repository/UserRepository.java → src/main/java/contabilidade/saas/demo/user/entity/User.java

## Import Cycles
- None detected.

## Communities (13 total, 2 thin omitted)

### Community 0 - "AuthenticationIntegrationTests.java"
Cohesion: 0.09
Nodes (23): assertthat, autowired, csrf, email, get, header, jsonpath, mediatype (+15 more)

### Community 1 - "AuthService.java"
Cohesion: 0.11
Nodes (19): claims, date, duration, instant, javax.crypto.SecretKey, jwts, keys, optional (+11 more)

### Community 2 - "User"
Cohesion: 0.12
Nodes (11): column, generatedvalue, id, jakarta.persistence.Entity, jakarta.persistence.PrePersist, jakarta.persistence.PreUpdate, jakarta.persistence.Table, localdatetime (+3 more)

### Community 3 - "AuthController.java"
Cohesion: 0.13
Nodes (15): cookie, httpheaders, jakarta.servlet.http.HttpServletRequest, org.springframework.http.ResponseCookie, org.springframework.security.web.csrf.CsrfToken, org.springframework.web.bind.annotation.GetMapping, org.springframework.web.bind.annotation.PostMapping, org.springframework.web.bind.annotation.RestController (+7 more)

### Community 4 - "SecurityConfig.java"
Cohesion: 0.12
Nodes (18): abstracthttpconfigurer, bcryptpasswordencoder, cookiecsrftokenrepository, corsconfiguration, httpmethod, httpstatusentrypoint, list, org.springframework.context.annotation.Bean (+10 more)

### Community 5 - "JwtAuthenticationFilter.java"
Cohesion: 0.15
Nodes (12): ioexception, jakarta.servlet.FilterChain, jakarta.servlet.http.Cookie, jakarta.servlet.http.HttpServletResponse, org.springframework.stereotype.Component, org.springframework.web.filter.OncePerRequestFilter, Override, securitycontextholder (+4 more)

### Community 6 - "GlobalExceptionHandler.java"
Cohesion: 0.22
Nodes (12): linkedhashmap, loggerfactory, map, org.slf4j.Logger, org.springframework.dao.DataIntegrityViolationException, org.springframework.http.ResponseEntity, org.springframework.web.bind.annotation.ExceptionHandler, org.springframework.web.bind.annotation.RestControllerAdvice (+4 more)

### Community 7 - "mvnw"
Cohesion: 0.38
Nodes (8): mvnw script, clean(), die(), exec_maven(), hash_string(), set_java_home(), trim(), verbose()

### Community 8 - "DemoApplication.java"
Cohesion: 0.50
Nodes (3): org.springframework.boot.autoconfigure.SpringBootApplication, springapplication, DemoApplication

### Community 10 - "PLANO DE IMPLEMENTAÇÃO — AUTENTICAÇÃO COM SPRING BOOT"
Cohesion: 0.05
Nodes (41): 10. JwtService, 11. AuthService — REGISTER, 12. AuthService — LOGIN, 13. AuthController, 14. Tratamento global de exceções, 15. Spring Security, 16. Configuração CORS — React localhost:3000, 17. Integração com React (+33 more)

### Community 11 - "3. Arquitetura obrigatória"
Cohesion: 0.29
Nodes (7): 3. Arquitetura obrigatória, Config, Controller, Entity, Repository, Service, Utils / Services auxiliares

## Knowledge Gaps
- **39 isolated node(s):** `contabilidade.saas:demo`, `1. Objetivo`, `2. Ambiente de desenvolvimento`, `Controller`, `Service` (+34 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 99 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **2 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `PLANO DE IMPLEMENTAÇÃO — AUTENTICAÇÃO COM SPRING BOOT` connect `PLANO DE IMPLEMENTAÇÃO — AUTENTICAÇÃO COM SPRING BOOT` to `3. Arquitetura obrigatória`?**
  _High betweenness centrality (0.320) - this node is a cross-community bridge._
- **Why does `GlobalExceptionHandler` connect `GlobalExceptionHandler.java` to `PLANO DE IMPLEMENTAÇÃO — AUTENTICAÇÃO COM SPRING BOOT`?**
  _High betweenness centrality (0.298) - this node is a cross-community bridge._
- **Why does `14. Tratamento global de exceções` connect `PLANO DE IMPLEMENTAÇÃO — AUTENTICAÇÃO COM SPRING BOOT` to `GlobalExceptionHandler.java`?**
  _High betweenness centrality (0.290) - this node is a cross-community bridge._
- **What connects `contabilidade.saas:demo`, `1. Objetivo`, `2. Ambiente de desenvolvimento` to the rest of the system?**
  _39 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthenticationIntegrationTests.java` be split into smaller, more focused modules?**
  _Cohesion score 0.09243697478991597 - nodes in this community are weakly interconnected._
- **Should `AuthService.java` be split into smaller, more focused modules?**
  _Cohesion score 0.10837438423645321 - nodes in this community are weakly interconnected._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.11692307692307692 - nodes in this community are weakly interconnected._