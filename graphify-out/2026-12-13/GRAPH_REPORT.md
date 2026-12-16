# Graph Report - demo  (2026-12-13)

## Corpus Check
- 39 files · ~7,709 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: .properties 5, (none) 4, .example 1)

## Summary
- 311 nodes · 717 edges · 13 communities (11 shown, 2 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 49 edges (avg confidence: 0.81)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9531a7d7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthenticationIntegrationTests.java
- AuthService.java
- User
- AuthController.java
- SecurityConfig.java
- ExpenseController.java
- GlobalExceptionHandler.java
- mvnw
- DemoApplication.java
- contabilidade.saas:demo
- Expense
- Plano de implementação — Dashboard de gastos

## God Nodes (most connected - your core abstractions)
1. `Expense` - 24 edges
2. `ExpenseCategory` - 24 edges
3. `User` - 22 edges
4. `ExpenseService` - 18 edges
5. `GlobalExceptionHandler` - 16 edges
6. `JwtService` - 15 edges
7. `UserRepository` - 15 edges
8. `AuthenticationIntegrationTests` - 15 edges
9. `AuthService` - 14 edges
10. `ExpenseResponse` - 13 edges

## Surprising Connections (you probably didn't know these)
- `API e segurança` --references--> `GlobalExceptionHandler`  [INFERRED]
  DOCS/TASK-DASHBOARD-GASTOS.md → src/main/java/contabilidade/saas/demo/auth/exception/GlobalExceptionHandler.java
- `AuthController` --references--> `AuthService`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/auth/controller/AuthController.java → src/main/java/contabilidade/saas/demo/auth/service/AuthService.java
- `ApiResponse` --references--> `UserResponse`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/auth/dto/ApiResponse.java → src/main/java/contabilidade/saas/demo/auth/dto/UserResponse.java
- `AuthService` --references--> `UserRepository`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/auth/service/AuthService.java → src/main/java/contabilidade/saas/demo/user/repository/UserRepository.java
- `CategoryExpense` --references--> `ExpenseCategory`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/expense/dto/ExpenseDashboardResponse.java → src/main/java/contabilidade/saas/demo/expense/entity/ExpenseCategory.java

## Import Cycles
- None detected.

## Communities (13 total, 2 thin omitted)

### Community 0 - "AuthenticationIntegrationTests.java"
Cohesion: 0.11
Nodes (20): assertthat, autowired, csrf, get, header, jsonpath, mediatype, options (+12 more)

### Community 1 - "AuthService.java"
Cohesion: 0.06
Nodes (30): claims, date, ioexception, jakarta.servlet.FilterChain, jakarta.servlet.http.Cookie, jakarta.servlet.http.HttpServletRequest, jakarta.servlet.http.HttpServletResponse, javax.crypto.SecretKey (+22 more)

### Community 2 - "User"
Cohesion: 0.13
Nodes (15): column, enumerated, enumtype, fetchtype, generatedvalue, id, jakarta.persistence.Entity, jakarta.persistence.PrePersist (+7 more)

### Community 3 - "AuthController.java"
Cohesion: 0.10
Nodes (18): cookie, decimalmin, digits, duration, email, httpheaders, notblank, notnull (+10 more)

### Community 4 - "SecurityConfig.java"
Cohesion: 0.12
Nodes (18): abstracthttpconfigurer, bcryptpasswordencoder, cookiecsrftokenrepository, corsconfiguration, httpmethod, httpstatusentrypoint, list, org.springframework.context.annotation.Bean (+10 more)

### Community 5 - "ExpenseController.java"
Cohesion: 0.08
Nodes (31): authenticationprincipal, bigdecimal, comparator, datetimeformat, java.time.YearMonth, locale, month, optional (+23 more)

### Community 6 - "GlobalExceptionHandler.java"
Cohesion: 0.16
Nodes (16): instant, linkedhashmap, loggerfactory, map, org.slf4j.Logger, org.springframework.dao.DataIntegrityViolationException, org.springframework.http.converter.HttpMessageNotReadableException, org.springframework.http.ResponseEntity (+8 more)

### Community 7 - "mvnw"
Cohesion: 0.38
Nodes (8): mvnw script, clean(), die(), exec_maven(), hash_string(), set_java_home(), trim(), verbose()

### Community 8 - "DemoApplication.java"
Cohesion: 0.50
Nodes (3): org.springframework.boot.autoconfigure.SpringBootApplication, springapplication, DemoApplication

### Community 10 - "Expense"
Cohesion: 0.10
Nodes (14): arrays, com.fasterxml.jackson.annotation.JsonCreator, com.fasterxml.jackson.annotation.JsonValue, localdate, org.springframework.web.bind.annotation.PutMapping, ExpenseRequest, ExpenseResponse, Expense (+6 more)

### Community 11 - "Plano de implementação — Dashboard de gastos"
Cohesion: 0.33
Nodes (5): API e segurança, Dashboard e contrato do front-end, Migrações e testes, Modelo e regras de negócio, Plano de implementação — Dashboard de gastos

## Knowledge Gaps
- **9 isolated node(s):** `contabilidade.saas:demo`, `MORADIA`, `ALIMENTACAO`, `TRANSPORTE`, `LAZER` (+4 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 79 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **2 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `User` to `AuthenticationIntegrationTests.java`, `AuthService.java`, `Expense`, `ExpenseController.java`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Why does `ExpenseCategory` connect `Expense` to `AuthenticationIntegrationTests.java`, `AuthController.java`, `ExpenseController.java`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Why does `JwtService` connect `AuthService.java` to `AuthenticationIntegrationTests.java`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **What connects `contabilidade.saas:demo`, `MORADIA`, `ALIMENTACAO` to the rest of the system?**
  _9 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthenticationIntegrationTests.java` be split into smaller, more focused modules?**
  _Cohesion score 0.10810810810810811 - nodes in this community are weakly interconnected._
- **Should `AuthService.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06289308176100629 - nodes in this community are weakly interconnected._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.13 - nodes in this community are weakly interconnected._