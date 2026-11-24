ALTER TABLE products
    ADD COLUMN atualizado_em TIMESTAMPTZ,
    ADD COLUMN criado_por BIGINT,
    ADD COLUMN atualizado_por BIGINT,
    ADD CONSTRAINT fk_products_criado_por FOREIGN KEY (criado_por) REFERENCES users(id),
    ADD CONSTRAINT fk_products_atualizado_por FOREIGN KEY (atualizado_por) REFERENCES users(id);

ALTER TABLE sales
    ADD COLUMN criado_em TIMESTAMPTZ,
    ADD COLUMN atualizado_em TIMESTAMPTZ,
    ADD COLUMN criado_por BIGINT,
    ADD COLUMN atualizado_por BIGINT,
    ADD CONSTRAINT fk_sales_criado_por FOREIGN KEY (criado_por) REFERENCES users(id),
    ADD CONSTRAINT fk_sales_atualizado_por FOREIGN KEY (atualizado_por) REFERENCES users(id);

ALTER TABLE purchases
    ADD COLUMN criado_em TIMESTAMPTZ,
    ADD COLUMN atualizado_em TIMESTAMPTZ,
    ADD COLUMN criado_por BIGINT,
    ADD COLUMN atualizado_por BIGINT,
    ADD CONSTRAINT fk_purchases_criado_por FOREIGN KEY (criado_por) REFERENCES users(id),
    ADD CONSTRAINT fk_purchases_atualizado_por FOREIGN KEY (atualizado_por) REFERENCES users(id);