-- Inserir alguns dados de exemplo para teste

INSERT INTO customers (name, email, cpf, birth_date) VALUES
                                                         ('João Silva', 'joao@email.com', '12345678901', '1985-06-15'),
                                                         ('Maria Santos', 'maria@email.com', '98765432100', '1990-03-22'),
                                                         ('Pedro Oliveira', 'pedro@email.com', '45678912345', '1988-11-08');

INSERT INTO products (name, description, price, stock) VALUES
                                                           ('Smartphone Galaxy', 'Smartphone Samsung Galaxy com 128GB', 1299.99, 50),
                                                           ('Notebook Dell', 'Notebook Dell Inspiron 15 com Intel i5', 2499.99, 25),
                                                           ('Mouse Gamer', 'Mouse gamer RGB com 7 botões', 89.99, 100),
                                                           ('Teclado Mecânico', 'Teclado mecânico RGB para gaming', 199.99, 75),
                                                           ('Monitor 24"', 'Monitor LED 24 polegadas Full HD', 899.99, 30);

-- Inserir alguns pedidos de exemplo
INSERT INTO orders (customer_id, order_date, total_amount) VALUES
                                                               (1, '2024-01-15 10:30:00', 1389.98),
                                                               (2, '2024-01-16 14:45:00', 2499.99),
                                                               (1, '2024-01-17 09:15:00', 289.98);

-- Inserir itens dos pedidos
INSERT INTO order_items (order_id, product_id, quantity, unit_price, total_price) VALUES
                                                                                      (1, 1, 1, 1299.99, 1299.99),
                                                                                      (1, 3, 1, 89.99, 89.99),
                                                                                      (2, 2, 1, 2499.99, 2499.99),
                                                                                      (3, 4, 1, 199.99, 199.99),
                                                                                      (3, 3, 1, 89.99, 89.99);