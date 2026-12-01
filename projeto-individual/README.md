Case: Delivery 🍔

Sistema de gestão de um restaurante com delivery, em Java, com os dados guardados em um banco de dados (H2).

Orientações gerais
Utilize apenas tipos wrapper (Integer, Double, Boolean...).
Respeite os nomes e a ordem dos argumentos definidos.
As classes seguem as regras de encapsulamento (atributos private + getters e setters).
Cada classe tem um construtor vazio para os testes unitários.
Situações inválidas são comunicadas através de exceptions.

Parte 1 - ItemCardapio e Restaurante 🍕
Enum Categoria

LANCHE, PIZZA, JAPONESA, SAUDAVEL, DOCE

Classe ItemCardapio (abstrata)

Atributos: String nome, Double preco
Construtor: ItemCardapio(String nome, Double preco)

Boolean buscar(String query) — método abstrato.
Classe Prato (herda de ItemCardapio)

Atributos: String descricao, Categoria categoria
Construtor: Prato(String nome, Double preco, String descricao, Categoria categoria)

Boolean buscar(String query) — retorna true se a query estiver contida no nome, descrição ou categoria. Não diferencia maiúsculas de minúsculas.
Classe Bebida (herda de ItemCardapio)

Atributos: Integer mililitros, List<Integer> avaliacoes
Construtor: Bebida(String nome, Double preco, Integer mililitros)

Boolean buscar(String query) — retorna true se a query estiver contida no nome. Não diferencia maiúsculas de minúsculas.
Classe Restaurante

Atributos: String nome, List<ItemCardapio> itens, List<Pedido> pedidos
Construtor: Restaurante(String nome) — inicializa o nome e as listas vazias.

void adicionarItem(ItemCardapio item)
List<ItemCardapio> buscarItem(String query)
List<Prato> buscarPratoPorCategoria(Categoria categoria)
Integer getQuantidadeBebidas()

Parte 2 - Pedido e Avaliações 🛵
Exceptions (pacote school.sptech.exceptions)
Exception	Tipo
AvaliacaoInvalidaException	unchecked
PedidoNaoEncontradoException	unchecked
Classe Bebida (atualizada)
void avaliar(Integer nota) — a nota deve estar entre 0 e 10. Se for null ou fora do intervalo, lança AvaliacaoInvalidaException (e a nota não é adicionada).
Double calcularMedia() — média das avaliações. Sem avaliações, retorna 0.0.
Classe Pedido

Atributos: String cliente, List<ItemCardapio> itens, List<Integer> avaliacoes
Construtor: Pedido(String cliente) — inicializa o cliente e as listas vazias.

void adicionarItem(ItemCardapio item)
Double calcularTotal() — soma dos preços dos itens.
void avaliar(Integer nota) — mesma regra de validação de Bebida.
Double calcularMedia() — média das avaliações. Sem avaliações, retorna 0.0.
Classe Restaurante (atualizada)
void criarPedido(String cliente) — cria um Pedido e adiciona à lista de pedidos.
void adicionarItemNoPedido(ItemCardapio item, String cliente) — procura o pedido pelo cliente e adiciona o item. Se não encontrar, lança PedidoNaoEncontradoException.

Os métodos avaliarBebida e avaliarPedido (e a ItemNaoEncontradoException, usada só por eles) não estão no diagrama de classes, por isso não foram implementados.

Banco de dados 🗄️

Os dados são guardados em um banco H2 em arquivo (não precisa instalar nada). O arquivo delivery-db.mv.db é criado na raiz do projeto na primeira execução.

A classe RestauranteDao faz a ponte entre os objetos e o banco:

salvar(Restaurante restaurante) — grava o restaurante, o cardápio, os pedidos e todas as avaliações.
carregar(String nome) — lê do banco e devolve o objeto Restaurante montado (ou null se não existir).
Tabelas
Tabela	Colunas
restaurante	id, nome
item_cardapio	id, restaurante_id, tipo (PRATO/BEBIDA), nome, preco, descricao, categoria, mililitros
avaliacao_bebida	id, item_id, nota
pedido	id, restaurante_id, cliente
pedido_item	pedido_id, item_id
avaliacao_pedido	id, pedido_id, nota

Prato e Bebida ficam na mesma tabela (item_cardapio); a coluna tipo indica qual é qual, e as colunas que não se aplicam ficam vazias.

## Executar a interface CLI

Execute a classe `sptech.school.Main`. O menu permite cadastrar pratos e bebidas, listar o cardápio e buscar itens. Os cadastros são gravados no banco H2 em arquivo (`delivery-db.mv.db`).

O script SQL de criação das tabelas está em `src/main/resources/schema.sql`.
