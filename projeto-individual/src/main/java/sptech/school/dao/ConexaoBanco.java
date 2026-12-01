package sptech.school.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBanco {

    // Banco H2 em arquivo: cria o arquivo delivery-db.mv.db na raiz do projeto
    private static final String URL = "jdbc:h2:./delivery-db";
    private static final String USUARIO = "sa";
    private static final String SENHA = "";

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    public static void criarTabelas() {
        String[] comandos = {
                "CREATE TABLE IF NOT EXISTS restaurante ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "nome VARCHAR(100) NOT NULL UNIQUE)",

                "CREATE TABLE IF NOT EXISTS item_cardapio ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "restaurante_id INT NOT NULL, "
                        + "tipo VARCHAR(10) NOT NULL, "
                        + "nome VARCHAR(100) NOT NULL, "
                        + "preco DOUBLE NOT NULL, "
                        + "descricao VARCHAR(255), "
                        + "categoria VARCHAR(20), "
                        + "mililitros INT, "
                        + "FOREIGN KEY (restaurante_id) REFERENCES restaurante(id))",

                "CREATE TABLE IF NOT EXISTS avaliacao_bebida ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "item_id INT NOT NULL, "
                        + "nota INT NOT NULL, "
                        + "FOREIGN KEY (item_id) REFERENCES item_cardapio(id))",

                "CREATE TABLE IF NOT EXISTS pedido ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "restaurante_id INT NOT NULL, "
                        + "cliente VARCHAR(100) NOT NULL, "
                        + "FOREIGN KEY (restaurante_id) REFERENCES restaurante(id))",

                "CREATE TABLE IF NOT EXISTS pedido_item ("
                        + "pedido_id INT NOT NULL, "
                        + "item_id INT NOT NULL, "
                        + "FOREIGN KEY (pedido_id) REFERENCES pedido(id), "
                        + "FOREIGN KEY (item_id) REFERENCES item_cardapio(id))",

                "CREATE TABLE IF NOT EXISTS avaliacao_pedido ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "pedido_id INT NOT NULL, "
                        + "nota INT NOT NULL, "
                        + "FOREIGN KEY (pedido_id) REFERENCES pedido(id))"
        };

        try (Connection conn = getConexao(); Statement st = conn.createStatement()) {
            for (String sql : comandos) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao criar tabelas", e);
        }
    }
}