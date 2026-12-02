CREATE DATABASE IF NOT EXISTS dweb_jstl
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
USE dweb_jstl;
CREATE TABLE pais (
                      id INT AUTO_INCREMENT PRIMARY KEY,
                      nome VARCHAR(100) NOT NULL,
                      sigla VARCHAR(5) NOT NULL
);
CREATE TABLE estado (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(100) NOT NULL,
                        sigla VARCHAR(5) NOT NULL,
                        pais_id INT NOT NULL,
                        FOREIGN KEY (pais_id) REFERENCES pais(id)
);
CREATE TABLE cidade (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(100) NOT NULL,
                        estado_id INT NOT NULL,
                        FOREIGN KEY (estado_id) REFERENCES estado(id)
);
CREATE TABLE pessoa (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(120) NOT NULL,
                        telefone VARCHAR(30) NOT NULL,
                        email VARCHAR(120) NOT NULL,
                        cidade_id INT NULL,
                        FOREIGN KEY (cidade_id) REFERENCES cidade(id)
);
-- Dados iniciais
INSERT INTO pais (nome, sigla) VALUES ('Brasil', 'BR');
INSERT INTO estado (nome, sigla, pais_id) VALUES ('Amazonas', 'AM', 1);
INSERT INTO cidade (nome, estado_id) VALUES ('Manaus', 1), ('Manacapuru',
                                                            1), ('Autazes', 1);
INSERT INTO pessoa (nome, telefone, email, cidade_id) VALUES
                                                          ('Rogério', '3234-5678', 'rogerio@ifam.edu.br', 1),
                                                          ('João', '3234-0001', 'joao@ifam.edu.br', 1),
                                                          ('Maria', '3234-0002', 'maria@ifam.edu.br', 2);