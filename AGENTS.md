1. Objetivo e autoridade deste arquivo
   Este arquivo define as regras arquiteturais, técnicas e de segurança
   obrigatórias para qualquer agente de IA que implemente, refatore, teste
   ou documente este projeto.
- Estas regras devem ser seguidas em todas as tasks futuras.
- Não altere a arquitetura, as tecnologias ou os padrões definidos
  aqui sem solicitação explícita do usuário.
- Não introduza dependências, abstrações, camadas ou padrões
  desnecessários.
- Antes de implementar uma task, inspecione a estrutura existente e
  reutilize os padrões já adotados.
- Se uma solicitação entrar em conflito com este arquivo, explique o
  conflito e peça confirmação antes de contrariar uma regra.
- Não afirme que algo foi implementado ou testado sem realmente
  executar e verificar.
2. Stack tecnológica
   Utilizar como padrão:
- Java 21.
- Spring Boot.
- Spring Web para APIs REST.
- Spring Security para autenticação e autorização.
- Spring Data JPA e Hibernate para persistência.
- PostgreSQL como banco de dados.
- Maven para gerenciamento de dependências e build.
- Bean Validation (jakarta.validation) para validação de entradas.
- SDK oficial do Stripe para integrações de pagamento, quando
  necessário.
- Docker e Docker Compose para execução local dos serviços de
  infraestrutura.
  Não adicionar bibliotecas alternativas para resolver responsabilidades
  já cobertas adequadamente pelo Spring ou pela stack existente.

Antes de adicionar uma dependência: 1. Verifique se a funcionalidade já
existe na stack. 2. Explique por que a nova dependência é necessária. 3.
Prefira bibliotecas oficiais e mantidas. 4. Não atualize versões ou
substitua bibliotecas sem necessidade relacionada à task.
3. Arquitetura e organização do código
   Adotar organização por domínio/funcionalidade, mantendo
   responsabilidades separadas. A estrutura inicial de referência é:
   src/main/java/com/example/api/
   ├── config/
   │   ├── SecurityConfig.java
   │   ├── CorsConfig.java
   │   └── StripeConfig.java
   ├── security/
   │   ├── JwtService.java
   │   ├── JwtAuthenticationFilter.java
   │   └── CustomUserDetailsService.java
   ├── auth/
   │   ├── controller/
   │   ├── service/
   │   └── dto/
   ├── user/
   │   ├── controller/
   │   ├── entity/
   │   ├── repository/
   │   ├── service/
   │   └── dto/
   ├── payment/
   │   ├── controller/
   │   ├── service/
   │   ├── repository/
   │   ├── entity/
   │   └── gateway/
   └── webhook/
   ├── controller/
   └── service/
   A estrutura pode evoluir conforme o domínio crescer, mas sem misturar
   responsabilidades.
   3.1 Responsabilidade das camadas
- Controller: recebe requisições HTTP, valida o formato da
  entrada, chama o serviço e define a resposta HTTP. Não contém regras
  de negócio nem acessa o repository diretamente.
- Service: concentra casos de uso e regras de negócio. Coordena
  repositories e integrações. Deve definir limites transacionais
  quando necessário.
- Repository: abstrai operações de persistência. Não contém regras
  de negócio.
- Entity: representa o modelo persistido e suas invariantes. Não
  deve ser usada diretamente como DTO de entrada ou saída da API.
- DTO: define os contratos de entrada e saída. Não expõe entidades
  JPA.
- Config: concentra configurações de infraestrutura e frameworks.
- Security: contém componentes transversais de autenticação e
  autorização.
- Gateway/Client: encapsula comunicação com serviços externos,
  como Stripe.
  3.2 Dependências entre camadas
  Fluxo esperado:
  HTTP Request
  ↓
  Controller
  ↓
  Service
  ↓
  Repository / Gateway
  ↓
  Database / External API
  Regras: - Controller não chama Repository diretamente. - Repository não
  chama Service. - Entity não depende de Controller, DTO ou camada HTTP. -
  Regras de negócio não devem ficar em configurações do Spring. - Evite
  dependências circulares. - Não crie interfaces e implementações
  separadas automaticamente. Crie abstrações quando houver necessidade
  real, como múltiplas implementações, fronteira externa ou benefício
  claro para testes.
