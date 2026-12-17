package estoque.interfaces;

/** Comportamento de quem pode gerar alerta de estoque. */
public interface Alertavel {
    boolean precisaRepor();
    String mensagemAlerta();
}
