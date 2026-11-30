# PLANO DE IMPLEMENTAÇÃO — AUTENTICAÇÃO COM SPRING BOOT

## 1. Objetivo

Implementar os mecanismos de registro (`register`) e autenticação (`login`) de usuários em uma API REST utilizando Java 21, Spring Boot, Spring Data JPA, Hibernate, PostgreSQL e JWT.

A implementação deve seguir uma arquitetura em camadas, preservando a organização e a separação de responsabilidades que utilizo em aplicações Node.js com Express, Prisma e TypeScript.

O objetivo é construir uma autenticação funcional, segura, organizada e preparada para integração com um frontend React.

## 2. Ambiente de desenvolvimento

Considere as seguintes configurações:

- Java: 21.
- Backend: Spring Boot.
- ORM: Hibernate.
- Persistência: Spring Data JPA.
- Banco de dados: PostgreSQL.
- Banco executado em container Docker.
- Frontend: React.
- URL do frontend: http://localhost:3000.
- URL da API: http://localhost:8080.
- Autenticação: JWT.
- Armazenamento do JWT: Cookie HttpOnly.
- Hash de senhas: BCrypt.
- Gerenciador de dependências: Maven.

Antes de implementar:

1. Analise a estrutura atual do projeto.
2. Leia o `pom.xml` e identifique as dependências existentes.
3. Leia os arquivos de configuração do Spring Boot.
4. Verifique o `docker-compose.yml` e as configurações de conexão com PostgreSQL.
5. Verifique se já existem entidades, configurações de segurança ou classes relacionadas à autenticação.
6. Preserve implementações existentes que estejam corretas.
7. Não duplique dependências, configurações ou funcionalidades.

Não altere configurações do Docker, banco de dados ou outras partes do projeto sem necessidade.

## 3. Arquitetura obrigatória

Utilize a seguinte organização:

Controller → Service → Repository → Entity.

Responsabilidades:

### Controller

Responsável por:

- Receber requisições HTTP.
- Extrair os dados através de DTOs.
- Delegar operações para a camada Service.
- Configurar cookies HTTP-only.
- Retornar respostas HTTP utilizando ResponseEntity.
- Não implementar regras de negócio.

### Service

Responsável por:

- Executar as regras de negócio da autenticação.
- Verificar a existência de usuários.
- Aplicar hash nas senhas.
- Comparar senhas durante o login.
- Solicitar a persistência ao Repository.
- Solicitar a geração de JWT.
- Retornar os resultados necessários ao Controller.

### Repository

Responsável por:

- Consultar usuários pelo email.
- Verificar a existência de emails.
- Persistir usuários.
- Abstrair a comunicação com o banco de dados utilizando Spring Data JPA.

Não implementar regras de negócio nessa camada.

### Entity

Responsável por representar os dados persistidos no PostgreSQL através do Hibernate e JPA.

### Config

Responsável pelas configurações de:

- Spring Security.
- CORS.
- PasswordEncoder.
- Configurações relacionadas à autenticação.

### Utils / Services auxiliares

Responsáveis pelas funcionalidades reutilizáveis:

- Geração e validação de JWT.
- Configurações e operações auxiliares de autenticação, quando necessário.

## 4. Estrutura de pastas desejada

Adapte os pacotes ao padrão já utilizado no projeto.

```text
src/main/java/com/example/api/
│
├── config/
│   ├── SecurityConfig.java
│   ├── CorsConfig.java
│   └── PasswordConfig.java
│
├── controllers/
│   └── AuthController.java
│
├── services/
│   ├── AuthService.java
│   └── JwtService.java
│
├── repositories/
│   └── UserRepository.java
│
├── entities/
│   └── User.java
│
├── dtos/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── UserResponse.java
│   ├── AuthResponse.java
│   ├── ApiResponse.java
│   └── ApiMessage.java
│
└── exceptions/
    ├── GlobalExceptionHandler.java
    ├── UserAlreadyExistsException.java
    └── InvalidCredentialsException.java
```

Não crie classes desnecessárias. Mantenha a estrutura simples e coerente.

