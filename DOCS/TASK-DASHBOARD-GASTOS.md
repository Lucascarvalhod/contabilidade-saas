# Plano de implementação — Dashboard de gastos

## Modelo e regras de negócio

- Implementar o domínio `expense`, seguindo a organização existente em `entity`, `repository`, `service`, `controller` e `dto`. O fluxo deve permanecer Controller → Service → Repository; usar DTOs e não expor entidades JPA.
- Cada gasto deve conter `id`, `user_id` (FK para `users`), `category`, `description`, `amount NUMERIC(12,2)`, `expense_date DATE`, `created_at` e `updated_at`. O valor deve ser maior que zero.
- As categorias são um conjunto fechado, alinhado ao front-end: `Moradia`, `Alimentação`, `Transporte`, `Lazer` e `Saúde`. Modelá-las como enum no backend e persistir o valor de forma compatível com a migration. Não criar tabela nem CRUD de categorias: categorias personalizadas não fazem parte do contrato.
- O relacionamento é `User 1:N Expense`. Não criar relacionamento bidirecional ou `CascadeType.ALL` sem necessidade.
- O usuário deve vir da identidade autenticada, nunca do corpo da requisição. O filtro JWT atual coloca o UUID do usuário como principal; limitar buscas, alterações e exclusões ao usuário autenticado e responder 404 para recursos fora do escopo dele.

## API e segurança

- Gastos: `POST /api/expenses`, `GET /api/expenses` paginado e filtrável por período/categoria, `GET /api/expenses/{id}`, `PUT /api/expenses/{id}` e `DELETE /api/expenses/{id}`.
- Proteger as rotas com a configuração existente. Como a autenticação usa cookie, manter CSRF habilitado e exigir token CSRF nas operações de escrita. Atualizar CORS somente se houver novas origens necessárias.
- Antes de operações de escrita, a SPA deve chamar `GET /auth/csrf` com credenciais incluídas. A API retorna `{ "token": "..." }` e grava o cookie CSRF; enviar o token retornado no cabeçalho `X-XSRF-TOKEN` junto com `credentials: "include"` nas operações seguintes. O cookie CSRF é HttpOnly, portanto a SPA não deve tentar lê-lo via JavaScript.
- Em produção, permitir a origem exata `https://dashboard-fullstack-uk19.vercel.app`. Como frontend e API estão em domínios diferentes, cookies cross-site exigem `SameSite=None; Secure`; ainda assim, validar no navegador se a política de cookies de terceiros permite o envio.
- Validar os DTOs com Bean Validation; aplicar no service as regras que dependem do usuário ou do estado persistido. Usar os formatos de erro já centralizados em `GlobalExceptionHandler`.

## Dashboard e contrato do front-end

- Expor um endpoint de leitura, por exemplo `GET /api/expenses/dashboard?from=2026-05&to=2026-10`, com período inclusivo e validação de formato/ordem.
- A resposta deve corresponder a `ExpenseDashboardData`:

  ```ts
  export type ExpenseCategory =
    | "Moradia"
    | "Alimentação"
    | "Transporte"
    | "Lazer"
    | "Saúde";

  export interface MonthlyExpense {
    month: string;
    year: number;
    monthNumber: number;
    amount: number;
  }

  export interface CategoryExpense {
    category: ExpenseCategory;
    amount: number;
  }

  export interface ExpenseDashboardData {
    monthlyExpenses: MonthlyExpense[];
    categories: CategoryExpense[];
  }
  ```

- `monthlyExpenses` deve somar os gastos por ano e mês, em ordem cronológica; `month` deve ser o nome do mês em português (`Janeiro` a `Dezembro`) e `monthNumber` seu número de 1 a 12. `categories` deve somar os gastos por categoria no período selecionado. Ambas as agregações devem respeitar o usuário autenticado.
- Os totais são derivados dos gastos e não devem ser persistidos em tabelas próprias. Fazer agregações no banco, sem carregar todos os gastos em memória.
- A moeda é sempre real brasileiro (BRL). Persistir valores monetários como `BigDecimal`/`NUMERIC(12,2)` e devolvê-los como números JSON em reais (por exemplo, `123.45`, não centavos). No front-end, formatar a exibição com locale `pt-BR` e moeda `BRL`; não fazer conversão cambial.

## Migrações e testes

- Adicionar migration Flyway posterior à `V1__create_users.sql` para a tabela de gastos, chave estrangeira, índices e constraints, incluindo a restrição de categoria ao conjunto fechado definido acima. Manter `ddl-auto=validate`.
- Cobrir validação dos DTOs; integração de persistência e CRUD; isolamento entre usuários; categoria inválida ou inexistente; autenticação e CSRF nas rotas; e agregações do dashboard com dados de mais de um mês e categoria, verificando formato, ordenação e valores em reais.
