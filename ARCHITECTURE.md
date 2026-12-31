# Arquitetura e boas práticas

## Contexto

Este documento registra as decisões arquiteturais do backend de contabilidade SaaS.
O mapeamento do Graphify foi utilizado para confirmar os limites dos domínios:

- `auth`: cadastro, login, usuário autenticado e bootstrap do CSRF.
- `user`: entidade persistida e acesso aos usuários.
- `expense`: CRUD, filtros, dashboard e agregações de gastos.
- `security`: JWT, filtro de autenticação e proteção CSRF.
- `config`: configuração central de Spring Security e CORS.
- `auth.exception`: tradução centralizada das exceções para respostas HTTP.

Os testes de integração aparecem como componentes transversais porque verificam
autenticação, isolamento entre usuários, persistência e operações HTTP.

## Visão arquitetural

```text
HTTP Request
  -> Controller
  -> Service
  -> Repository
  -> PostgreSQL / H2 em testes
```

- **Controller** recebe HTTP, valida com Bean Validation e delega ao Service.
- **Service** concentra casos de uso, regras de negócio e transações.
- **Repository** abstrai consultas JPA e persistência.
- **Entity** representa dados persistidos e suas invariantes.
- **DTO** define os contratos de entrada e saída da API.
- **Config** configura infraestrutura do Spring.
- **Security** contém componentes transversais de autenticação e CSRF.

Entidades JPA não são retornadas diretamente aos clientes. DTOs são usados nas
fronteiras HTTP e não aceitam identidade controlada pelo servidor.

## Organização por domínio

- `auth` implementa cadastro, login e consulta do usuário atual.
- `user` contém `User` e `UserRepository`.
- `expense` contém entidade, enum de categorias, DTOs, repository, service,
  controller e exceções específicas.
- `security` contém `JwtService`, `JwtAuthenticationFilter`,
  `SpaCsrfTokenRequestHandler` e `CsrfAccessDeniedHandler`.
- `config` contém `SecurityConfig` e `CorsConfig`.

`AuthController -> AuthService -> UserRepository/JwtService` é o fluxo principal
de autenticação. `ExpenseController -> ExpenseService -> ExpenseRepository`
é o fluxo principal de despesas.

## ADR-001: Domínios e separação por responsabilidade

**Decisão:** organizar o código por domínio (`auth`, `user`, `expense`) e por
camada técnica dentro de cada domínio.

**Motivo:** os limites refletem os casos de uso do produto e tornam dependências
mais previsíveis. Não foram introduzidas interfaces ou camadas adicionais sem
uma necessidade concreta.

**Consequência:** alterações devem preservar o fluxo
Controller -> Service -> Repository e não misturar acesso a banco em Controller.

## ADR-002: Persistência com JPA, Flyway e PostgreSQL

**Decisão:** usar Spring Data JPA/Hibernate com PostgreSQL em desenvolvimento e
produção, H2 apenas em testes e Flyway para migrations versionadas.

**Motivo:** JPA cobre as operações relacionais da aplicação sem criar abstrações
próprias de persistência. Flyway torna o esquema reproducível e permite manter
`ddl-auto=validate`.

**Regras:**

- Não usar `ddl-auto=update` em produção.
- Definir constraints no banco, além das validações Java.
- Usar relacionamentos explícitos e `FetchType.LAZY` para relações não necessárias.
- Manter migrations em `src/main/resources/db/migration`.
- Não carregar listas inteiras ou todos os gastos para calcular relatórios.

## ADR-003: Dados financeiros

**Decisão:** representar valores monetários como `BigDecimal` no Java e
`NUMERIC(12,2)` no banco.

**Motivo:** evita erros de ponto flutuante em operações financeiras.

**Regras:**

- Nunca usar `float` ou `double` para dinheiro.
- Validar valor maior que zero no DTO e constraint no banco.
- Guardar a moeda em reais, sem conversões ou persistência de totais derivados.
- Usar agregações SQL no repository para o dashboard.

## ADR-004: Categorias fechadas

**Decisão:** manter `ExpenseCategory` como enum fechado:
`MORADIA`, `ALIMENTACAO`, `TRANSPORTE`, `LAZER` e `SAUDE`.

**Motivo:** categorias fazem parte do contrato atual do produto e não exigem
CRUD ou tabela própria. A API serializa os nomes no formato legível do domínio,
como `Moradia` e `Alimentação`, enquanto o banco persiste os identificadores
normalizados.

Não criar categorias personalizadas nem uma tabela de categorias sem mudança
formal no requisito.

## ADR-005: JWT em cookie HTTP-only

**Decisão:** emitir JWT HS256 no `JwtService`, enviá-lo no cookie `token` com
`HttpOnly=true` e validar o cookie no `JwtAuthenticationFilter`.

**Motivo:** o navegador envia o cookie automaticamente e o JavaScript não pode
ler o token, reduzindo exposição a XSS.

**Regras:**

