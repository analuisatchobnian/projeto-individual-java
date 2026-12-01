package sptech.school;

public class Prato extends ItemCardapio {
    private String descricao;
    private Categoria categoria;

    public Prato(String nome, Double preco, String descricao, Categoria categoria) {
        super(nome, preco);
        this.descricao = descricao;
        this.categoria = categoria;
    }

    @Override
    public Boolean buscar(String query) {
        String nomeCategoria = categoria == null ? null : categoria.name();
        return contem(getNome(), query)
                || contem(descricao, query)
                || contem(nomeCategoria, query);
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}