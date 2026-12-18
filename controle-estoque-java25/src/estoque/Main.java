package estoque;

import estoque.model.*;
import estoque.service.EstoqueService;
import estoque.ui.ConsoleUI;
import java.time.LocalDate;

/** Ponto de entrada: carrega os dados de exemplo e abre o menu no console. */
public class Main {
    public static void main(String[] args) {
        EstoqueService service = new EstoqueService();
        carregarExemplos(service);
        new ConsoleUI(service).iniciar();
    }

    /** Dados fictícios para a demonstração: 4 categorias, 6 fornecedores e 8 produtos. */
    static void carregarExemplos(EstoqueService s) {
        String[][] categorias = {{"Perfumaria", "Colônias e perfumes"}, {"Corpo e banho", "Hidratantes e sabonetes"},
                {"Rosto", "Tratamento facial"}, {"Material de apoio", "Sacolas e catálogos"}};
        for (String[] c : categorias)
            s.categorias().salvar(new Categoria(s.categorias().proximoId(), c[0], c[1]));

        String[][] fornecedores = {
            {"Distribuidora Potiguar", "20481530000106", "contato@potiguar.exemplo.com"},
            {"Nordeste Beleza Atacado", "31572641000144", "contato@nordestebeleza.exemplo.com"},
            {"Litoral Norte Distribuição", "42683752000144", "contato@litoralnorte.exemplo.com"},
            {"Cajueiro Cosméticos", "53794863000144", "contato@cajueiro.exemplo.com"},
            {"Dunas Perfumaria", "64805974000125", "contato@dunas.exemplo.com"},
            {"Seridó Embalagens", "86027196000123", "contato@serido.exemplo.com"}};
        for (String[] f : fornecedores)
            s.fornecedores().salvar(new Fornecedor(s.fornecedores().proximoId(), f[0], f[1], f[2]));

        // cosmetico(nome, preço, estoque mínimo, categoria, fornecedor, ml, dias até vencer, quantidade)
        cosmetico(s, "Kaiak Masculino Desodorante Colônia", 139.90, 4, 1, 1, 100, 400, 9);
        cosmetico(s, "Essencial Exclusivo Feminino", 299.90, 3, 1, 2, 100, 500, 4);
        cosmetico(s, "Ekos Castanha Hidratante Corporal", 79.90, 6, 2, 3, 400, 300, 5);   // já em alerta
        cosmetico(s, "Tododia Sabonete em Barra", 29.90, 10, 2, 4, 90, 500, 24);
        cosmetico(s, "Tododia Macadâmia Hidratante", 69.90, 5, 2, 5, 400, 20, 12);        // vence em 20 dias
        cosmetico(s, "Chronos Sérum Antissinais", 129.90, 3, 3, 1, 30, 200, 7);
        cosmetico(s, "Chronos Protetor Solar Facial", 89.90, 5, 3, 2, 50, -12, 6);        // vencido
        int id = s.produtos().proximoId();
        s.produtos().salvar(new MaterialApoio(id, "Sacola de presente média", 3.50, 20,
                s.categorias().buscar(4), s.fornecedores().buscar(6), "embalagem de presente"));
        s.movimentar(id, TipoMovimentacao.ENTRADA, 60);
    }

    private static void cosmetico(EstoqueService s, String nome, double preco, int minimo,
                                  int categoria, int fornecedor, int ml, int dias, int quantidade) {
        int id = s.produtos().proximoId();
        s.produtos().salvar(new ProdutoCosmetico(id, nome, preco, minimo, s.categorias().buscar(categoria),
                s.fornecedores().buscar(fornecedor), LocalDate.now().plusDays(dias), ml));
        s.movimentar(id, TipoMovimentacao.ENTRADA, quantidade);
    }
}
