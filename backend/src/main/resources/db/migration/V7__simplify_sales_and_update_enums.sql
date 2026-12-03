DROP TABLE sale_items;
DROP TABLE purchase_items;
DROP TABLE purchases;
DROP TABLE products;

ALTER TABLE sales ADD COLUMN descricao VARCHAR(150) NOT NULL;
ALTER TABLE sales ADD COLUMN quantidade INTEGER NOT NULL DEFAULT 1 CHECK (quantidade > 0);
ALTER TABLE sales RENAME COLUMN codigo_por_pedido_externo TO codigo_pedido_externo;
ALTER TABLE sales ALTER COLUMN status SET NOT NULL;

ALTER TABLE expenses DROP CONSTRAINT expenses_categoria_check;
ALTER TABLE expenses ADD CONSTRAINT expenses_categoria_check
    CHECK (categoria IN (
        'EMBALAGEM',
        'MARKENTING_ADS',
        'IMPOSTOS',
        'OPERACIONAL',
        'OUTROS',
        'MERCADORIA'
    ));
ALTER TABLE sales DROP CONSTRAINT sales_canal_check;
ALTER TABLE sales ADD CONSTRAINT sales_canal_check
    CHECK (canal IN ('SHOPEE', 'MERCADO_LIVRE', 'DIRETO', 'TIK_TOK_SHOP'));

ALTER TABLE sales DROP CONSTRAINT sales_status_check;
ALTER TABLE sales ADD CONSTRAINT sales_status_check
    CHECK (status IN ('PENDENTE', 'PAGO', 'ENVIADO', 'ENTREGUE', 'CANCELADO', 'DEVOLVIDO'));