- Token válido por até sete dias, com assinatura, expiração e issuer validados.
- Segredo mínimo de 32 bytes fornecido pela variável `JWT_SECRET`.
- Nunca enviar o JWT por URL, localStorage ou sessionStorage.
- Nunca registrar tokens completos ou segredos em logs.
- Em produção, usar HTTPS, cookie com `Secure=true` e `SameSite=None`.
- Em desenvolvimento local, usar `Secure=false` e `SameSite=Lax`.

## ADR-006: CSRF com autenticação por cookie

**Decisão:** manter CSRF habilitado. Apenas cadastro e login são públicos e
ignorados pelo CSRF. Bootstrap do token ocorre em `GET /auth/csrf`.

**Motivo:** cookies são enviados automaticamente pelo navegador e, portanto,
exigem proteção contra requisições forjadas.

**Fluxo:**

1. A SPA chama `GET /auth/csrf` com credenciais incluídas.
2. O Spring retorna o token e grava o cookie `XSRF-TOKEN`.
3. Operações de escrita enviam o token no cabeçalho `X-XSRF-TOKEN`.

O cookie CSRF é legível pela SPA via configuração existente; o cookie JWT
permanece HTTP-only.

## ADR-007: Autorização por propriedade

**Decisão:** obter o UUID do usuário autenticado pelo principal do Spring
Security e usar esse UUID em todas as operações de despesas.

**Motivo:** impedir IDOR e garantir que despesas de um usuário não sejam
consultadas, alteradas ou excluídas por outro.

**Regras:**

- Nenhum campo `userId` ou `ownerId` é aceito no payload.
- Consultas por ID usam usuário e ID.
- Recursos fora do escopo do usuário retornam 404.
- Dashboard e listagem agregam ou paginam somente dados do usuário autenticado.

## ADR-008: CORS explícito

**Decisão:** centralizar CORS em `CorsConfig`, permitindo somente origens
confiáveis conhecidas e permitindo credenciais.

**Motivo:** credenciais são necessárias para cookies JWT e CSRF, mas CORS não
substitui autenticação nem autorização.

Adicionar uma origem nova exige justificativa e deve ser feita sem substituir
uma lista confiável por `allowedOrigins("*")` ou padrão excessivamente amplo.

## ADR-009: Contrato REST e tratamento de erros

**Decisão:** padronizar DTOs, códigos HTTP e respostas de erro centralizadas em
`GlobalExceptionHandler`.

**Regras:**

- Validar formato em DTO com Jakarta Bean Validation.
- Aplicar regras dependentes de estado persistido no Service.
- Usar 400 para entrada inválida, 401 para ausência de credencial, 404 para
  recurso inexistente ou fora do usuário, 409 para conflito e 204 para exclusão.
- Não expor entidades, stack traces, tokens ou detalhes internos de infraestrutura.
- Não capturar `Exception` genericamente para mascarar falhas.

## ADR-010: Contrato de paginação e dashboard

**Decisão:** listar despesas com `Pageable`, filtros por período e categoria e
restrições de ordenação/página no service.

**Decisão associada:** agregar o dashboard por ano/mês e categoria diretamente
no repository, com período inclusivo no formato `yyyy-MM`.

**Motivo:** paginação evita carregar grandes volumes em memória e agregações no
banco evitam processar todos os gastos no servidor.

O período máximo e a regra de tamanho de página são validados no service.
Os totais derivados não são persistidos em tabela separada.

## Boas práticas de implementação

- Usar injeção por construtor e atributos `final` quando apropriado.
- Usar nomes em inglês para classes Java e camelCase para métodos e atributos.
- Evitar métodos longos, duplicação de regras e classes genéricas como
  `Helper`, `Manager` ou `Util`.
- Usar `@Transactional` no Service e `@Transactional(readOnly = true)` em
  consultas estritamente de leitura.
- Usar SLF4J para contexto de diagnóstico, nunca dados sensíveis.
- Usar `PasswordEncoder` para cadastrar e validar senhas com BCrypt.
- Não armazenar senha ou hash de senha em DTO de resposta.
- Não usar Lombok para ocultar comportamentos importantes.

## Estratégia de testes

A suíte atual usa Spring Boot Test, MockMvc, H2 e Spring Security Test:

- testes de integração de autenticação;
- cadastro e login;
- validação de credenciais;
- emissão e leitura do cookie JWT;
- bootstrap e rejeição de CSRF;
- isolamento de despesas entre usuários;
- validação de DTO e persistência;
- paginação, ordenação e limite de tamanho;
- agregações do dashboard.

Novas mudanças devem atualizar o teste mais próximo do comportamento alterado.
Mudanças de API exigem integração HTTP; mudanças de regra exigem teste no
Service ou integração equivalente.

## Evolução da arquitetura

Novos domínios devem seguir a organização atual sem criar camadas
especulativas. Dependências externas devem entrar por componentes ou interfaces
quando houver troca real ou benefício claro para testes.
