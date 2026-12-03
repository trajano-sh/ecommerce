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