package estoque.exception;

public class EstoqueInsuficienteException extends EstoqueException {
    public EstoqueInsuficienteException(String produto, int disponivel, int pedido) {
        super("Estoque insuficiente de " + produto + ": disponível " + disponivel + ", pedido " + pedido + ".");
    }
}
