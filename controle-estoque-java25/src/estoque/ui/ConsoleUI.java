package estoque.ui;

import estoque.exception.EstoqueException;
import estoque.model.*;
import estoque.service.EstoqueService;
import estoque.util.Validador;
import java.util.List;

public class ConsoleUI {
    private final EstoqueService service;
    private final Entrada in = new Entrada();

    public ConsoleUI(EstoqueService service) { this.service = service; }

    /** Laço do menu principal; erros de negócio viram mensagem na tela. */
    public void iniciar() {
        int opcao;
        do {
            System.out.println("\n=== CONTROLE DE ESTOQUE === (alertas: " + service.estoqueBaixo().size() + ")");
            System.out.println("1-Produtos  2-Categorias  3-Fornecedores  4-Entrada  5-Saída  6-Relatórios  0-Sair");
            opcao = in.inteiro("Opção");
            try {
                switch (opcao) {
                    case 1 -> menuProdutos();
                    case 2 -> menuCategorias();
                    case 3 -> menuFornecedores();
                    case 4 -> movimentar(TipoMovimentacao.ENTRADA);
                    case 5 -> movimentar(TipoMovimentacao.SAIDA);
                    case 6 -> relatorios();
                    case 0 -> System.out.println("Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (EstoqueException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private int crud() {
        System.out.println("1-Cadastrar  2-Editar  3-Excluir  4-Consultar  0-Voltar");
        return in.inteiro("Opção");
    }

    private void menuProdutos() {
        switch (crud()) {
            case 1 -> cadastrarProduto();
            case 2 -> {
                Produto p = service.produtos().buscar(in.inteiro("Id"));
                String nome = Validador.texto(in.texto("Novo nome"), "Nome");
                double preco = in.decimal("Novo preço");
                int minimo = in.inteiro("Novo estoque mínimo");
                Categoria c = escolherCategoria();
                Fornecedor f = escolherFornecedor();
                // valida os números antes de alterar qualquer campo
                new MaterialApoio(0, nome, preco, minimo, c, f, "-");
                p.setNome(nome);
                p.setPreco(preco);
                p.setEstoqueMinimo(minimo);
                p.setCategoria(c);
                p.setFornecedor(f);
                System.out.println("Atualizado.");
            }
            case 3 -> {
                service.produtos().remover(in.inteiro("Id"));
                System.out.println("Excluído.");
            }
            case 4 -> mostrar(service.buscarPorNome(in.texto("Nome ou parte (Enter = todos)")));
            default -> { }
        }
    }

    /** Pergunta o tipo e cria um cosmético ou um material de apoio. */
    private void cadastrarProduto() {
        int tipo = in.inteiro("Tipo (1-Cosmético, 2-Material de apoio)");
        if (tipo != 1 && tipo != 2) { System.out.println("Tipo inválido."); return; }
        Categoria c = escolherCategoria();
        Fornecedor f = escolherFornecedor();
        String nome = in.texto("Nome");
        double preco = in.decimal("Preço");
        int minimo = in.inteiro("Estoque mínimo");
        int id = service.produtos().proximoId();
        Produto p = tipo == 1
                ? new ProdutoCosmetico(id, nome, preco, minimo, c, f,
                        Validador.data(in.texto("Validade (dd/mm/aaaa)")), in.inteiro("Volume (ml)"))
                : new MaterialApoio(id, nome, preco, minimo, c, f, in.texto("Uso (ex.: embalagem)"));
        service.produtos().salvar(p);
        System.out.println("Cadastrado com id " + id + ". Registre uma entrada para adicionar unidades.");
    }

    private Categoria escolherCategoria() {
        mostrar(service.categorias().listar());
        return service.categorias().buscar(in.inteiro("Id da categoria"));
    }

    private Fornecedor escolherFornecedor() {
        mostrar(service.fornecedores().listar());
        return service.fornecedores().buscar(in.inteiro("Id do fornecedor"));
    }

    private void menuCategorias() {
        switch (crud()) {
            case 1 -> {
                Categoria c = lerCategoria(service.categorias().proximoId());
                service.categorias().salvar(c);
                System.out.println("Cadastrada: " + c);
            }
            case 2 -> service.atualizarCategoria(lerCategoria(in.inteiro("Id")));
            case 3 -> service.removerCategoria(in.inteiro("Id"));
            case 4 -> mostrar(service.categorias().listar());
            default -> { }
        }
    }

    private Categoria lerCategoria(int id) {
        return new Categoria(id, Validador.texto(in.texto("Nome"), "Nome"), in.texto("Descrição"));
    }

    private void menuFornecedores() {
        switch (crud()) {
            case 1 -> {
                Fornecedor f = lerFornecedor(service.fornecedores().proximoId());
                service.fornecedores().salvar(f);
                System.out.println("Cadastrado: " + f);
            }
            case 2 -> service.atualizarFornecedor(lerFornecedor(in.inteiro("Id")));
            case 3 -> service.removerFornecedor(in.inteiro("Id"));
            case 4 -> mostrar(service.fornecedores().listar());
            default -> { }
        }
    }

    private Fornecedor lerFornecedor(int id) {
        return new Fornecedor(id, Validador.texto(in.texto("Nome"), "Nome"),
                Validador.cnpj(in.texto("CNPJ")), Validador.email(in.texto("E-mail")));
    }

    /** Registra entrada/saída e mostra o alerta se o estoque ficou baixo. */
    private void movimentar(TipoMovimentacao tipo) {
        mostrar(service.produtos().listar());
        int id = in.inteiro("Id do produto");
        service.movimentar(id, tipo, in.inteiro("Quantidade"));
        System.out.println("Movimentação registrada.");
        Produto p = service.produtos().buscar(id);
        if (p.precisaRepor()) System.out.println(p.mensagemAlerta());
    }

    /** Relatórios de estoque baixo, vencimentos, histórico e valor total. */
    private void relatorios() {
        System.out.println("1-Estoque baixo  2-Vencidos/vencendo (30 dias)  3-Histórico  4-Valor total");
        switch (in.inteiro("Opção")) {
            case 1 -> mostrar(service.estoqueBaixo().stream().map(Produto::mensagemAlerta).toList());
            case 2 -> mostrar(service.vencendoEm(30));
            case 3 -> mostrar(service.historico());
            case 4 -> System.out.printf(java.util.Locale.forLanguageTag("pt-BR"), "Valor em estoque: R$ %.2f%n", service.valorTotal());
            default -> System.out.println("Opção inválida.");
        }
    }

    private void mostrar(List<?> itens) {
        if (itens.isEmpty()) System.out.println("Nada a exibir.");
        else itens.forEach(System.out::println);
    }
}
