# Graph Report - demo  (2026-12-18)

## Corpus Check
- 40 files · ~8,048 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: .properties 5, (none) 4, .example 1)

## Summary
- 325 nodes · 759 edges · 15 communities (12 shown, 3 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 52 edges (avg confidence: 0.81)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `14dec0a4`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AuthenticationIntegrationTests.java
- AuthController.java
- User
- ExpenseRepository.java
- SecurityConfig.java
- ExpenseController.java
- GlobalExceptionHandler.java
- mvnw
- DemoApplication.java
- contabilidade.saas:demo
- ExpenseCategory.java
- Plano de implementação — Dashboard de gastos
- JwtAuthenticationFilter.java
- cookiecsrftokenrepository

## God Nodes (most connected - your core abstractions)
1. `Expense` - 24 edges
2. `ExpenseCategory` - 24 edges
3. `User` - 22 edges
4. `ExpenseService` - 18 edges
5. `GlobalExceptionHandler` - 16 edges
6. `AuthenticationIntegrationTests` - 16 edges
7. `JwtService` - 15 edges
8. `UserRepository` - 15 edges
9. `AuthService` - 14 edges
10. `ExpenseResponse` - 13 edges

## Surprising Connections (you probably didn't know these)
- `API e segurança` --references--> `GlobalExceptionHandler`  [INFERRED]
  DOCS/TASK-DASHBOARD-GASTOS.md → src/main/java/contabilidade/saas/demo/auth/exception/GlobalExceptionHandler.java
- `AuthService` --references--> `JwtService`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/auth/service/AuthService.java → src/main/java/contabilidade/saas/demo/security/JwtService.java
- `AuthService` --references--> `UserRepository`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/auth/service/AuthService.java → src/main/java/contabilidade/saas/demo/user/repository/UserRepository.java
- `Expense` --references--> `User`  [EXTRACTED]
  src/main/java/contabilidade/saas/demo/expense/entity/Expense.java → src/main/java/contabilidade/saas/demo/user/entity/User.java
- `ExpenseIntegrationTests` --references--> `ExpenseRepository`  [EXTRACTED]
  src/test/java/contabilidade/saas/demo/expense/ExpenseIntegrationTests.java → src/main/java/contabilidade/saas/demo/expense/repository/ExpenseRepository.java

## Import Cycles
- None detected.

## Communities (15 total, 3 thin omitted)

### Community 0 - "AuthenticationIntegrationTests.java"
Cohesion: 0.09
Nodes (27): assertthat, autowired, csrf, email, get, header, jsonpath, mediatype (+19 more)

### Community 1 - "AuthController.java"
Cohesion: 0.07
Nodes (24): claims, date, duration, httpheaders, jakarta.servlet.http.Cookie, javax.crypto.SecretKey, jwts, keys (+16 more)

### Community 2 - "User"
Cohesion: 0.11
Nodes (15): column, enumerated, enumtype, fetchtype, generatedvalue, id, jakarta.persistence.Entity, jakarta.persistence.PrePersist (+7 more)

### Community 3 - "ExpenseRepository.java"
Cohesion: 0.19
Nodes (10): bigdecimal, decimalmin, digits, list, localdate, notnull, optional, org.springframework.data.jpa.repository.JpaRepository (+2 more)

### Community 4 - "SecurityConfig.java"
Cohesion: 0.14
Nodes (16): abstracthttpconfigurer, bcryptpasswordencoder, corsconfiguration, httpmethod, httpstatusentrypoint, org.springframework.context.annotation.Bean, org.springframework.context.annotation.Configuration, org.springframework.http.HttpStatus (+8 more)

### Community 5 - "ExpenseController.java"
Cohesion: 0.06
Nodes (37): authenticationprincipal, comparator, datetimeformat, java.time.YearMonth, locale, month, org.springframework.data.domain.Page, org.springframework.data.domain.Pageable (+29 more)

### Community 6 - "GlobalExceptionHandler.java"
Cohesion: 0.18
Nodes (14): instant, linkedhashmap, map, org.springframework.dao.DataIntegrityViolationException, org.springframework.http.converter.HttpMessageNotReadableException, org.springframework.http.ResponseEntity, org.springframework.web.bind.annotation.ExceptionHandler, org.springframework.web.bind.annotation.RestControllerAdvice (+6 more)

### Community 7 - "mvnw"
Cohesion: 0.38
Nodes (8): mvnw script, clean(), die(), exec_maven(), hash_string(), set_java_home(), trim(), verbose()

### Community 8 - "DemoApplication.java"
Cohesion: 0.50
Nodes (3): org.springframework.boot.autoconfigure.SpringBootApplication, springapplication, DemoApplication

### Community 10 - "ExpenseCategory.java"
Cohesion: 0.40
Nodes (3): arrays, com.fasterxml.jackson.annotation.JsonCreator, com.fasterxml.jackson.annotation.JsonValue

### Community 11 - "Plano de implementação — Dashboard de gastos"
Cohesion: 0.33
Nodes (5): API e segurança, Dashboard e contrato do front-end, Migrações e testes, Modelo e regras de negócio, Plano de implementação — Dashboard de gastos

### Community 13 - "JwtAuthenticationFilter.java"
Cohesion: 0.11
Nodes (22): cookie, enumeration, invalidcsrftokenexception, ioexception, jakarta.servlet.FilterChain, jakarta.servlet.http.HttpServletRequest, jakarta.servlet.http.HttpServletResponse, loggerfactory (+14 more)

## Knowledge Gaps
- **9 isolated node(s):** `contabilidade.saas:demo`, `MORADIA`, `ALIMENTACAO`, `TRANSPORTE`, `LAZER` (+4 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 78 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **3 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ExpenseCategory` connect `ExpenseController.java` to `AuthenticationIntegrationTests.java`, `ExpenseCategory.java`, `ExpenseRepository.java`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **Why does `JwtService` connect `AuthenticationIntegrationTests.java` to `AuthController.java`, `JwtAuthenticationFilter.java`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Why does `User` connect `User` to `AuthenticationIntegrationTests.java`, `AuthController.java`, `ExpenseRepository.java`, `ExpenseController.java`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **What connects `contabilidade.saas:demo`, `MORADIA`, `ALIMENTACAO` to the rest of the system?**
  _9 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AuthenticationIntegrationTests.java` be split into smaller, more focused modules?**
  _Cohesion score 0.08758503401360544 - nodes in this community are weakly interconnected._
- **Should `AuthController.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06938020351526364 - nodes in this community are weakly interconnected._
- **Should `User` be split into smaller, more focused modules?**
  _Cohesion score 0.11330049261083744 - nodes in this community are weakly interconnected._