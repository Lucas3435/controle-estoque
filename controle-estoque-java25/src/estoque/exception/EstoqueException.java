package estoque.exception;

/** Base das exceções de negócio do sistema. */
public class EstoqueException extends RuntimeException {
    public EstoqueException(String mensagem) { super(mensagem); }
}
