package sptech.school;

import sptech.school.exception.AvaliacaoInvalidaException;

import java.util.ArrayList;
import java.util.List;

public class Bebida extends ItemCardapio {

    private Integer mililitros;
    private List<Integer> avaliacoes;

    public Bebida(String nome, Double preco, Integer mililitros) {
        super(nome, preco);
        this.mililitros = mililitros;
        this.avaliacoes = new ArrayList<>();
    }

    @Override
    public Boolean buscar(String query) {
        return contem(getNome(), query);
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

    public Integer getMililitros() {
        return mililitros;
    }

    public void setMililitros(Integer mililitros) {
        this.mililitros = mililitros;
    }

    public List<Integer> getAvaliacoes() {
        return avaliacoes;
    }

    public void setAvaliacoes(List<Integer> avaliacoes) {
        this.avaliacoes = avaliacoes;
    }
}