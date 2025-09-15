-- Adicionar nova coluna code_int para código inteiro
ALTER TABLE products ADD COLUMN code_int INTEGER;

-- Criar sequência para gerar códigos inteiros automaticamente
CREATE SEQUENCE product_code_seq START WITH 1 INCREMENT BY 1;

-- Atualizar produtos existentes com códigos inteiros baseados no ID
UPDATE products SET code_int = nextval('product_code_seq');

-- Criar índice único para a nova coluna
CREATE UNIQUE INDEX idx_products_code_int ON products(code_int);

-- Adicionar constraint para garantir que code_int seja único e não nulo na v2
-- Por enquanto, deixamos nullable para manter compatibilidade com v1
