INSERT INTO categoria_produto (id, nome, descricao) VALUES
(1, 'Bebidas', 'Bebidas em geral'),
(2, 'Lanches', 'Sanduiches e lanches'),
(3, 'Sobremesas', 'Doces e sobremesas');

INSERT INTO cliente (id, nome, cpf, email, telefone) VALUES
(1, 'Maria Silva', '12345678909', 'maria@email.com', '79999999999'),
(2, 'Joao Santos', '98765432100', 'joao@email.com', '79888888888');

INSERT INTO endereco (id, endereco, numero, complemento, bairro, cidade, estado, cep, padrao, clientID) VALUES
(1, 'Rua das Flores', 100, 'Casa', 'Centro', 'Aracaju', 'SE', '49000000', true, 1),
(2, 'Avenida Brasil', 250, 'Apto 302', 'Jardins', 'Aracaju', 'SE', '49010000', true, 2),
(3, 'Rua A', 50, 'Casa 2', 'Atalaia', 'Aracaju', 'SE', '49020000', false, 1);

INSERT INTO forma_pagamento (id, nome, descricao) VALUES
(1, 'Pix', 'Pagamento via Pix'),
(2, 'Cartao de credito', 'Pagamento com cartao de credito'),
(3, 'Dinheiro', 'Pagamento em dinheiro');

INSERT INTO produto (id, nome, descricao, preco, disponivel, categoria_produtoid) VALUES
(1, 'Coca-Cola lata', 'Refrigerante 350ml', 6.50, true, 1),
(2, 'X-Burger', 'Hamburguer com queijo', 18.90, true, 2),
(3, 'Pudim', 'Pudim tradicional', 9.90, true, 3),
(4, 'Suco de Laranja', 'Suco natural 300ml', 8.00, false, 1);

INSERT INTO pedido (id, data_hora, status, valor_total, clientID, endereco_entregaid) VALUES
(1, CURRENT_TIMESTAMP, 'AGUARDANDO_CONFIRMACAO', 25.40, 1, 1),
(2, CURRENT_TIMESTAMP, 'CONFIRMADO', 18.90, 1, 3),
(3, CURRENT_TIMESTAMP, 'EM_PREPARO', 9.90, 2, 2),
(4, CURRENT_TIMESTAMP, 'SAIU_PARA_ENTREGA', 6.50, 1, 1),
(5, CURRENT_TIMESTAMP, 'ENTREGUE', 25.40, 1, 1),
(6, CURRENT_TIMESTAMP, 'CANCELADO', 18.90, 2, 2);

INSERT INTO itens_pedido (id, quantidade, preco_unitario, sub_total, pedidoid, produtoid) VALUES
(1, 1, 6.50, 6.50, 1, 1),
(2, 1, 18.90, 18.90, 1, 2),
(3, 1, 18.90, 18.90, 2, 2),
(4, 1, 9.90, 9.90, 3, 3),
(5, 1, 6.50, 6.50, 4, 1),
(6, 1, 6.50, 6.50, 5, 1),
(7, 1, 18.90, 18.90, 5, 2),
(8, 1, 18.90, 18.90, 6, 2);

INSERT INTO pagamento (id, valor_pago, data_hora, pedidoid, forma_pagamentoid) VALUES
(1, 25.40, CURRENT_TIMESTAMP, 1, 1),
(2, 18.90, CURRENT_TIMESTAMP, 2, 2),
(3, 9.90, CURRENT_TIMESTAMP, 3, 1),
(4, 6.50, CURRENT_TIMESTAMP, 4, 3),
(5, 25.40, CURRENT_TIMESTAMP, 5, 2),
(6, 18.90, CURRENT_TIMESTAMP, 6, 3);

ALTER TABLE categoria_produto ALTER COLUMN id RESTART WITH 4;
ALTER TABLE cliente ALTER COLUMN id RESTART WITH 3;
ALTER TABLE endereco ALTER COLUMN id RESTART WITH 4;
ALTER TABLE forma_pagamento ALTER COLUMN id RESTART WITH 4;
ALTER TABLE produto ALTER COLUMN id RESTART WITH 5;
ALTER TABLE pedido ALTER COLUMN id RESTART WITH 7;
ALTER TABLE itens_pedido ALTER COLUMN id RESTART WITH 9;
ALTER TABLE pagamento ALTER COLUMN id RESTART WITH 7;