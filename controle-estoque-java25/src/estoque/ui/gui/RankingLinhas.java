package estoque.ui.gui;

import estoque.model.Produto;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** Valor em estoque por linha, em lista ordenada com barras finas. */
class RankingLinhas extends JPanel {
    private final List<Map.Entry<String, Double>> linhas = new ArrayList<>();

    RankingLinhas() {
        setBackground(Tema.SUPERFICIE);
        setBorder(BorderFactory.createLineBorder(Tema.LINHA));
        setPreferredSize(new Dimension(340, 144));
    }

    void atualizar(List<Produto> produtos) {
        Map<String, Double> soma = new HashMap<>();
        for (Produto p : produtos) soma.merge(p.getCategoria().nome(), p.getPreco() * p.getQuantidade(), Double::sum);
        linhas.clear();
        soma.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed()).limit(4).forEach(linhas::add);
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Tema.PEQUENO);
        g2.setColor(Tema.TEXTO3);
        g2.drawString("Valor em estoque por linha", 16, 24);
        double maior = linhas.isEmpty() ? 1 : linhas.get(0).getValue();
        int y = 44;
        for (var e : linhas) {
            g2.setFont(Tema.PEQUENO);
            g2.setColor(Tema.TEXTO2);
            g2.drawString(e.getKey(), 16, y + 11);
            g2.setColor(Tema.LINHA);
            g2.fillRoundRect(136, y + 4, 92, 4, 4, 4);
            g2.setColor(Tema.ACENTO);
            g2.fillRoundRect(136, y + 4, (int) (92 * e.getValue() / maior), 4, 4, 4);
            g2.setColor(Tema.TEXTO1);
            String v = Tema.moeda(e.getValue());
            g2.drawString(v, getWidth() - 16 - g2.getFontMetrics().stringWidth(v), y + 11);
            y += 24;
        }
        g2.dispose();
    }
}