4. Princípios obrigatórios de implementação
   Aplicar os princípios SOLID de maneira pragmática:
- SRP: cada classe deve ter uma responsabilidade principal.
- OCP: prefira extensão controlada a alterações espalhadas, sem
  criar abstrações especulativas.
- LSP: implementações devem respeitar o contrato de suas
  abstrações.
- ISP: interfaces devem ser pequenas e específicas.
- DIP: regras centrais não devem depender diretamente de detalhes
  de infraestrutura quando uma fronteira de abstração for necessária.
  Outras regras: - Prefira código explícito, legível e simples. - Evite
  métodos longos com múltiplas responsabilidades. - Evite duplicação de
  regras de negócio. - Não crie métodos, classes, interfaces ou arquivos
  sem uso concreto. - Não use static como substituto de injeção de
  dependência. - Prefira injeção por construtor; evite @Autowired em
  atributos. - Não use System.out.println para logging de aplicação. -
  Não capture exceções genéricas para ignorá-las. - Não retorne null
  para representar falhas de negócio. - Use tipos adequados: BigDecimal
  para valores monetários, LocalDate/`Instant` para datas conforme a
  semântica e enums para conjuntos fechados de estados. - Não use double
  ou float para valores financeiros. - Use final em atributos quando
  isso ajudar a garantir imutabilidade. - Não exponha detalhes internos,
  stack traces ou credenciais nas respostas HTTP.
5. API REST, DTOs e validação
- Use convenções REST consistentes nos endpoints.
- Utilize DTOs para requests e responses.
- Valide entradas com Bean Validation (@Valid, @NotNull,
  @NotBlank, @Email, @Size, @Positive, entre outras
  adequadas).
- Validações de formato ficam preferencialmente nos DTOs.
- Regras que dependem do estado do domínio ou do banco ficam na camada
  Service.
- Não confie em validações do front-end.
- Retorne códigos HTTP coerentes: 200, 201, 204, 400, 401,
  403, 404, 409 e 500, conforme o caso.
- Padronize o formato de erros usando tratamento centralizado,
  preferencialmente com @RestControllerAdvice.
- Não retorne entidades JPA diretamente.
- Não aceite campos sensíveis ou controlados pelo servidor sem
  validação explícita, como role, ownerId, balance ou status.
6. Persistência com JPA e Hibernate
- Use Spring Data JPA para persistência.
- Configure relacionamentos explicitamente e escolha fetch de forma
  consciente.
- Evite FetchType.EAGER sem justificativa.
- Evite retornar entidades com relacionamentos lazy diretamente na
  API.
- Evite problemas N+1; avalie join fetch, @EntityGraph ou
  projeções quando necessário.
- Não use CascadeType.ALL ou orphanRemoval sem compreender o ciclo
  de vida do relacionamento.
- Defina constraints no banco para invariantes importantes, como
  unique, nullable e chaves estrangeiras.
- Não dependa exclusivamente da validação Java para garantir
  integridade.
- Use migrations versionadas (preferencialmente Flyway ou a ferramenta
  já adotada no projeto). Não use ddl-auto=update em produção.
- Não faça consultas ou operações de banco diretamente no Controller.
- Use paginação para listagens potencialmente grandes.
- Não carregue coleções inteiras sem necessidade.
  6.1 Transações
- Use @Transactional na camada Service, delimitando o caso de uso.
- Use @Transactional(readOnly = true) para operações estritamente de
  leitura quando adequado.
- Não mantenha transações abertas durante chamadas externas demoradas
  sem justificativa.
- Considere concorrência e atualizações simultâneas em operações
  críticas.
- Para saldos, estoque, pagamentos ou transferências, use mecanismos
  de consistência adequados, como locks, versionamento otimista ou
  operações atômicas, conforme o caso.
- Não presuma que uma sequência de leituras e gravações é segura
  contra concorrência.
