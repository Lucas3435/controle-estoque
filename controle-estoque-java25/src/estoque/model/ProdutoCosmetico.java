package estoque.model;

import estoque.exception.ValidacaoException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Cosmético com volume e prazo de validade (perfumes, hidratantes, sabonetes). */
public final class ProdutoCosmetico extends Produto {
    private final LocalDate validade;
    private final int volumeMl;

    public ProdutoCosmetico(int id, String nome, double preco, int minimo,
                            Categoria c, Fornecedor f, LocalDate validade, int volumeMl) {
        super(id, nome, preco, minimo, c, f);
        if (validade == null) throw new ValidacaoException("Validade é obrigatória.");
        if (volumeMl <= 0) throw new ValidacaoException("Volume deve ser maior que zero.");
        this.validade = validade;
        this.volumeMl = volumeMl;
    }

    public LocalDate getValidade() { return validade; }
    public int getVolumeMl() { return volumeMl; }

    @Override public String detalhes() {
        return volumeMl + " ml | validade " + validade.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + (podeSair() ? "" : " (VENCIDO)");
    }

    /** Produto vencido não pode ser vendido. */
    @Override public boolean podeSair() { return !validade.isBefore(LocalDate.now()); }
}
