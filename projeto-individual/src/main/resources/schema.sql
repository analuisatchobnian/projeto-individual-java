-- Script de criação das tabelas do projeto Restaurante (H2)
CREATE TABLE IF NOT EXISTS restaurante (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS item_cardapio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    restaurante_id INT NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    preco DOUBLE NOT NULL,
    descricao VARCHAR(255),
    categoria VARCHAR(20),
    mililitros INT,
    FOREIGN KEY (restaurante_id) REFERENCES restaurante(id)
);

CREATE TABLE IF NOT EXISTS avaliacao_bebida (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    nota INT NOT NULL,
    FOREIGN KEY (item_id) REFERENCES item_cardapio(id)
);

CREATE TABLE IF NOT EXISTS pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    restaurante_id INT NOT NULL,
    cliente VARCHAR(100) NOT NULL,
    FOREIGN KEY (restaurante_id) REFERENCES restaurante(id)
);

CREATE TABLE IF NOT EXISTS pedido_item (
    pedido_id INT NOT NULL,
    item_id INT NOT NULL,
    FOREIGN KEY (pedido_id) REFERENCES pedido(id),
    FOREIGN KEY (item_id) REFERENCES item_cardapio(id)
);

CREATE TABLE IF NOT EXISTS avaliacao_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    nota INT NOT NULL,
    FOREIGN KEY (pedido_id) REFERENCES pedido(id)
);