7. Segurança obrigatória
   Segurança não é opcional. Toda implementação de autenticação,
   autorização, sessão ou integração deve respeitar esta seção.
   7.1 Autenticação e autorização com Spring Security
- Usar Spring Security como mecanismo central de segurança.
- Configurar regras de acesso explicitamente em SecurityConfig por
  meio de SecurityFilterChain.
- Proteger todas as rotas por padrão; liberar somente endpoints
  públicos necessários, como login, cadastro e webhooks.
- Separar autenticação (identificar o usuário) de autorização
  (verificar o que ele pode fazer).
- Validar permissões no back-end. Nunca confiar em permissões enviadas
  pelo front-end.
- Verificar propriedade dos recursos: um usuário não pode consultar ou
  alterar recursos de outro usuário apenas por conhecer seu ID.
- Não implementar autenticação paralela ou filtros duplicados sem
  necessidade.
  7.2 JWT
- Centralizar geração, assinatura, parsing e validação em
  JwtService.
- Usar algoritmo de assinatura seguro e explicitamente configurado;
  nunca aceitar algoritmo indicado pelo token sem validação.
- Armazenar segredo/chaves fora do código-fonte, por variável de
  ambiente ou secret manager.
- Exigir segredo forte e adequado ao algoritmo utilizado.
- Validar assinatura, expiração (exp), emissor (iss) e audiência
  (aud) quando aplicável.
- Definir expiração curta e coerente com o risco da aplicação.
- Não incluir senha, hash de senha, dados pessoais desnecessários ou
  segredos no payload do JWT.
- Não registrar tokens completos nos logs.
- Não aceitar JWT em parâmetros de URL.
- Implementar revogação/rotação ou estratégia de sessão quando os
  requisitos exigirem logout efetivo, bloqueio de conta ou renovação
  segura.
- Não confundir decodificação de JWT com validação de sua assinatura.
  7.3 Cookies HTTP-only
  Quando a aplicação usar JWT em cookie:
- Configurar HttpOnly=true.
- Configurar Secure=true em produção e exigir HTTPS.
- Definir SameSite conscientemente. Preferir Lax quando compatível
  com o fluxo; usar None somente quando necessário para contexto
  cross-site e sempre com Secure=true.
- Definir Path e Max-Age/expiração de forma explícita.
- Não disponibilizar o token em localStorage ou sessionStorage.
- Limpar o cookie no logout usando atributos compatíveis com os do
  cookie original.
- Não considerar HttpOnly uma proteção completa contra CSRF ou XSS.
  7.4 CSRF
- Avaliar a proteção CSRF conforme o mecanismo de autenticação.
- Se a autenticação for baseada em cookies enviados automaticamente
  pelo navegador, manter proteção CSRF habilitada ou implementar uma
  estratégia equivalente e documentada.
- Não desabilitar CSRF apenas para fazer uma requisição funcionar.
- Se CSRF for desabilitado para endpoints específicos, justificar e
  limitar a exceção.
- Para cookies cross-site, avaliar cuidadosamente o fluxo de token
  CSRF, CORS e SameSite.
  7.5 Senhas
- Usar PasswordEncoder, preferencialmente BCryptPasswordEncoder ou
  alternativa segura suportada e configurada pelo Spring Security.
- Armazenar somente o hash da senha.
- Nunca armazenar ou registrar senha em texto puro.
- Nunca implementar hash de senha manualmente.
- Usar encode() no cadastro e matches() na autenticação.
- Não revelar se o e-mail existe durante tentativas de login, quando
  isso puder facilitar enumeração de contas.
- Aplicar políticas razoáveis de senha, limitação de tentativas e
  mecanismos contra abuso conforme os requisitos.
  7.6 CORS
- Configurar CORS de forma centralizada e explícita.
- Em produção, permitir somente origens confiáveis.
- Não usar allowedOrigins("*") junto com credenciais.
- Habilitar allowCredentials somente quando necessário para cookies
  ou credenciais do navegador.
- Limitar métodos e cabeçalhos aos realmente utilizados.
- CORS não substitui autenticação, autorização ou CSRF.
- Não usar CORS como mecanismo de controle de acesso a recursos.
  7.7 Segredos e configuração
