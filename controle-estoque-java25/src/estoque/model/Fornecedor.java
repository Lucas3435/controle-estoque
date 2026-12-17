package estoque.model;

import estoque.interfaces.Identificavel;

public record Fornecedor(int id, String nome, String cnpj, String email) implements Identificavel {
    @Override public int getId() { return id; }
    @Override public String getNome() { return nome; }
    @Override public String toString() { return "[" + id + "] " + nome + " | CNPJ " + cnpj + " | " + email; }
}
