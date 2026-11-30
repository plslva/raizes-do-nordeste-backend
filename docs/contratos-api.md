# Contratos HTTP e casos importantes

**Prefixo:** `http://localhost:8080`. JWT `Authorization: Bearer <accessToken>` em operações privadas. `Content-Type: application/json`. Listas usam `page` base zero, `limit` entre 1 e 50.

## 1. POST /auth/login — público

Request `{"email":"cliente@raizes.local","senha":"SENHA_SEED"}`.
Response **200**: `{"accessToken":"eyJ...","tokenType":"Bearer","role":"CLIENTE"}`. Falha: **401** `CREDENCIAIS_INVALIDAS`.

## 2. POST /auth/cadastro — público

Request `{"nome":"Cliente Exemplo","email":"cliente2@example.com","senha":"MinhaSenhaForte123"}`.
Response **201**: objeto `UsuarioResponse`, sem hash. Erros: **400** formato/senha curta, **409** e-mail duplicado.

## 3. GET /unidades e GET /produtos — público

Query `?page=0&limit=10`. Response **200** `Page<T>` do Spring (`content`, `totalElements`, `pageable`, ...). Erro **400** paginação inválida.

## 4. POST /unidades — ADMIN

Request `{"nome":"Raízes São Luís","cidade":"São Luís","uf":"MA"}`. Response **201** com `id,nome,cidade,uf,ativa`. Erros **401/403/400**.

## 5. POST /produtos — GERENTE/ADMIN

Request `{"nome":"Bolo de macaxeira","descricao":"Fatia individual"}`. Response **201** com `id,nome,descricao,ativo`.

## 6. POST /cardapios — GERENTE/ADMIN

Request `{"unidadeId":1,"produtoId":1,"preco":12.50,"disponivel":true}`. Response **201**; **404** IDs ausentes; **409** vínculo já existente.

## 7. GET /cardapios/unidades/{id} — público

Response **200** paginada. Cada item: `{"id":1,"unidadeId":1,"produtoId":1,"produto":"Cuscuz tradicional","preco":12.50,"disponivel":true}`. Disponibilidade considera janela sazonal, quando definida no banco.

## 8. GET /estoque — ADMIN/GERENTE/ATENDENTE

Query `?unidadeId=1&produtoId=1`; response **200** `{"unidadeId":1,"produtoId":1,"quantidade":100}`. **404** se unidade/produto não existem, zero se saldo não cadastrado.

## 9. POST /estoque/entradas e POST /estoque/saidas — ADMIN/GERENTE/ATENDENTE

Request `{"unidadeId":1,"produtoId":1,"quantidade":5}`. Response **201** na entrada, **200** na saída; body inclui novo saldo. **409** saldo insuficiente; **400** quantidade negativa.

## 10. POST /pedidos — CLIENTE/ATENDENTE/ADMIN

Cabeçalho obrigatório `Idempotency-Key: UUID-novo`; **nunca** reutilizar em pedidos diferentes.
Request:

```json
{"unidadeId":1,"canalPedido":"TOTEM","formaPagamento":"MOCK","itens":[{"produtoId":1,"quantidade":2}],"pontosResgatar":0}
```

Response **201**:

```json
{"id":1,"unidadeId":1,"clienteId":4,"canalPedido":"TOTEM","status":"AGUARDANDO_PAGAMENTO","total":25.00,"pontosResgatados":0,"criadoEm":"2026-11-16T15:00:00Z","itens":[{"produtoId":1,"produto":"Cuscuz tradicional","quantidade":2,"precoUnitario":12.50,"subtotal":25.00}]}
```

Respostas de erro: **400** canal ausente/inválido ou item incorreto; **404** unidade/produto não encontrado; **409** sem estoque, fora do cardápio ou idempotência conflitante.

## 11. GET /pedidos e GET /pedidos/{id} — token

Exemplo: `GET /pedidos?canalPedido=TOTEM&status=AGUARDANDO_PAGAMENTO&page=0&limit=10`. Resposta **200** paginada. Cliente vê só os próprios; demais roles podem listar. **403** se cliente pede pedido de terceiro; **404** pedido inexistente.

## 12. POST /pagamentos/mock/{pedidoId} — CLIENTE/ATENDENTE/ADMIN

Request `{"aprovar":true}`. Response **201**:
`{"id":1,"pedidoId":1,"status":"APROVADO","transacaoExterna":"MOCK-uuid","mensagem":"Pagamento simulado aprovado","statusPedido":"PAGO"}`.
Com `aprovar:false`, status `RECUSADO`, statusPedido `PAGAMENTO_RECUSADO`, estoque devolvido. Repetição idêntica reaproveita registro; troca de resultado retorna **409**.

## 13. PATCH /pedidos/{id}/status — COZINHA/GERENTE/ADMIN

Request `{"status":"EM_PREPARO"}` e depois `PRONTO`, `ENTREGUE`. Response **200** `PedidoResponse`. Ordem inválida **409**; CLIENTE **403**.

## 14. PATCH /pedidos/{id}/cancelamento — token

Response **200** se pedido ainda não foi pago; **409** após pagamento, pois estorno não existe neste MVP.

## 15. GET /pagamentos/pedidos/{pedidoId} — token

Response **200** PagamentoResponse; **404** ainda não realizado; **403** acesso alheio.

## 16. GET /fidelidade/saldo e /fidelidade/historico — token

Response **200** saldo `{ "clienteId":4,"saldo":0,"consentimentoFidelidade":false }` e histórico de deltas.

## 17. PATCH /usuarios/me/consentimento — token

Request `{"consentimento":true}`. Response **200** com usuário e estado; data registrada internamente no banco. Revogação: `false`.

## 18. GET /auditoria — ADMIN

Response **200** array limitado aos últimos 50 eventos, sem expor dados sigilosos; CLIENTE **403**.

## Erro comum

`{"error":"VALIDACAO","message":"Dados inválidos","details":[{"field":"itens[0].quantidade","issue":"deve ser maior que 0"}],"timestamp":"2026-11-16T15:00:00Z","path":"/pedidos","requestId":"uuid"}`.