- Nunca versionar .env, senhas, tokens, chaves privadas ou secrets.
- Fornecer .env.example somente com nomes e valores fictícios/de
  exemplo.
- Validar a presença de configurações obrigatórias na inicialização.
- Falhar de forma segura quando um segredo essencial estiver ausente
  ou inválido.
- Não usar valores secretos padrão em produção.
- Não imprimir segredos nos logs ou mensagens de erro.
- Separar configurações por ambiente sem duplicar regras de negócio.
8. Integração com Stripe e webhooks
   Quando houver integração Stripe:
- Encapsular chamadas externas em um componente de gateway/client ou
  serviço de integração.
- Manter chaves da API e segredo do webhook em variáveis de ambiente.
- Validar a assinatura de cada webhook com o segredo apropriado e o
  corpo original da requisição.
- Não confiar apenas no conteúdo JSON recebido.
- Não processar eventos sem assinatura válida.
- Implementar idempotência: o mesmo evento não pode produzir efeitos
  de negócio duplicados.
- Persistir IDs dos eventos processados com constraint única no banco;
  não depender apenas de estruturas em memória.
- Tratar reenvios, eventos fora de ordem, falhas temporárias e
  timeouts.
- Responder rapidamente ao webhook e executar trabalho demorado de
  forma apropriada, quando necessário.
- Não considerar o retorno do front-end como confirmação de pagamento.
- Confirmar o estado do pagamento por meio de eventos/verificações
  confiáveis do Stripe.
- Não armazenar dados completos de cartão.
- Não manter uma transação de banco aberta durante uma chamada externa
  sem necessidade.
- Testar assinatura inválida, evento duplicado e falha de
  processamento.
9. Logging e tratamento de erros
- Usar o mecanismo de logging do projeto (por exemplo, SLF4J).
- Registrar contexto suficiente para diagnóstico, sem dados sensíveis.
- Nunca registrar senhas, tokens completos, cookies, chaves ou dados
  de cartão.
- Tratar exceções esperadas de negócio de forma explícita.
- Centralizar a tradução de exceções para respostas HTTP.
- Não revelar stack trace ou detalhes de infraestrutura ao cliente.
- Não capturar Exception indiscriminadamente para retornar sempre
    200.
- Registrar falhas inesperadas com contexto e preservar a causa
  original.
10. Testes obrigatórios
    Toda task deve incluir ou atualizar testes proporcionais ao
    comportamento alterado.
- Testes unitários para regras de negócio relevantes dos Services.
- Testes de integração para persistência, transações e endpoints
  críticos.
- Testes de segurança para rotas públicas e protegidas.
- Testes de validação de DTOs.
- Testes de autorização para impedir acesso a recursos de outros
  usuários.
- Testes de autenticação: credenciais inválidas, token expirado, token
  inválido e ausência de token.
- Testes de cookies e CSRF quando o fluxo utilizar autenticação
  baseada em cookies.
- Testes de webhook: assinatura inválida, evento válido e evento
  duplicado.
- Não enfraquecer ou remover testes para fazer a build passar.
- Não mockar tudo: use testes de integração quando for importante
  verificar a integração real entre componentes.
  Antes de concluir: 1. Execute os testes relevantes. 2. Execute
  mvn test quando viável. 3. Execute mvn package ou o comando de build
  adotado pelo projeto. 4. Corrija regressões introduzidas pela task. 5.
  Informe claramente o que foi executado e o que não pôde ser verificado.
11. Banco de dados e operações financeiras
    Se o domínio envolver contas, saldos, depósitos, saques ou
    transferências:
- Representar valores monetários com BigDecimal.
- Definir escala e política de arredondamento explicitamente.
- Nunca usar double para dinheiro.
- Validar valor positivo e demais limites de negócio.
- Garantir atomicidade das operações com transações.
- Impedir saldo negativo quando essa for uma regra do domínio.
- Proteger contra duas operações concorrentes que tentem consumir o
  mesmo saldo.
