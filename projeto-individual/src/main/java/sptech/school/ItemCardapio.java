package sptech.school;

public abstract class ItemCardapio {
    private String nome;
    private Double preco;

    public ItemCardapio(String nome, Double preco) {
        this.nome = nome;
        this.preco = preco;
    }

    public abstract Boolean buscar(String query);

    protected Boolean contem(String texto, String query) {
        if (texto == null || query == null) {
            return false;
        }
        return texto.toLowerCase().contains(query.toLowerCase());
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Double getPreco() {
        return preco;
    }

    public void setPreco(Double preco) {
        this.preco = preco;
    }
}