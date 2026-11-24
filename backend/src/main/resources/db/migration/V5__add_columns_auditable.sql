ALTER TABLE expenses
ADD COLUMN criado_por BIGINT,
ADD COLUMN atualizado_por BIGINT,
ADD CONSTRAINT fk_expenses_criado_por FOREIGN KEY (criado_por) REFERENCES users(id),
ADD CONSTRAINT fk_expenses_atualizado_por FOREIGN KEY (atualizado_por) REFERENCES users(id);