- Registrar movimentações em um histórico imutável ou auditável.
- Não alterar o histórico para simular uma nova movimentação;
  registrar uma operação compensatória.
- Garantir que débito e crédito de uma transferência sejam confirmados
  juntos ou revertidos juntos.
- Implementar idempotência em operações que possam ser repetidas por
  retry.
- Não confiar em saldo, titularidade ou valor calculado enviados pelo
  cliente.
- Definir e testar invariantes do domínio antes de implementar o
  fluxo.
12. Convenções de código
- Seguir convenções Java: classes em PascalCase, métodos e atributos
  em camelCase, constantes em UPPER_SNAKE_CASE.
- Nomear classes pelo papel que desempenham: AuthService,
  UserRepository, JwtService.
- Evitar nomes genéricos como Helper, Manager ou Util quando não
  explicarem a responsabilidade.
- Manter métodos pequenos e com nomes que expressem intenção.
- Preferir BigDecimal para dinheiro e tipos temporais apropriados.
- Usar enums para estados e categorias fechadas.
- Evitar números e strings mágicas; extrair constantes quando isso
  melhorar a clareza.
- Documentar decisões não óbvias, invariantes e comportamentos de
  segurança.
- Não adicionar comentários que apenas repitam o código.
- Não usar Lombok automaticamente. Se já estiver adotado, respeitar os
  padrões existentes e evitar ocultar comportamentos importantes.
13. Processo obrigatório para cada task
    Antes de alterar o código:
1. Leia este AGENTS.md e os arquivos relevantes.
2. Identifique o fluxo atual e as camadas envolvidas.
3. Entenda os requisitos funcionais e as regras de negócio.
4. Identifique impactos em segurança, persistência, API e
   compatibilidade.
5. Apresente um plano curto quando a task envolver várias mudanças ou
   risco arquitetural.
6. Implemente a menor alteração completa que resolva o problema.
   Durante a implementação:
- Preserve padrões existentes que estejam de acordo com este
  documento.
- Não faça refatorações fora do escopo sem necessidade.
- Não altere contratos de API silenciosamente.
- Não remova funcionalidades existentes sem autorização.
- Não adicione dependências sem justificativa.
- Atualize testes e documentação afetados.
  Ao concluir, informe:
1. O que foi implementado.
2. Quais arquivos foram criados ou alterados.
3. Quais decisões arquiteturais foram tomadas.
4. Quais testes e comandos foram executados e seus resultados.
5. Quais limitações, riscos ou tarefas pendentes permanecem.
14. Checklist de revisão
    Antes de considerar qualquer task concluída, confirme:
- [ ] A implementação respeita a arquitetura Controller → Service →
  Repository/Gateway.
- [ ] As regras de negócio estão na camada Service/domínio, não no
  Controller.
- [ ] DTOs são usados na entrada e saída da API.
- [ ] Entradas são validadas no back-end.
- [ ] Entidades JPA não são expostas diretamente.
- [ ] Transações e concorrência foram consideradas.
- [ ] Rotas estão protegidas por padrão e permissões são verificadas
  no servidor.
- [ ] JWT é validado corretamente e segredos não estão no código.
- [ ] Cookies possuem atributos seguros e CSRF foi considerado.
- [ ] Senhas são armazenadas com hash seguro.
- [ ] CORS permite somente origens necessárias.
- [ ] Webhooks validam assinatura e são idempotentes, quando
  aplicável.
- [ ] Logs e erros não expõem informações sensíveis.
- [ ] Testes relevantes foram criados ou atualizados.
- [ ] Build e testes foram executados ou as limitações foram
  informadas.
- [ ] Nenhuma dependência ou abstração desnecessária foi introduzida.
15. Regra final
    O agente deve priorizar, nesta ordem:
1. Segurança e integridade dos dados.
2. Correção das regras de negócio.
3. Clareza e manutenção do código.
4. Testabilidade.
5. Desempenho, sem otimizações prematuras.
6. Simplicidade arquitetural.
   Não sacrifique segurança, consistência ou legibilidade para reduzir
   linhas de código ou acelerar uma implementação.