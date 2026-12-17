package estoque.service;

import estoque.exception.ValidacaoException;
import estoque.model.*;
import estoque.repository.Repositorio;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/** Regras de negócio, separadas da interface. */
public class EstoqueService {
    private final Repositorio<Produto> produtos = new Repositorio<>();
    private final Repositorio<Categoria> categorias = new Repositorio<>();
    private final Repositorio<Fornecedor> fornecedores = new Repositorio<>();
    private final List<Movimentacao> historico = new ArrayList<>();

    public Repositorio<Produto> produtos() { return produtos; }
    public Repositorio<Categoria> categorias() { return categorias; }
    public Repositorio<Fornecedor> fornecedores() { return fornecedores; }
    public List<Movimentacao> historico() { return List.copyOf(historico); }

    /** Registra entrada ou saída e guarda a movimentação no histórico. */
    public void movimentar(int produtoId, TipoMovimentacao tipo, int qtd) {
        Produto p = produtos.buscar(produtoId);
        if (tipo == TipoMovimentacao.ENTRADA) p.entrada(qtd);
        else p.saida(qtd);
        historico.add(new Movimentacao(tipo, p.getId(), p.getNome(), qtd, LocalDateTime.now()));
    }

    /** Substitui o record e atualiza os produtos que apontavam para ele. */
    public void atualizarCategoria(Categoria nova) {
        categorias.buscar(nova.id());
        categorias.salvar(nova);
        produtos.listar().stream().filter(p -> p.getCategoria().id() == nova.id())
                .forEach(p -> p.setCategoria(nova));
    }

    public void atualizarFornecedor(Fornecedor novo) {
        fornecedores.buscar(novo.id());
        fornecedores.salvar(novo);
        produtos.listar().stream().filter(p -> p.getFornecedor().id() == novo.id())
                .forEach(p -> p.setFornecedor(novo));
    }

    /** Bloqueia a exclusão se algum produto usa a categoria. */
    public void removerCategoria(int id) {
        if (produtos.listar().stream().anyMatch(p -> p.getCategoria().id() == id))
            throw new ValidacaoException("Categoria em uso por algum produto.");
        categorias.remover(id);
    }

    public void removerFornecedor(int id) {
        if (produtos.listar().stream().anyMatch(p -> p.getFornecedor().id() == id))
            throw new ValidacaoException("Fornecedor em uso por algum produto.");
        fornecedores.remover(id);
    }

    /** Produtos no estoque mínimo ou abaixo dele. */
    public List<Produto> estoqueBaixo() {
        return produtos.listar().stream().filter(Produto::precisaRepor).toList();
    }

    /** Cosméticos que vencem até a data limite (inclui os já vencidos). */
    public List<Produto> vencendoEm(int dias) {
        LocalDate limite = LocalDate.now().plusDays(dias);
        return produtos.listar().stream()
                .filter(p -> p instanceof ProdutoCosmetico pp && !pp.getValidade().isAfter(limite))
                .toList();
    }

    /** Busca por parte do nome, sem diferenciar maiúsculas. */
    public List<Produto> buscarPorNome(String trecho) {
        return produtos.listar().stream()
                .filter(p -> p.getNome().toLowerCase().contains(trecho.toLowerCase())).toList();
    }

    /** Soma preço x quantidade de todos os produtos. */
    public double valorTotal() {
        return produtos.listar().stream().mapToDouble(p -> p.getPreco() * p.getQuantidade()).sum();
    }
}
