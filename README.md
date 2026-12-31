# Contabilidade SaaS

API REST para cadastro e autenticação de usuários e gerenciamento de gastos
pessoais por usuário autenticado.

## Stack tecnológica

- Java 21
- Spring Boot 4.2.0
- Spring Web / REST
- Spring Security
- Spring Data JPA / Hibernate
- PostgreSQL 17
- H2 para testes
- Flyway
- Maven / Maven Wrapper
- JJWT 0.12.7 com HS256
- Bean Validation
- Docker e Docker Compose
- Spring Boot Test / MockMvc / Spring Security Test

## Recursos da API

- `POST /auth/register`
- `POST /auth/login`
- `GET /auth/csrf`
- `GET /auth/me`
- `GET /api/auth/me`
- `POST /api/expenses`
- `GET /api/expenses`
- `GET /api/expenses/{id}`
- `PUT /api/expenses/{id}`
- `DELETE /api/expenses/{id}`
- `GET /api/expenses/dashboard`

A autenticação usa JWT armazenado em cookie HTTP-only. Operações de escrita
exigem CSRF e o envio do cabeçalho `X-XSRF-TOKEN`.

## Pré-requisitos

- Java 21
- Docker Desktop
- Opcional: Maven instalado; o Maven Wrapper também está incluído

No Windows, use os comandos com `mvnw.cmd`. No terminal do Maven Wrapper é
necessário estar na raiz do projeto.

## Configuração local

1. Copie o exemplo de ambiente:

```powershell
Copy-Item .env.example .env
```

2. Edite `.env` e defina um segredo JWT seguro com pelo menos 32 caracteres:

```dotenv
POSTGRES_DB=spring_boot_db
POSTGRES_USER=spring_boot_user
POSTGRES_PASSWORD=dev_password_change_me
POSTGRES_PORT=5432
APP_PORT=8081
JWT_SECRET=replace-with-a-random-secret-of-at-least-32-characters
```

Não use o segredo de exemplo em ambiente compartilhado ou produção.

## Executar com Docker Compose

Na raiz do projeto:

```powershell
docker compose up --build
```

A API fica disponível em `http://localhost:8081` e o PostgreSQL em
`localhost:5432` por padrão.

Para executar em segundo plano:

```powershell
docker compose up --build -d
```

Para encerrar e remover os containers, mantendo os dados do volume:

```powershell
docker compose down
```

Para encerrar e remover também os dados locais:

```powershell
docker compose down -v
```

## Executar com Maven e PostgreSQL local

Inicie apenas o PostgreSQL:

```powershell
docker compose up postgres -d
```

Configure o ambiente no PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE="dev"
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/spring_boot_db"
$env:SPRING_DATASOURCE_USERNAME="spring_boot_user"
$env:SPRING_DATASOURCE_PASSWORD="dev_password_change_me"
$env:JWT_SECRET="replace-with-a-random-secret-of-at-least-32-characters"
$env:SERVER_PORT="8081"
```

Execute a aplicação:

```powershell
.\mvnw.cmd spring-boot:run
```

O perfil `dev` é o perfil padrão. As migrations Flyway são aplicadas na inicialização.

## Executar os testes

Os testes usam H2 em vez de PostgreSQL:

```powershell
.\mvnw.cmd test
```

Gerar o pacote executável:

```powershell
.\mvnw.cmd clean package
```

O arquivo JAR será criado em `target/`.

## Variáveis de configuração

| Variável | Uso | Padrão local |
|---|---|---|
| `JWT_SECRET` | Assinatura HS256; mínimo de 32 bytes | Obrigatória |
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/spring_boot_db` |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco | `spring_boot_user` |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco | `dev_password_change_me` |
| `SERVER_PORT` | Porta da aplicação no Maven | `8081` |
| `PORT` | Porta alternativa definida em `application.properties` | `8081` |
| `APP_PORT` | Porta publicada pelo Docker Compose | `8081` |
| `AUTH_COOKIE_SECURE` | Define `Secure` e `SameSite=None` nos cookies | `false` no perfil dev |
| `SPRING_PROFILES_ACTIVE` | Perfil Spring ativo | `dev` |

Em produção, configure `SPRING_PROFILES_ACTIVE=prod`,
`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
`SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET` e a origem HTTPS no CORS.

## Integração com frontend

O CORS local aceita `http://localhost:5173` e credenciais. A SPA deve:

1. Buscar `GET /auth/csrf`.
2. Enviar `credentials: "include"` em cadastro, login e operações protegidas.
3. Enviar `X-XSRF-TOKEN` em POST, PUT e DELETE.
4. Não armazenar o JWT em localStorage ou sessionStorage.

## Documentação adicional

- Decisões arquiteturais e boas práticas: [`ARCHITECTURE.md`](ARCHITECTURE.md)
- Plano de autenticação: [`DOCS/TASK-AUTHENTICATION.md`](DOCS/TASK-AUTHENTICATION.md)
- Plano de dashboard de gastos: [`DOCS/TASK-DASHBOARD-GASTOS.md`](DOCS/TASK-DASHBOARD-GASTOS.md)
