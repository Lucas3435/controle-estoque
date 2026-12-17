package estoque.exception;

public class EntidadeNaoEncontradaException extends EstoqueException {
    public EntidadeNaoEncontradaException(int id) { super("Nenhum registro com id " + id + "."); }
}
