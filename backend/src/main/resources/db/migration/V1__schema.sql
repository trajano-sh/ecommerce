CREATE TABLE expenses (
    id BIGSERIAL PRIMARY KEY,
    descricao VARCHAR(255) NOT NULL,
    categoria VARCHAR(255) NOT NULL CHECK (
        categoria IN ('EMBALAGEM', 'MARKETING_ADS', 'IMPOSTOS', 'OPERACIONAL', 'OUTROS')
    ),
    valor NUMERIC(12, 2) NOT NULL,
    data_gasto DATE NOT NULL,
    recorrente BOOLEAN NOT NULL
);

CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    sku VARCHAR(255) UNIQUE,
    preco_venda NUMERIC(12, 2) NOT NULL,
    custo_medio NUMERIC(12, 2) NOT NULL,
    quantidade_estoque INTEGER NOT NULL DEFAULT 0,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE sales (
    id BIGSERIAL PRIMARY KEY,
    canal VARCHAR(100) NOT NULL CHECK (
        canal IN ('SHOPPE', 'MERCADO_LIVRE', 'DIRETO','TIK_TOK_SHOP')
    ),
    codigo_por_pedido_externo VARCHAR(255) UNIQUE,
    nome_comprador VARCHAR(255),
    status VARCHAR(255) NOT NULL CHECK (
        status IN ('PENDENTE', 'PAGO', 'ENVIADO', 'ENTREGUE', 'CANCELADO')
    ),
    valor_bruto NUMERIC(12,2) NOT NULL,
    taxa_marketplace NUMERIC(12,2) NOT NULL,
    custo_frete_vendedor NUMERIC(12,2) NOT NULL,
    data_venda DATE NOT NULL
);

CREATE TABLE sale_items (
    id BIGSERIAL PRIMARY KEY,
    sale_id BIGINT NOT NULL REFERENCES sales(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id),
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(12, 2) NOT NULL CHECK (preco_unitario >= 0),
    custo_unitario NUMERIC(12, 2) NOT NULL CHECK (custo_unitario >= 0),
    subtotal NUMERIC(12, 2) NOT NULL CHECK (subtotal >= 0),
    custo_total NUMERIC(12, 2) NOT NULL CHECK (custo_total >= 0)
);

CREATE TABLE purchases (
    id BIGSERIAL PRIMARY KEY,
    fornecedor VARCHAR(255) NOT NULL,
    numero_nota VARCHAR(255) NOT NULL,
    data_compra TIMESTAMP NOT NULL,
    valor_frete NUMERIC(12, 2) NOT NULL CHECK (valor_frete >= 0),
    valor_total NUMERIC(12, 2) NOT NULL CHECK (valor_total >= 0)
);

CREATE TABLE purchase_items (
    id BIGSERIAL PRIMARY KEY,
    purchase_id BIGINT NOT NULL REFERENCES purchases(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id),
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    custo_unitario NUMERIC(12, 2) NOT NULL CHECK (custo_unitario >= 0),
    subtotal NUMERIC(12, 2) NOT NULL CHECK (subtotal >= 0)
);

CREATE INDEX idx_purchase_items_purchase_id ON purchase_items(purchase_id);
CREATE INDEX idx_purchase_items_product_id ON purchase_items(product_id);
CREATE INDEX idx_sale_items_sale_id ON sale_items(sale_id);
CREATE INDEX idx_sale_items_product_id ON sale_items(product_id);