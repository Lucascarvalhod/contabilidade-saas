# Graph Report - demo  (2026-12-29)

## Corpus Check
- cluster-only mode — file stats not available

## Summary
- 353 nodes · 830 edges · 13 communities (12 shown, 1 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 62 edges (avg confidence: 0.82)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `07c15d2e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthenticationIntegrationTests.java
- User
- Expense.java
- ExpenseRequest.java
- SecurityConfig.java
- ExpenseService.java
- GlobalExceptionHandler.java
- mvnw
- DemoApplication.java
- contabilidade.saas:demo
- AuthController.java
- Plano de implementação — Dashboard de gastos
- JwtAuthenticationFilter.java

## God Nodes (most connected - your core abstractions)
1. `Expense` - 24 edges
2. `ExpenseCategory` - 24 edges
3. `User` - 22 edges
4. `ExpenseService` - 20 edges
5. `AuthenticationIntegrationTests` - 19 edges
6. `GlobalExceptionHandler` - 17 edges
7. `UserRepository` - 16 edges
8. `ExpenseRepository` - 15 edges
9. `JwtService` - 15 edges
10. `AuthService` - 14 edges

## Surprising Connections (you probably didn't know these)
- `API e segurança` --references--> `GlobalExceptionHandler`  [INFERRED]
  DOCS/TASK-DASHBOARD-GASTOS.md → src/main/java/contabilidade/saas/demo/auth/exception/GlobalExceptionHandler.java
- `AuthenticationIntegrationTests` --references--> `ExpenseRepository`  [EXTRACTED]
  src/test/java/contabilidade/saas/demo/auth/AuthenticationIntegrationTests.java → src/main/java/contabilidade/saas/demo/expense/repository/ExpenseRepository.java
- `AuthenticationIntegrationTests` --references--> `JwtService`  [EXTRACTED]
  src/test/java/contabilidade/saas/demo/auth/AuthenticationIntegrationTests.java → src/main/java/contabilidade/saas/demo/security/JwtService.java
- `AuthenticationIntegrationTests` --references--> `UserRepository`  [EXTRACTED]
  src/test/java/contabilidade/saas/demo/auth/AuthenticationIntegrationTests.java → src/main/java/contabilidade/saas/demo/user/repository/UserRepository.java
- `ExpenseIntegrationTests` --references--> `ExpenseRepository`  [EXTRACTED]
  src/test/java/contabilidade/saas/demo/expense/ExpenseIntegrationTests.java → src/main/java/contabilidade/saas/demo/expense/repository/ExpenseRepository.java

## Import Cycles
- None detected.

## Communities (13 total, 1 thin omitted)

### Community 0 - "AuthenticationIntegrationTests.java"
Cohesion: 0.10
Nodes (21): assertthat, autowired, csrf, get, header, jsonpath, mediatype, mvcresult (+13 more)

### Community 1 - "User"
Cohesion: 0.10
Nodes (17): jakarta.servlet.http.Cookie, optional, org.springframework.data.jpa.repository.JpaRepository, org.springframework.security.crypto.password.PasswordEncoder, org.springframework.stereotype.Service, org.springframework.transaction.annotation.Transactional, param, AuthResponse (+9 more)

### Community 2 - "Expense.java"
Cohesion: 0.14
Nodes (14): column, enumerated, enumtype, fetchtype, generatedvalue, id, jakarta.persistence.Entity, jakarta.persistence.PrePersist (+6 more)

### Community 3 - "ExpenseRequest.java"
Cohesion: 0.28
Nodes (6): decimalmin, digits, email, notblank, notnull, size

### Community 4 - "SecurityConfig.java"
Cohesion: 0.13
Nodes (17): abstracthttpconfigurer, bcryptpasswordencoder, cookiecsrftokenrepository, corsconfiguration, httpmethod, httpstatusentrypoint, org.springframework.context.annotation.Bean, org.springframework.context.annotation.Configuration (+9 more)

### Community 5 - "ExpenseService.java"
Cohesion: 0.05
Nodes (43): arrays, authenticationprincipal, bigdecimal, chronounit, com.fasterxml.jackson.annotation.JsonCreator, com.fasterxml.jackson.annotation.JsonValue, comparator, datetimeformat (+35 more)

### Community 6 - "GlobalExceptionHandler.java"
Cohesion: 0.14
Nodes (15): linkedhashmap, map, org.springframework.dao.DataIntegrityViolationException, org.springframework.http.converter.HttpMessageNotReadableException, org.springframework.http.ResponseEntity, org.springframework.web.bind.annotation.ExceptionHandler, org.springframework.web.bind.annotation.RestControllerAdvice, org.springframework.web.bind.MethodArgumentNotValidException (+7 more)

### Community 7 - "mvnw"
Cohesion: 0.38
Nodes (8): mvnw script, clean(), die(), exec_maven(), hash_string(), set_java_home(), trim(), verbose()

### Community 8 - "DemoApplication.java"
Cohesion: 0.50
Nodes (3): org.springframework.boot.autoconfigure.SpringBootApplication, springapplication, DemoApplication

### Community 10 - "AuthController.java"
Cohesion: 0.10
Nodes (19): claims, date, duration, httpheaders, instant, javax.crypto.SecretKey, jwts, keys (+11 more)

### Community 11 - "Plano de implementação — Dashboard de gastos"
Cohesion: 0.33
Nodes (5): API e segurança, Dashboard e contrato do front-end, Migrações e testes, Modelo e regras de negócio, Plano de implementação — Dashboard de gastos

### Community 13 - "JwtAuthenticationFilter.java"
Cohesion: 0.08
Nodes (31): cookie, enumeration, invalidcsrftokenexception, ioexception, jakarta.servlet.FilterChain, jakarta.servlet.http.HttpServletRequest, jakarta.servlet.http.HttpServletResponse, locale (+23 more)

## Knowledge Gaps
- **9 isolated node(s):** `Dashboard e contrato do front-end`, `Migrações e testes`, `Modelo e regras de negócio`, `ALIMENTACAO`, `LAZER` (+4 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 87 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **1 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ExpenseCategory` connect `ExpenseService.java` to `AuthenticationIntegrationTests.java`, `User`, `ExpenseRequest.java`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **Why does `JwtService` connect `User` to `AuthenticationIntegrationTests.java`, `AuthController.java`, `JwtAuthenticationFilter.java`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Why does `User` connect `User` to `AuthenticationIntegrationTests.java`, `Expense.java`, `ExpenseService.java`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **What connects `Dashboard e contrato do front-end`, `Migrações e testes`, `Modelo e regras de negócio` to the rest of the system?**
  _9 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthenticationIntegrationTests.java` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.10121951219512196 - nodes in this community are weakly interconnected._
- **Should `Expense.java` be split into smaller, more focused modules?**
  _Cohesion score 0.14210526315789473 - nodes in this community are weakly interconnected._