# Raízes do Nordeste — API REST (Back-end)

Projeto **Spring Boot 3.5.16 / Java 21 / MySQL 8.4** para a rede Raízes do Nordeste. Fluxo implementado: **criar pedido com canal obrigatório -> reservar estoque na unidade -> simular pagamento -> atualizar status até a entrega**. Pagamento **somente mock**, sem integração financeira real.

## Pré-requisitos

- Java 21 (`java -version`), Apache Maven 3.9+ (`mvn -version`)
- Docker e Docker Compose com MySQL 8.4, **ou** servidor MySQL 8 instalado
- Postman ou Insomnia para importar `postman/RaizesDoNordeste.postman_collection.json`
- IntelliJ IDEA

## Execução local

1. Duplique `.env.example` como `.env`. Altere obrigatoriamente `APP_JWT_SECRET` e `APP_SEED_ADMIN_PASSWORD`;.
2. Inicie o banco: `docker compose --env-file .env up -d` (MySQL exposto em **localhost:3307**). A pasta é persistida em volume Docker.
3. No IntelliJ, abra a pasta do projeto como projeto Maven, aguarde a indexação das dependências. No Windows PowerShell rode `./scripts/iniciar.ps1`; em Linux/macOS use `bash scripts/iniciar.sh`. Os scripts carregam `.env` e habilitam o perfil **dev**, que cria dados de demonstração se o banco estiver vazio.
4. Alternativamente, exporte as variáveis de `.env` no terminal e execute `mvn spring-boot:run -Dspring-boot.run.profiles=dev`.
5. A migration `V1__schema.sql` cria as tabelas automaticamente (Flyway); Hibernate realiza validação do esquema. Não crie tabelas manualmente.
6. A API fica em `http://localhost:8080`, o Swagger em **http://localhost:8080/swagger-ui.html**, a especificação OpenAPI em `http://localhost:8080/v3/api-docs` e o health check em `http://localhost:8080/actuator/health`.

**Atenção:** `.env.example` contém **credenciais didáticas apenas para ambiente local**; substitua-as antes de qualquer publicação. Seed é desativado fora dos perfis `dev` e `test`. **Não exponha o serviço como produção** sem TLS, gestão de segredos, controle de abuso, revogação de token e política de retenção.

## Seed inicial (somente perfil dev)

- Unidade 1: Raízes Recife Centro; produtos 1: Cuscuz tradicional (R$12,50), 2: Tapioca queijo (R$16,00); saldo inicial 100 unidades por produto.
- Usuários: `admin@raizes.local` (ADMIN), `gerente@raizes.local` (GERENTE), `cozinha@raizes.local` (COZINHA), `cliente@raizes.local` (CLIENTE).
- Senha inicial para todos: valor da variável `APP_SEED_ADMIN_PASSWORD`. O seed não sobrescreve senhas já existentes.
- Para testar novamente com banco zerado: **cuidado, isso apaga dados** — `docker compose down -v` e `docker compose --env-file .env up -d`.

## Fluxo mínimo reproduzível

1. `POST /auth/login` com `{"email":"cliente@raizes.local","senha":"<APP_SEED_ADMIN_PASSWORD>"}`; copie o `accessToken`.
2. `GET /cardapios/unidades/1` para validar preços e disponibilidade.
3. `POST /pedidos` com `Authorization: Bearer <token>` e cabeçalho **Idempotency-Key: <UUID>**:

```json
{
  "unidadeId": 1,
  "canalPedido": "APP",
  "formaPagamento": "MOCK",
  "itens": [{"produtoId": 1, "quantidade": 2}],
  "pontosResgatar": 0
}
```

4. Confira `201`, `status=AGUARDANDO_PAGAMENTO` e redução do estoque em 2. Repita mesma chave e mesmo body: retorna **201** com o mesmo ID sem nova reserva.
5. `POST /pagamentos/mock/{id}` com `{"aprovar":true}`. Confira `statusPedido=PAGO`.
6. Faça login como `cozinha@raizes.local` e envie `PATCH /pedidos/{id}/status` na sequência: `EM_PREPARO`, `PRONTO`, `ENTREGUE`.
7. Faça login como admin e consulte `GET /auditoria`; verifique o histórico das ações.

Para pagamento negado, crie outro pedido com chave nova e envie `{"aprovar":false}`: `PAGAMENTO_RECUSADO`, com devolução de estoque e pontos. O mock não realiza cobrança nem estorno externo. **Pedidos pagos não podem ser cancelados por este MVP**, já que falta integração de reembolso.

## Coleção Postman (ordem e evidência)

