package sptech.school.dao;

import sptech.school.Bebida;
import sptech.school.Categoria;
import sptech.school.ItemCardapio;
import sptech.school.Pedido;
import sptech.school.Prato;
import sptech.school.Restaurante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class RestauranteDao {

    public RestauranteDao() {
        ConexaoBanco.criarTabelas();
    }

    // Cadastra um item sem apagar os demais dados do restaurante.
    public void cadastrarItem(String nomeRestaurante, ItemCardapio item) {
        if (nomeRestaurante == null || nomeRestaurante.isBlank()) {
            throw new IllegalArgumentException("O nome do restaurante é obrigatório.");
        }
        if (item == null) {
            throw new IllegalArgumentException("O item não pode ser nulo.");
        }

        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);
            try {
                Integer restauranteId = buscarOuCriarRestaurante(conn, nomeRestaurante);
                inserirItem(conn, restauranteId, item);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar item", e);
        }
    }

    // Lista os itens persistidos no banco para o restaurante informado.
    public List<ItemCardapio> listarItens(String nomeRestaurante) {
        Restaurante restaurante = carregar(nomeRestaurante);
        if (restaurante == null) {
            return new ArrayList<>();
        }
        return restaurante.getItens();
    }

    // Busca por nome e pelos campos específicos que cada subclasse considera.
    public List<ItemCardapio> buscarItens(String nomeRestaurante, String query) {
        List<ItemCardapio> encontrados = new ArrayList<>();
        for (ItemCardapio item : listarItens(nomeRestaurante)) {
            if (item.buscar(query)) {
                encontrados.add(item);
            }
        }
        return encontrados;
    }

    // Grava o restaurante inteiro (cardápio, pedidos e avaliações).
    // Se já existir, os dados antigos dele são apagados e regravados.
    public void salvar(Restaurante restaurante) {
        try (Connection conn = ConexaoBanco.getConexao()) {
            conn.setAutoCommit(false);
            try {
                Integer restauranteId = buscarOuCriarRestaurante(conn, restaurante.getNome());
                limparDados(conn, restauranteId);

                Map<ItemCardapio, Integer> idsItens = new IdentityHashMap<>();
                for (ItemCardapio item : restaurante.getItens()) {
                    idsItens.put(item, inserirItem(conn, restauranteId, item));
                }
                for (Pedido pedido : restaurante.getPedidos()) {
                    inserirPedido(conn, restauranteId, pedido, idsItens);
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar restaurante", e);
        }
    }

    // Lê do banco e monta o objeto Restaurante. Retorna null se não existir.
    public Restaurante carregar(String nome) {
        try (Connection conn = ConexaoBanco.getConexao()) {
            Integer restauranteId = buscarRestauranteId(conn, nome);
            if (restauranteId == null) {
                return null;
            }
            Restaurante restaurante = new Restaurante(nome);
            Map<Integer, ItemCardapio> itensPorId = new HashMap<>();
            carregarItens(conn, restauranteId, restaurante, itensPorId);
            carregarPedidos(conn, restauranteId, restaurante, itensPorId);
            return restaurante;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao carregar restaurante", e);
        }
    }

    private Integer buscarRestauranteId(Connection conn, String nome) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM restaurante WHERE nome = ?")) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : null;
            }
        }
    }

    private Integer buscarOuCriarRestaurante(Connection conn, String nome) throws SQLException {
        Integer id = buscarRestauranteId(conn, nome);
        if (id != null) {
            return id;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO restaurante (nome) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nome);
            ps.executeUpdate();
            return lerIdGerado(ps);
        }
    }

    private void limparDados(Connection conn, Integer restauranteId) throws SQLException {
        String[] comandos = {
                "DELETE FROM avaliacao_pedido WHERE pedido_id IN (SELECT id FROM pedido WHERE restaurante_id = ?)",
                "DELETE FROM pedido_item WHERE pedido_id IN (SELECT id FROM pedido WHERE restaurante_id = ?)",
                "DELETE FROM pedido WHERE restaurante_id = ?",
                "DELETE FROM avaliacao_bebida WHERE item_id IN (SELECT id FROM item_cardapio WHERE restaurante_id = ?)",
                "DELETE FROM item_cardapio WHERE restaurante_id = ?"
        };
        for (String sql : comandos) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, restauranteId);
                ps.executeUpdate();
            }
        }
    }

    private Integer inserirItem(Connection conn, Integer restauranteId, ItemCardapio item) throws SQLException {
        String sql = "INSERT INTO item_cardapio "
                + "(restaurante_id, tipo, nome, preco, descricao, categoria, mililitros) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Integer itemId;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, restauranteId);
            ps.setString(3, item.getNome());
            ps.setDouble(4, item.getPreco());
            if (item instanceof Prato prato) {
                ps.setString(2, "PRATO");
                ps.setString(5, prato.getDescricao());
                ps.setString(6, prato.getCategoria().name());
                ps.setNull(7, Types.INTEGER);
            } else if (item instanceof Bebida bebida) {
                ps.setString(2, "BEBIDA");
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
                ps.setInt(7, bebida.getMililitros());
            } else {
                throw new IllegalArgumentException("Tipo de item não suportado: "
                        + item.getClass().getSimpleName());
            }
            ps.executeUpdate();
            itemId = lerIdGerado(ps);
        }

        if (item instanceof Bebida bebida) {
            for (Integer nota : bebida.getAvaliacoes()) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO avaliacao_bebida (item_id, nota) VALUES (?, ?)")) {
                    ps.setInt(1, itemId);
                    ps.setInt(2, nota);
                    ps.executeUpdate();
                }
            }
        }
        return itemId;
    }

    private void inserirPedido(Connection conn, Integer restauranteId, Pedido pedido,
                               Map<ItemCardapio, Integer> idsItens) throws SQLException {
        Integer pedidoId;
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO pedido (restaurante_id, cliente) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, restauranteId);
            ps.setString(2, pedido.getCliente());
            ps.executeUpdate();
            pedidoId = lerIdGerado(ps);
        }

        for (ItemCardapio item : pedido.getItens()) {
            Integer itemId = idsItens.get(item);
            if (itemId == null) {
                throw new IllegalStateException("O item '" + item.getNome() + "' do pedido não está no cardápio");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO pedido_item (pedido_id, item_id) VALUES (?, ?)")) {
                ps.setInt(1, pedidoId);
                ps.setInt(2, itemId);
                ps.executeUpdate();
            }
        }

        for (Integer nota : pedido.getAvaliacoes()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO avaliacao_pedido (pedido_id, nota) VALUES (?, ?)")) {
                ps.setInt(1, pedidoId);
                ps.setInt(2, nota);
                ps.executeUpdate();
            }
        }
    }

    private void carregarItens(Connection conn, Integer restauranteId, Restaurante restaurante,
                               Map<Integer, ItemCardapio> itensPorId) throws SQLException {
        String sql = "SELECT id, tipo, nome, preco, descricao, categoria, mililitros "
                + "FROM item_cardapio WHERE restaurante_id = ? ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, restauranteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Integer id = rs.getInt("id");
                    ItemCardapio item;
                    if ("PRATO".equals(rs.getString("tipo"))) {
                        item = new Prato(rs.getString("nome"), rs.getDouble("preco"),
                                rs.getString("descricao"), Categoria.valueOf(rs.getString("categoria")));
                    } else {
                        Bebida bebida = new Bebida(rs.getString("nome"), rs.getDouble("preco"),
                                rs.getInt("mililitros"));
                        carregarAvaliacoesBebida(conn, id, bebida);
                        item = bebida;
                    }
                    restaurante.adicionarItem(item);
                    itensPorId.put(id, item);
                }
            }
        }
    }

    private void carregarAvaliacoesBebida(Connection conn, Integer itemId, Bebida bebida) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT nota FROM avaliacao_bebida WHERE item_id = ? ORDER BY id")) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bebida.avaliar(rs.getInt("nota"));
                }
            }
        }
    }

    private void carregarPedidos(Connection conn, Integer restauranteId, Restaurante restaurante,
                                 Map<Integer, ItemCardapio> itensPorId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id, cliente FROM pedido WHERE restaurante_id = ? ORDER BY id")) {
            ps.setInt(1, restauranteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Integer pedidoId = rs.getInt("id");
                    Pedido pedido = new Pedido(rs.getString("cliente"));

                    try (PreparedStatement psItens = conn.prepareStatement(
                            "SELECT item_id FROM pedido_item WHERE pedido_id = ?")) {
                        psItens.setInt(1, pedidoId);
                        try (ResultSet rsItens = psItens.executeQuery()) {
                            while (rsItens.next()) {
                                pedido.adicionarItem(itensPorId.get(rsItens.getInt("item_id")));
                            }
                        }
                    }

                    try (PreparedStatement psNotas = conn.prepareStatement(
                            "SELECT nota FROM avaliacao_pedido WHERE pedido_id = ? ORDER BY id")) {
                        psNotas.setInt(1, pedidoId);
                        try (ResultSet rsNotas = psNotas.executeQuery()) {
                            while (rsNotas.next()) {
                                pedido.avaliar(rsNotas.getInt("nota"));
                            }
                        }
                    }

                    restaurante.getPedidos().add(pedido);
                }
            }
        }
    }

    private Integer lerIdGerado(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}