## 5. Dependências necessárias

Verifique as dependências já instaladas e adicione somente as ausentes.

Utilize as seguintes tecnologias:

- Spring Web.
- Spring Data JPA.
- Spring Security.
- Spring Boot Validation.
- PostgreSQL Driver.
- JJWT para geração e validação de JWT.
- BCrypt através do Spring Security Crypto.
- Spring Boot Test.
- Spring Security Test.

Utilize versões compatíveis com a versão do Spring Boot existente no projeto.

Não atualize a versão do Spring Boot apenas para atender à implementação.

## 6. Entity User

Criar uma entidade `User` com os seguintes campos:

- id: UUID, chave primária gerada automaticamente.
- name: String, obrigatório.
- email: String, obrigatório e único.
- password: String, obrigatório.
- createdAt: LocalDateTime.
- updatedAt: LocalDateTime.

Requisitos:

- Utilizar `@Entity`.
- Utilizar `@Table`.
- Utilizar `@Id`.
- Utilizar `@GeneratedValue`.
- Utilizar `@Column(nullable = false)`.
- Utilizar `@Column(unique = true)` para email.
- Utilizar `@PrePersist` para inicializar as datas.
- Utilizar `@PreUpdate` para atualizar updatedAt.

Não armazenar a senha original.

A senha persistida deve ser sempre a senha processada pelo BCrypt.

## 7. DTOs e validação

Criar DTOs específicos para entrada e saída.

### RegisterRequest

Campos:

- name.
- email.
- password.

Validações:

- Nome obrigatório.
- Email obrigatório.
- Email com formato válido.
- Senha obrigatória.
- Senha com pelo menos 8 caracteres.

### LoginRequest

Campos:

- email.
- password.

Validações:

- Email obrigatório.
- Email válido.
- Senha obrigatória.

Utilizar Jakarta Bean Validation e a anotação `@Valid` nos endpoints.

### UserResponse

Campos:

- id.
- name.
- email.

Nunca incluir password na resposta HTTP.

### AuthResponse

Objeto interno contendo:

- UserResponse.
- token.

O token será utilizado pelo Controller para configurar o cookie.

### ApiResponse

Objeto de resposta para o registro contendo:

- user.
- message.

### ApiMessage

Objeto de resposta para o login contendo:

- message.

Utilizar Java Records quando apropriado.

## 8. UserRepository

Criar uma interface que estenda:

`JpaRepository<User, UUID>`.

Implementar os métodos:

- `Optional<User> findByEmail(String email)`.
- `boolean existsByEmail(String email)`.

Não implementar manualmente consultas SQL que possam ser resolvidas pelos métodos derivados do Spring Data JPA.

## 9. PasswordEncoder

Configurar BCrypt através de um Bean `PasswordEncoder`.

Utilizar um custo inicial de 10, equivalente ao bcrypt configurado na minha aplicação Node.js.

Operações necessárias:

### Criar hash

Utilizar:

`passwordEncoder.encode(password)`.

### Comparar senha

Utilizar:

`passwordEncoder.matches(rawPassword, encodedPassword)`.

Não criar uma implementação própria de hash.

A dependência PasswordEncoder deve ser injetada por construtor no AuthService.

## 10. JwtService

Criar uma classe responsável exclusivamente pelas operações relacionadas ao JWT.

Implementar:

### generateToken(UUID userId)

Responsável por gerar um JWT contendo:

- Subject (`sub`): identificador do usuário.
- Issued At (`iat`): momento da geração.
- Expiration (`exp`): validade de 7 dias.
- Assinatura HMAC-SHA256.

### Configurações

- Obter a chave secreta através de variável de ambiente.
- Não armazenar segredos diretamente no código.
- Validar o tamanho mínimo da chave para HS256.
- Não utilizar uma chave fraca ou previsível.
- Não registrar tokens nos logs.

Criar também a estrutura necessária para validar posteriormente a assinatura e a expiração dos tokens.

A chave deverá ser configurada através de:

`JWT_SECRET`.

Não confundir a geração do JWT com a configuração do cookie. São responsabilidades distintas.

