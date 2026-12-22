# Graph Report - demo  (2026-12-21)

## Corpus Check
- cluster-only mode — file stats not available

## Summary
- 341 nodes · 796 edges · 13 communities (11 shown, 2 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 54 edges (avg confidence: 0.81)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `fdd2b1ef`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthenticationIntegrationTests.java
- AuthController.java
- Expense
- ExpenseRequest.java
- SecurityConfig.java
- ExpenseController.java
- GlobalExceptionHandler.java
- mvnw
- DemoApplication.java
- contabilidade.saas:demo
- Plano de implementação — Dashboard de gastos
- JwtAuthenticationFilter.java

## God Nodes (most connected - your core abstractions)
1. `Expense` - 24 edges
2. `ExpenseCategory` - 24 edges
3. `User` - 22 edges
4. `AuthenticationIntegrationTests` - 19 edges
5. `ExpenseService` - 18 edges
6. `GlobalExceptionHandler` - 16 edges
7. `JwtService` - 15 edges
8. `UserRepository` - 15 edges
9. `AuthService` - 14 edges
10. `ExpenseRepository` - 14 edges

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

## Communities (13 total, 2 thin omitted)

### Community 0 - "AuthenticationIntegrationTests.java"
Cohesion: 0.10
Nodes (21): assertthat, autowired, csrf, get, header, jsonpath, mediatype, mvcresult (+13 more)

### Community 1 - "AuthController.java"
Cohesion: 0.07
Nodes (28): claims, date, duration, httpheaders, jakarta.servlet.http.Cookie, javax.crypto.SecretKey, jwts, keys (+20 more)

### Community 2 - "Expense"
Cohesion: 0.07
Nodes (25): arrays, column, com.fasterxml.jackson.annotation.JsonCreator, com.fasterxml.jackson.annotation.JsonValue, enumerated, enumtype, fetchtype, generatedvalue (+17 more)

### Community 3 - "ExpenseRequest.java"
Cohesion: 0.28
Nodes (6): decimalmin, digits, email, notblank, notnull, size

### Community 4 - "SecurityConfig.java"
Cohesion: 0.13
Nodes (17): abstracthttpconfigurer, bcryptpasswordencoder, cookiecsrftokenrepository, corsconfiguration, httpmethod, httpstatusentrypoint, org.springframework.context.annotation.Bean, org.springframework.context.annotation.Configuration (+9 more)

### Community 5 - "ExpenseController.java"
Cohesion: 0.07
Nodes (35): authenticationprincipal, bigdecimal, comparator, datetimeformat, java.time.YearMonth, list, localdate, month (+27 more)

### Community 6 - "GlobalExceptionHandler.java"
Cohesion: 0.15
Nodes (15): instant, linkedhashmap, map, org.springframework.dao.DataIntegrityViolationException, org.springframework.http.converter.HttpMessageNotReadableException, org.springframework.http.ResponseEntity, org.springframework.web.bind.annotation.ExceptionHandler, org.springframework.web.bind.annotation.RestControllerAdvice (+7 more)

### Community 7 - "mvnw"
Cohesion: 0.38
Nodes (8): mvnw script, clean(), die(), exec_maven(), hash_string(), set_java_home(), trim(), verbose()

### Community 8 - "DemoApplication.java"
Cohesion: 0.50
Nodes (3): org.springframework.boot.autoconfigure.SpringBootApplication, springapplication, DemoApplication

### Community 11 - "Plano de implementação — Dashboard de gastos"
Cohesion: 0.33
Nodes (5): API e segurança, Dashboard e contrato do front-end, Migrações e testes, Modelo e regras de negócio, Plano de implementação — Dashboard de gastos

### Community 13 - "JwtAuthenticationFilter.java"
Cohesion: 0.08
Nodes (31): cookie, enumeration, invalidcsrftokenexception, ioexception, jakarta.servlet.FilterChain, jakarta.servlet.http.HttpServletRequest, jakarta.servlet.http.HttpServletResponse, locale (+23 more)

## Knowledge Gaps
- **9 isolated node(s):** `Dashboard e contrato do front-end`, `Migrações e testes`, `Modelo e regras de negócio`, `ALIMENTACAO`, `LAZER` (+4 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 83 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **2 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `JwtService` connect `AuthController.java` to `AuthenticationIntegrationTests.java`, `JwtAuthenticationFilter.java`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Why does `ExpenseCategory` connect `Expense` to `AuthenticationIntegrationTests.java`, `ExpenseRequest.java`, `ExpenseController.java`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Why does `User` connect `Expense` to `AuthenticationIntegrationTests.java`, `AuthController.java`, `ExpenseController.java`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **What connects `Dashboard e contrato do front-end`, `Migrações e testes`, `Modelo e regras de negócio` to the rest of the system?**
  _9 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthenticationIntegrationTests.java` be split into smaller, more focused modules?**
  _Cohesion score 0.10121951219512196 - nodes in this community are weakly interconnected._
- **Should `AuthController.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06662770309760374 - nodes in this community are weakly interconnected._
- **Should `Expense` be split into smaller, more focused modules?**
  _Cohesion score 0.07474747474747474 - nodes in this community are weakly interconnected._