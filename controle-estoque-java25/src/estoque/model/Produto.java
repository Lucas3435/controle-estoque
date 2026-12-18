package estoque.model;

import estoque.exception.EstoqueInsuficienteException;
import estoque.exception.ValidacaoException;
import estoque.interfaces.Alertavel;
import estoque.interfaces.Identificavel;
import estoque.util.Validador;

/** Classe base selada (só cosméticos e materiais de apoio existem). A quantidade só muda por entrada() e saida(). */
public abstract sealed class Produto implements Identificavel, Alertavel
        permits ProdutoCosmetico, MaterialApoio {
    private final int id;
    private String nome;
    private double preco;
    private int quantidade;
    private int estoqueMinimo;
    private Categoria categoria;
    private Fornecedor fornecedor;

    protected Produto(int id, String nome, double preco, int estoqueMinimo,
                      Categoria categoria, Fornecedor fornecedor) {
        this.id = id;
        setNome(nome);
        setPreco(preco);
        setEstoqueMinimo(estoqueMinimo);
        setCategoria(categoria);
        setFornecedor(fornecedor);
    }

    /** Polimorfismo: cada tipo de produto se descreve e define se pode sair. */
    public abstract String detalhes();
    public abstract boolean podeSair();

    /** Soma unidades ao estoque (a quantidade precisa ser positiva). */
    public void entrada(int qtd) {
        Validador.positivo(qtd, "Quantidade");
        if (qtd > Integer.MAX_VALUE - quantidade) throw new ValidacaoException("Quantidade grande demais.");
        quantidade += qtd;
    }

    /** Retira unidades; recusa produto vencido e quantidade maior que o estoque. */
    public void saida(int qtd) {
        Validador.positivo(qtd, "Quantidade");
        if (!podeSair()) throw new ValidacaoException("Produto vencido não pode sair do estoque.");
        if (qtd > quantidade) throw new EstoqueInsuficienteException(nome, quantidade, qtd);
        quantidade -= qtd;
    }

    /** Verdadeiro quando a quantidade chegou ao estoque mínimo. */
    @Override public boolean precisaRepor() { return quantidade <= estoqueMinimo; }

    /** Texto exibido nos alertas de reposição. */
    @Override public String mensagemAlerta() {
        return "ALERTA: " + nome + " com " + quantidade + " un. (mínimo: " + estoqueMinimo + ")";
    }

    @Override public int getId() { return id; }
    @Override public String getNome() { return nome; }
    public double getPreco() { return preco; }
    public int getQuantidade() { return quantidade; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public Categoria getCategoria() { return categoria; }
    public Fornecedor getFornecedor() { return fornecedor; }

    public void setNome(String nome) { this.nome = Validador.texto(nome, "Nome"); }
    /** Preço precisa ser um número maior que zero. */
    public void setPreco(double preco) {
        if (!(preco > 0) || Double.isInfinite(preco)) throw new ValidacaoException("Preço inválido.");
        this.preco = preco;
    }
    public void setEstoqueMinimo(int minimo) {
        if (minimo < 0) throw new ValidacaoException("Estoque mínimo não pode ser negativo.");
        this.estoqueMinimo = minimo;
    }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public void setFornecedor(Fornecedor fornecedor) { this.fornecedor = fornecedor; }

    /** Uma linha curta por produto, para caber na tela do console. */
    @Override public String toString() {
        return String.format(java.util.Locale.forLanguageTag("pt-BR"), "[%d] %s | R$ %.2f | qtd: %d (mín. %d) | %s",
                id, nome, preco, quantidade, estoqueMinimo, detalhes());
    }
}
