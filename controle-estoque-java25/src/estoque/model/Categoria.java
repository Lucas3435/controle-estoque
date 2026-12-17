package estoque.model;

import estoque.interfaces.Identificavel;

/** Record imutável: editar significa substituir o registro pelo mesmo id. */
public record Categoria(int id, String nome, String descricao) implements Identificavel {
    @Override public int getId() { return id; }
    @Override public String getNome() { return nome; }
    @Override public String toString() { return "[" + id + "] " + nome + " - " + descricao; }
}
