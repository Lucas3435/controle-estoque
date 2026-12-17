package estoque.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Registro histórico de uma entrada ou saída. */
public record Movimentacao(TipoMovimentacao tipo, int produtoId, String produto,
                           int quantidade, LocalDateTime dataHora) {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Linha do histórico: data, tipo, quantidade e produto. */
    @Override public String toString() {
        return dataHora.format(FORMATO) + " | " + tipo + " | " + quantidade + " x " + produto;
    }
}
