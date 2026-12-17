package estoque.ui.gui;

import estoque.model.Produto;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

/** Nível do estoque numa barra fina; o traço marca o mínimo. */
class BarraNivel extends JPanel implements TableCellRenderer {
    private Produto produto;

    BarraNivel() { setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINHA)); }

    @Override public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                             boolean foco, int linha, int coluna) {
        produto = (Produto) valor;
        setBackground(sel ? Tema.SELECAO : Tema.SUPERFICIE);
        return this;
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (produto == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int qtd = produto.getQuantidade(), min = produto.getEstoqueMinimo();
        double teto = Math.max(1, Math.max(qtd, min * 3.0));
        int largura = getWidth() - 104, y = getHeight() / 2 - 3;
        g2.setColor(Tema.LINHA);
        g2.fillRoundRect(8, y, largura, 6, 6, 6);
        g2.setColor(produto.precisaRepor() ? Tema.ALERTA : Tema.ACENTO);
        g2.fillRoundRect(8, y, Math.max(6, (int) (largura * qtd / teto)), 6, 6, 6);
        g2.setColor(Tema.TEXTO1);
        g2.fillRect(8 + (int) (largura * min / teto), y - 4, 2, 14);
        g2.setFont(Tema.PEQUENO);
        g2.setColor(produto.precisaRepor() ? Tema.ALERTA : Tema.TEXTO2);
        g2.drawString(qtd + " (mín. " + min + ")", largura + 20, y + 11);
        g2.dispose();
    }
}
