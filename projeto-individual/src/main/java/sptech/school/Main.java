package sptech.school;

import sptech.school.dao.RestauranteDao;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String NOME_RESTAURANTE = "Sabor da Casa";
    private static final Scanner scanner = new Scanner(System.in);
    private static final RestauranteDao dao = new RestauranteDao();

    public static void main(String[] args) {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n===== SISTEMA DE RESTAURANTE =====");
            System.out.println("1 - Cadastrar prato");
            System.out.println("2 - Cadastrar bebida");
            System.out.println("3 - Listar itens");
            System.out.println("4 - Buscar item");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());
                switch (opcao) {
                    case 1 -> cadastrarPrato();
                    case 2 -> cadastrarBebida();
                    case 3 -> listarItens();
                    case 4 -> buscarItem();
                    case 0 -> System.out.println("Programa encerrado.");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Não foi possível concluir: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Erro ao acessar o banco: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void cadastrarPrato() {
        System.out.print("Nome do prato: ");
        String nome = scanner.nextLine();
        System.out.print("Preço: ");
        Double preco = Double.parseDouble(scanner.nextLine());
        System.out.print("Descrição: ");
        String descricao = scanner.nextLine();

        System.out.println("Categorias disponíveis:");
        for (Categoria categoria : Categoria.values()) {
            System.out.println("- " + categoria);
        }
        System.out.print("Categoria: ");
        Categoria categoria = Categoria.valueOf(scanner.nextLine().trim().toUpperCase());

        Prato prato = new Prato(nome, preco, descricao, categoria);
        dao.cadastrarItem(NOME_RESTAURANTE, prato);
        System.out.println("Prato cadastrado com sucesso!");
    }

    private static void cadastrarBebida() {
        System.out.print("Nome da bebida: ");
        String nome = scanner.nextLine();
        System.out.print("Preço: ");
        Double preco = Double.parseDouble(scanner.nextLine());
        System.out.print("Volume em mililitros: ");
        Integer mililitros = Integer.parseInt(scanner.nextLine());

        Bebida bebida = new Bebida(nome, preco, mililitros);
        dao.cadastrarItem(NOME_RESTAURANTE, bebida);
        System.out.println("Bebida cadastrada com sucesso!");
    }

    private static void listarItens() {
        List<ItemCardapio> itens = dao.listarItens(NOME_RESTAURANTE);
        if (itens.isEmpty()) {
            System.out.println("Nenhum item cadastrado.");
            return;
        }
        System.out.println("\n===== CARDÁPIO =====");
        for (ItemCardapio item : itens) {
            exibirItem(item);
        }
    }

    private static void buscarItem() {
        System.out.print("Digite nome, descrição ou categoria: ");
        String query = scanner.nextLine();
        List<ItemCardapio> encontrados = dao.buscarItens(NOME_RESTAURANTE, query);
        if (encontrados.isEmpty()) {
            System.out.println("Nenhum item encontrado.");
            return;
        }
        System.out.println("\n===== RESULTADOS =====");
        for (ItemCardapio item : encontrados) {
            exibirItem(item);
        }
    }

    private static void exibirItem(ItemCardapio item) {
        System.out.println("\nNome: " + item.getNome());
        System.out.println("Preço: R$ " + item.getPreco());
        if (item instanceof Prato prato) {
            System.out.println("Descrição: " + prato.getDescricao());
            System.out.println("Categoria: " + prato.getCategoria());
        } else if (item instanceof Bebida bebida) {
            System.out.println("Volume: " + bebida.getMililitros() + " ml");
            System.out.println("Média das avaliações: " + bebida.calcularMedia());
        }
    }
}