## 11. AuthService — REGISTER

Implementar o método:

`register(RegisterRequest request)`.

Seguir exatamente esta sequência:

1. Receber os dados do DTO.
2. Consultar o UserRepository através de `existsByEmail(email)`.
3. Caso o email já exista, lançar `UserAlreadyExistsException`.
4. Aplicar BCrypt na senha recebida.
5. Instanciar uma nova entidade User.
6. Preencher name, email e password com a senha processada.
7. Persistir a entidade através de `repository.save(user)`.
8. Recuperar o usuário persistido, incluindo seu UUID.
9. Gerar o JWT utilizando `jwtService.generateToken(createdUser.getId())`.
10. Construir o UserResponse sem incluir a senha.
11. Retornar AuthResponse contendo UserResponse e token.

Utilizar `@Transactional` no método de registro.

A restrição UNIQUE do email no banco deverá ser mantida como proteção contra requisições concorrentes.

Tratar possíveis violações dessa restrição sem expor mensagens técnicas ao cliente.

## 12. AuthService — LOGIN

Implementar o método:

`login(LoginRequest request)`.

Seguir esta sequência:

1. Receber email e password.
2. Buscar o usuário através de `repository.findByEmail(email)`.
3. Caso não exista, lançar `InvalidCredentialsException`.
4. Comparar a senha recebida com a senha armazenada utilizando `passwordEncoder.matches()`.
5. Caso a comparação falhe, lançar `InvalidCredentialsException`.
6. Gerar o JWT através de `jwtService.generateToken(user.getId())`.
7. Construir UserResponse sem incluir a senha.
8. Retornar AuthResponse contendo UserResponse e token.

Utilizar a mesma mensagem de erro para email inexistente e senha incorreta.

Utilizar `@Transactional(readOnly = true)` no login.

## 13. AuthController

Criar um Controller com:

`@RestController`

`@RequestMapping("/auth")`.

Implementar os seguintes endpoints:

### POST /auth/register

Receber RegisterRequest.

Delegar a operação ao AuthService.

Receber AuthResponse.

Criar um cookie chamado `token` utilizando ResponseCookie.

Configurações do cookie:

- HttpOnly: true.
- Secure: false em desenvolvimento local HTTP.
- Secure: true em produção HTTPS.
- SameSite: Lax.
- Path: /.
- Max-Age: 7 dias.

Retornar:

HTTP 201 Created.

Corpo:

```json
{
  "user": {
    "id": "uuid",
    "name": "Lucas",
    "email": "lucas@example.com"
  },
  "message": "Usuário cadastrado com sucesso"
}
```

O JWT deve ser enviado exclusivamente pelo cabeçalho Set-Cookie, não pelo corpo JSON.

### POST /auth/login

Receber LoginRequest.

Delegar a operação ao AuthService.

Criar o mesmo cookie HTTP-only com o token retornado.

Retornar:

HTTP 200 OK.

Corpo:

```json
{
  "message": "Login realizado com sucesso"
}
```

Não retornar a senha, nem mesmo criptografada.

## 14. Tratamento global de exceções

Criar `GlobalExceptionHandler` utilizando `@RestControllerAdvice`.

Tratar:

- UserAlreadyExistsException: HTTP 409 Conflict.
- InvalidCredentialsException: HTTP 401 Unauthorized.
- MethodArgumentNotValidException: HTTP 400 Bad Request.
- DataIntegrityViolationException: tratar conflitos de integridade sem revelar detalhes internos do banco.
- Erros inesperados: HTTP 500 Internal Server Error.

Retornar mensagens claras e consistentes.

Nunca expor stack traces, credenciais, informações internas do banco ou detalhes da implementação.

## 15. Spring Security

Configurar Spring Security para a autenticação JWT.

Requisitos:

1. Desabilitar autenticação HTTP Basic.
2. Desabilitar formulários de login tradicionais.
3. Configurar sessões como STATELESS.
4. Permitir acesso público a:
    - POST /auth/register.
    - POST /auth/login.
    - Endpoint de obtenção de CSRF, se implementado.
