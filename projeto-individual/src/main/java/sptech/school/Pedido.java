package sptech.school;

import sptech.school.exception.AvaliacaoInvalidaException;

import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private String cliente;
    private List<ItemCardapio> itens;
    private List<Integer> avaliacoes;

    public Pedido() {
        this.itens = new ArrayList<>();
        this.avaliacoes = new ArrayList<>();
    }

    public Pedido(String cliente) {
        this.cliente = cliente;
        this.itens = new ArrayList<>();
        this.avaliacoes = new ArrayList<>();
    }

    public void adicionarItem(ItemCardapio item) {
        itens.add(item);
    }

    public Double calcularTotal() {
        Double total = 0.0;
        for (ItemCardapio item : itens) {
            total += item.getPreco();
        }
        return total;
    }

    public void avaliar(Integer nota) {
        if (nota == null || nota < 0 || nota > 10) {
            throw new AvaliacaoInvalidaException("Nota inválida: deve estar entre 0 e 10");
        }
        avaliacoes.add(nota);
    }

    public Double calcularMedia() {
        if (avaliacoes.isEmpty()) {
            return 0.0;
        }
        Double soma = 0.0;
        for (Integer nota : avaliacoes) {
            soma += nota;
        }
        return soma / avaliacoes.size();
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public List<ItemCardapio> getItens() {
        return itens;
    }

    public void setItens(List<ItemCardapio> itens) {
        this.itens = itens;
    }

    public List<Integer> getAvaliacoes() {
        return avaliacoes;
    }

    public void setAvaliacoes(List<Integer> avaliacoes) {
        this.avaliacoes = avaliacoes;
    }
}