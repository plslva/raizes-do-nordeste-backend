CREATE TABLE usuarios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, nome VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE, senha_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL, consentimento_fidelidade BOOLEAN NOT NULL DEFAULT FALSE,
  consentimento_em TIMESTAMP(6) NULL, pontos_saldo INT NOT NULL DEFAULT 0,
  criado_em TIMESTAMP(6) NOT NULL
);
CREATE TABLE unidades (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, nome VARCHAR(100) NOT NULL,
  cidade VARCHAR(100) NOT NULL, uf VARCHAR(2) NOT NULL, ativa BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE produtos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, nome VARCHAR(120) NOT NULL,
  descricao VARCHAR(500) NOT NULL, ativo BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE cardapios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, unidade_id BIGINT NOT NULL,
  produto_id BIGINT NOT NULL, preco DECIMAL(12,2) NOT NULL,
  disponivel BOOLEAN NOT NULL DEFAULT TRUE, inicio_vigencia DATE NULL,
  fim_vigencia DATE NULL, CONSTRAINT uk_cardapio UNIQUE(unidade_id,produto_id),
  CONSTRAINT fk_cardapio_unidade FOREIGN KEY(unidade_id) REFERENCES unidades(id),
  CONSTRAINT fk_cardapio_produto FOREIGN KEY(produto_id) REFERENCES produtos(id)
);
CREATE TABLE estoques (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, unidade_id BIGINT NOT NULL,
  produto_id BIGINT NOT NULL, quantidade INT NOT NULL DEFAULT 0, versao BIGINT NOT NULL DEFAULT 0,
  CONSTRAINT uk_estoque UNIQUE(unidade_id,produto_id),
  CONSTRAINT fk_estoque_unidade FOREIGN KEY(unidade_id) REFERENCES unidades(id),
  CONSTRAINT fk_estoque_produto FOREIGN KEY(produto_id) REFERENCES produtos(id),
  CONSTRAINT ck_estoque_quantidade CHECK(quantidade>=0)
);
CREATE TABLE pedidos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, cliente_id BIGINT NOT NULL, unidade_id BIGINT NOT NULL,
  canal_pedido VARCHAR(20) NOT NULL, status VARCHAR(30) NOT NULL,
  total DECIMAL(12,2) NOT NULL, pontos_resgatados INT NOT NULL DEFAULT 0,
  pontos_creditados BOOLEAN NOT NULL DEFAULT FALSE,
  idempotency_key VARCHAR(100) NOT NULL UNIQUE, fingerprint VARCHAR(64) NOT NULL,
  criado_em TIMESTAMP(6) NOT NULL,
  CONSTRAINT fk_pedido_cliente FOREIGN KEY(cliente_id) REFERENCES usuarios(id),
  CONSTRAINT fk_pedido_unidade FOREIGN KEY(unidade_id) REFERENCES unidades(id)
);
CREATE TABLE itens_pedido (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, pedido_id BIGINT NOT NULL, produto_id BIGINT NOT NULL,
  quantidade INT NOT NULL, preco_unitario DECIMAL(12,2) NOT NULL, subtotal DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_item_pedido FOREIGN KEY(pedido_id) REFERENCES pedidos(id),
  CONSTRAINT fk_item_produto FOREIGN KEY(produto_id) REFERENCES produtos(id)
);
CREATE TABLE pagamentos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, pedido_id BIGINT NOT NULL UNIQUE,
  status VARCHAR(20) NOT NULL, transacao_externa VARCHAR(80) NOT NULL,
  mensagem VARCHAR(180) NOT NULL, criado_em TIMESTAMP(6) NOT NULL,
  CONSTRAINT fk_pagamento_pedido FOREIGN KEY(pedido_id) REFERENCES pedidos(id)
);
CREATE TABLE movimentacoes_estoque (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, estoque_id BIGINT NOT NULL,
  tipo VARCHAR(20) NOT NULL, quantidade INT NOT NULL, pedido_id BIGINT NULL,
  criado_em TIMESTAMP(6) NOT NULL,
  CONSTRAINT fk_mov_estoque FOREIGN KEY(estoque_id) REFERENCES estoques(id)
);
CREATE TABLE movimentacoes_pontos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, cliente_id BIGINT NOT NULL, pedido_id BIGINT NULL,
  delta INT NOT NULL, motivo VARCHAR(50) NOT NULL, criado_em TIMESTAMP(6) NOT NULL,
  CONSTRAINT fk_mov_pontos_cliente FOREIGN KEY(cliente_id) REFERENCES usuarios(id)
);
CREATE TABLE auditorias (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, usuario_id BIGINT NULL, acao VARCHAR(80) NOT NULL,
  recurso VARCHAR(80) NOT NULL, recurso_id BIGINT NULL,
  detalhes VARCHAR(400) NULL, criado_em TIMESTAMP(6) NOT NULL
);
CREATE INDEX idx_pedidos_canal_status ON pedidos(canal_pedido,status);
CREATE INDEX idx_pedidos_unidade ON pedidos(unidade_id);
CREATE INDEX idx_auditorias_criado ON auditorias(criado_em);