5. Preparar a infraestrutura para futuras rotas protegidas.
6. Não criar autenticação baseada em sessão de servidor.
7. Não armazenar o JWT em localStorage ou sessionStorage.

Importante: como o JWT será armazenado em cookie, não desabilitar indiscriminadamente a proteção CSRF.

Implementar uma estratégia compatível com aplicações SPA, preferencialmente utilizando `CookieCsrfTokenRepository` e envio do token CSRF em cabeçalho próprio.

Permitir que o frontend obtenha o token CSRF antes das operações POST protegidas pela política CSRF.

Não confundir CSRF com CORS: são mecanismos de segurança diferentes.

O filtro de validação JWT deverá ser preparado para uso posterior em rotas autenticadas, sem exigir JWT nos endpoints públicos de registro e login.

## 16. Configuração CORS — React localhost:3000

Configurar CORS para permitir a comunicação entre:

Frontend:

`http://localhost:3000`

Backend:

`http://localhost:8080`

Configurações obrigatórias:

- Allowed Origins: `http://localhost:3000`.
- Allow Credentials: true.
- Allowed Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS.
- Allowed Headers: Content-Type, Authorization e os cabeçalhos necessários para CSRF.
- Expor o cabeçalho Set-Cookie somente se houver uma necessidade real de leitura desse cabeçalho pelo frontend. O JavaScript não poderá ler o cookie HttpOnly.
- Configurar CORS também na cadeia de filtros do Spring Security.

Não utilizar `allowedOrigins("*")` junto com `allowCredentials(true)`.

Não criar múltiplas configurações CORS conflitantes.

### Observação sobre cookies em desenvolvimento

O frontend e o backend utilizam portas diferentes, mas compartilham o host `localhost`.

Para esse ambiente:

- Utilizar SameSite=Lax.
- Utilizar Secure=false.
- Não definir Domain manualmente.
- Utilizar Path=/.
- Manter HttpOnly=true.

O navegador deverá receber e enviar o cookie automaticamente nas requisições compatíveis.

## 17. Integração com React

O frontend deverá enviar requisições utilizando credenciais.

Exemplo com Fetch:

```javascript
const response = await fetch(
  "http://localhost:8080/auth/register",
  {
    method: "POST",
    credentials: "include",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      name,
      email,
      password
    })
  }
);
```

No login, utilizar também:

`credentials: "include"`.

Se houver proteção CSRF habilitada, obter o token CSRF e enviá-lo no cabeçalho configurado pelo backend.

Não tentar acessar o JWT através de `document.cookie`, pois o cookie deverá ser HttpOnly.

## 18. Configurações de ambiente

Utilizar variáveis de ambiente para informações sensíveis e configurações específicas.

Exemplo:

```properties
server.port=8080

spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DATABASE_USERNAME}
spring.datasource.password=${DATABASE_PASSWORD}

spring.jpa.hibernate.ddl-auto=update

jwt.secret=${JWT_SECRET}
```

Adaptar as propriedades à configuração existente do projeto.

O `ddl-auto=update` poderá ser utilizado apenas no ambiente local de desenvolvimento, caso não exista uma estratégia de migrations configurada.

Não utilizar `ddl-auto=create` ou `create-drop` em um banco que contenha dados que precisam ser preservados.

Não versionar segredos no Git.

## 19. Testes obrigatórios

Após a implementação, testar os seguintes cenários:

### Registro

- Registro com dados válidos.
- Registro com email já cadastrado.
- Registro com email inválido.
- Registro sem nome.
- Registro sem senha.
- Registro com senha menor que 8 caracteres.
- Verificar se a senha foi persistida utilizando BCrypt.
- Verificar se o JWT foi enviado no Set-Cookie.
- Verificar se o cookie contém HttpOnly.
- Verificar se a resposta não contém password.

### Login

- Login com credenciais válidas.
- Login com email inexistente.
- Login com senha incorreta.
- Verificar se a senha é comparada corretamente.
- Verificar se o JWT é gerado após autenticação válida.
- Verificar se o cookie é configurado corretamente.

