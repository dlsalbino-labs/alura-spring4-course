-- Clientes sincronizados com o realm do Keycloak (ecommerce-realm.json)
-- Estes clientes precisam existir na base para que pedidos possam ser criados.
-- Nao informamos o ID para que o PostgreSQL use a sequence (BIGSERIAL)
-- automaticamente, evitando "duplicate key violation" no Hibernate.
INSERT INTO clientes (nome, email) VALUES
    ('João Silva', 'joao@email.com');
