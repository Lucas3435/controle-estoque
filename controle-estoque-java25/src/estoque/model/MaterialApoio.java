package estoque.model;

import estoque.util.Validador;

/** Item sem validade usado na venda: sacolas, catálogos, amostras. */
public final class MaterialApoio extends Produto {
    private final String uso;

    public MaterialApoio(int id, String nome, double preco, int minimo,
                         Categoria c, Fornecedor f, String uso) {
        super(id, nome, preco, minimo, c, f);
        this.uso = Validador.texto(uso, "Uso");
    }

    public String getUso() { return uso; }

    @Override public String detalhes() { return "uso: " + uso; }
    @Override public boolean podeSair() { return true; }
}
