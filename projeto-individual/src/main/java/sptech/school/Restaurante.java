package sptech.school;

import sptech.school.exception.PedidoNaoEncontradoException;

import java.util.ArrayList;
import java.util.List;

public class Restaurante {

    private String nome;
    private List<ItemCardapio> itens;
    private List<Pedido> pedidos;

    public Restaurante() {
        this.itens = new ArrayList<>();
        this.pedidos = new ArrayList<>();
    }

    public Restaurante(String nome) {
        this.nome = nome;
        this.itens = new ArrayList<>();
        this.pedidos = new ArrayList<>();
    }

    public void adicionarItem(ItemCardapio item) {
        itens.add(item);
    }

    public List<ItemCardapio> buscarItem(String query) {
        List<ItemCardapio> encontrados = new ArrayList<>();
        for (ItemCardapio item : itens) {
            if (item.buscar(query)) {
                encontrados.add(item);
            }
        }
        return encontrados;
    }

    public List<Prato> buscarPratoPorCategoria(Categoria categoria) {
        List<Prato> pratos = new ArrayList<>();
        for (ItemCardapio item : itens) {
            if (item instanceof Prato prato && prato.getCategoria() == categoria) {
                pratos.add(prato);
            }
        }
        return pratos;
    }

    public Integer getQuantidadeBebidas() {
        Integer quantidade = 0;
        for (ItemCardapio item : itens) {
            if (item instanceof Bebida) {
                quantidade++;
            }
        }
        return quantidade;
    }

    public void criarPedido(String cliente) {
        pedidos.add(new Pedido(cliente));
    }

    public void adicionarItemNoPedido(ItemCardapio item, String cliente) {
        for (Pedido pedido : pedidos) {
            if (cliente != null && cliente.equals(pedido.getCliente())) {
                pedido.adicionarItem(item);
                return;
            }
        }
        throw new PedidoNaoEncontradoException("Pedido não encontrado para o cliente: " + cliente);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<ItemCardapio> getItens() {
        return itens;
    }

    public void setItens(List<ItemCardapio> itens) {
        this.itens = itens;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public void setPedidos(List<Pedido> pedidos) {
        this.pedidos = pedidos;
    }
}