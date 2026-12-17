package estoque.repository;

import estoque.exception.EntidadeNaoEncontradaException;
import estoque.interfaces.Identificavel;
import java.util.*;

/** CRUD genérico em memória, usando um Map de id para objeto. */
public class Repositorio<T extends Identificavel> {
    private final Map<Integer, T> itens = new LinkedHashMap<>();
    private int ultimoId = 0;

    /** Gera o próximo id sequencial. */
    public int proximoId() { return ++ultimoId; }
    public void salvar(T item) { itens.put(item.getId(), item); }

    /** Devolve o item ou lança EntidadeNaoEncontradaException. */
    public T buscar(int id) {
        T item = itens.get(id);
        if (item == null) throw new EntidadeNaoEncontradaException(id);
        return item;
    }

    /** Remove o item (falha se o id não existir). */
    public void remover(int id) {
        buscar(id);
        itens.remove(id);
    }

    /** Cópia da lista, para ninguém alterar o mapa por fora. */
    public List<T> listar() { return new ArrayList<>(itens.values()); }
}