### CORS e integração

- Testar requisições originadas de http://localhost:3000.
- Verificar Access-Control-Allow-Origin.
- Verificar Access-Control-Allow-Credentials.
- Testar requisições OPTIONS.
- Verificar se o navegador armazena o cookie.
- Verificar se o cookie é enviado automaticamente nas requisições seguintes.
- Testar a estratégia CSRF implementada.

Utilizar testes automatizados com JUnit e MockMvc quando apropriado.

## 20. Critérios de aceite

A implementação somente estará concluída quando:

- [ ] A aplicação iniciar sem erros.
- [ ] A conexão com PostgreSQL funcionar.
- [ ] A entidade User for persistida corretamente.
- [ ] O registro criar usuários com senha protegida por BCrypt.
- [ ] O registro impedir emails duplicados.
- [ ] O login validar corretamente as credenciais.
- [ ] O JWT possuir subject e expiração de 7 dias.
- [ ] O cookie for HttpOnly.
- [ ] O CORS permitir comunicação com React localhost:3000.
- [ ] O frontend conseguir enviar e receber cookies.
- [ ] As respostas HTTP estiverem corretas.
- [ ] As senhas nunca forem expostas nas respostas.
- [ ] Os erros forem tratados adequadamente.
- [ ] Os testes automatizados passarem.

## 21. Regras de implementação para o agente Codex

1. Respeitar a arquitetura Controller → Service → Repository → Entity.
2. Utilizar injeção de dependência por construtor.
3. Evitar instanciar dependências manualmente com `new` fora de objetos de valor ou configurações justificadas.
4. Não implementar regras de negócio no Controller.
5. Não implementar regras de negócio no Repository.
6. Não retornar entidades JPA diretamente nas respostas HTTP.
7. Não utilizar Lombok sem necessidade ou sem verificar se já está instalado.
8. Preferir Java Records para DTOs.
9. Utilizar nomes de classes e métodos em inglês.
10. Manter os métodos pequenos e com responsabilidades claras.
11. Evitar abstrações e interfaces desnecessárias.
12. Não adicionar bibliotecas que já possuam equivalentes no Spring.
13. Não criar funcionalidades além do escopo solicitado.
14. Não modificar arquivos não relacionados à autenticação sem justificativa.
15. Não considerar a implementação concluída sem executar os testes e verificar os resultados.

## 22. Fluxo final esperado

### REGISTER

```text
React
  |
  | POST /auth/register
  | credentials: include
  v
AuthController
  |
  v
AuthService
  |
  |-- UserRepository.existsByEmail()
  |
  |-- PasswordEncoder.encode()
  |
  |-- UserRepository.save()
  |
  |-- JwtService.generateToken()
  |
  v
AuthController
  |
  |-- ResponseCookie (HttpOnly)
  |
  v
HTTP 201 + Set-Cookie + JSON
```

### LOGIN

```text
React
  |
  | POST /auth/login
  | credentials: include
  v
AuthController
  |
  v
AuthService
  |
  |-- UserRepository.findByEmail()
  |
  |-- PasswordEncoder.matches()
  |
  |-- JwtService.generateToken()
  |
  v
AuthController
  |
  |-- ResponseCookie (HttpOnly)
  |
  v
HTTP 200 + Set-Cookie + JSON
```

## 23. Instrução final

Implemente a autenticação seguindo este planejamento, respeitando a arquitetura existente do projeto.

Antes de escrever código, analise os arquivos existentes e identifique possíveis conflitos.

Implemente por etapas, validando a compilação e os testes após cada etapa.

Ao finalizar, apresente:

1. Arquivos criados.
2. Arquivos modificados.
3. Dependências adicionadas.
4. Explicação resumida do fluxo de registro.
5. Explicação resumida do fluxo de login.
6. Configurações de CORS e cookies.
7. Variáveis de ambiente necessárias.
8. Testes executados e respectivos resultados.
9. Pendências ou limitações encontradas.

Não declare uma funcionalidade como concluída se ela não tiver sido efetivamente implementada e testada.