1. Importar `postman/RaizesDoNordeste.postman_collection.json`.
2. Criar um ambiente com `baseUrl=http://localhost:8080` e `senhaSeed=<APP_SEED_ADMIN_PASSWORD>`.
3. Executar as pastas na ordem **T01...T24 (incluindo T06B)**; a coleção usa scripts para capturar tokens e IDs e verificar respostas. Mantenha o banco no estado do seed inicial para evitar testes de conflito dependentes de execuções passadas.

## Modelo do banco e decisões

- `usuarios` guarda senha com BCrypt, papel de acesso, consentimento e saldo de pontos.
- `unidades`, `produtos` e `cardapios` controlam preços e disponibilidade por estabelecimento.
- `estoques` aplica saldo por par `(unidade_id, produto_id)` e bloqueio pessimista (`SELECT FOR UPDATE`) para evitar venda acima do saldo.
- `pedidos` contém `canal_pedido` obrigatório, status, chave idempotente e referência ao cliente/unidade. Itens guardam preço histórico.
- `pagamentos` registra decisão do mock, sem receber cartão, CPF ou outros dados financeiros.
- `movimentacoes_estoque`, `movimentacoes_pontos` e `auditorias` registram rastreabilidade operacional.
- **Fidelidade:** consentimento explícito, resgate de 100 pontos por R$5 na criação, crédito de 1 ponto a cada R$1 do pedido entregue. Pontos não são concedidos sem consentimento.
- **Campanhas:** modeladas como evolução planejada (ver `docs/decisoes.md`), não implementadas no MVP.

## Endpoints

| Método | Caminho | Acesso | Propósito |
|---|---|---|---|
| POST | `/auth/cadastro` | Público | Cadastro de CLIENTE |
| POST | `/auth/login` | Público | JWT |
| GET | `/usuarios/me` | Token | Perfil |
| PATCH | `/usuarios/me/consentimento` | Token | Registro LGPD |
| GET/POST | `/unidades` | Público / ADMIN | Consulta e cadastro |
| GET/POST | `/produtos` | Público / ADMIN,GERENTE | Consulta e cadastro |
| GET | `/cardapios/unidades/{id}` | Público | Cardápio por unidade |
| POST | `/cardapios` | ADMIN,GERENTE | Associar produto |
| GET | `/estoque?unidadeId=&produtoId=` | ADMIN,GERENTE,ATENDENTE | Consultar saldo |
| POST | `/estoque/entradas`, `/estoque/saidas` | ADMIN,GERENTE,ATENDENTE | Movimentar estoque |
| POST | `/pedidos` | CLIENTE,ATENDENTE,ADMIN | Criar com Idempotency-Key |
| GET | `/pedidos?canalPedido=APP&status=PAGO&page=0&limit=10` | Token | Paginação e filtro por canal |
| GET | `/pedidos/{id}` | Token | Detalhar com controle de proprietário |
| PATCH | `/pedidos/{id}/status` | COZINHA,GERENTE,ADMIN | Próxima etapa da cozinha |
| PATCH | `/pedidos/{id}/cancelamento` | Token | Cancelamento antes do pagamento |
| POST | `/pagamentos/mock/{pedidoId}` | CLIENTE,ATENDENTE,ADMIN | Simulação aprovada/negada |
| GET | `/pagamentos/pedidos/{pedidoId}` | Token | Consultar transação mock |
| GET | `/fidelidade/saldo`, `/fidelidade/historico` | Token | Pontos e resgates |
| GET | `/auditoria` | ADMIN | Eventos operacionais sensíveis |

Todos os endpoints expõem exemplos de estrutura e tipos no Swagger gerado a partir dos controllers/records. Os detalhes técnicos e exemplos adicionais estão em `docs/contratos-api.md`.

## Formato comum de erro

```json
{
  "error": "CONFLITO", "message": "Estoque insuficiente para produto 1",
  "details": [], "timestamp": "2026-11-16T15:00:00Z",
  "path": "/pedidos", "requestId": "uuid"
}
```

**Status:** 400 para input inválido; 401 sem JWT; 403 permissão ausente; 404 inexistente; 409 regra de negócio; 200 consulta/transição; 201 criação.

## Estrutura técnica

```text
src/main/java/br/com/raizes/
├─ api/              controllers, DTOs, tratamento de erros
├─ application/      casos de uso, validações e transações
├─ config/           JWT, Spring Security, OpenAPI, seed dev
├─ domain/           entidades e enumeradores
└─ infrastructure/   repositórios JPA
src/main/resources/db/migration/V1__schema.sql
src/test/java/.../FluxoPedidoIntegrationTest.java
postman/RaizesDoNordeste.postman_collection.json
diagramas/{casos_uso,der,classes,arquitetura,sequencia}.png/.pdf/.dot
relatorio/Projeto_Multidisciplinar_Back_End.pdf
```