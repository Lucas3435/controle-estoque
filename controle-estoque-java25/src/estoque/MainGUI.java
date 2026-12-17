package estoque;

import estoque.service.EstoqueService;
import estoque.ui.gui.JanelaPrincipal;
import javax.swing.SwingUtilities;

/** Ponto de entrada da versão com janelas. */
public class MainGUI {
    public static void main(String[] args) {
        EstoqueService service = new EstoqueService();
        Main.carregarExemplos(service);
        SwingUtilities.invokeLater(() -> new JanelaPrincipal(service).setVisible(true));
    }
}
