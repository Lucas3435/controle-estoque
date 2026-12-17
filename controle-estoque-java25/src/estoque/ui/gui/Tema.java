package estoque.ui.gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import javax.swing.*;

/**
 * Tokens visuais. Neutros quentes e discretos, um acento verde (folha) e
 * terracota só para alerta. Espaços em múltiplos de 4.
 */
final class Tema {
    static final Color FUNDO = new Color(0xF6F5F2), SUPERFICIE = Color.WHITE, LATERAL = new Color(0xEDEBE6),
            LINHA = new Color(0xE2DFD8), SELECAO = new Color(0xF0EEE9),
            TEXTO1 = new Color(0x242019), TEXTO2 = new Color(0x5C564D), TEXTO3 = new Color(0x8A8479),
            ACENTO = new Color(0x2F5D3A), ACENTO_HOVER = new Color(0x264C30), ALERTA = new Color(0xB3472D);
    static final String FAMILIA = "Segoe UI";
    static final Font TEXTO = new Font(FAMILIA, Font.PLAIN, 14), FORTE = new Font(FAMILIA, Font.BOLD, 14),
            PEQUENO = new Font(FAMILIA, Font.PLAIN, 13), TITULO = new Font("Georgia", Font.PLAIN, 28),
            NUMERO = new Font("Georgia", Font.PLAIN, 28);

    private Tema() { }

    static String moeda(double v) { return String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", v); }

    static void instalar() {
        for (String k : new String[]{"Label", "TextField", "ComboBox", "Button", "OptionPane.messageFont", "OptionPane.buttonFont"})
            UIManager.put(k.contains(".") ? k : k + ".font", TEXTO);
        UIManager.put("Panel.background", FUNDO);
        UIManager.put("ComboBox.background", SUPERFICIE);
        UIManager.put("TextField.background", SUPERFICIE);
        UIManager.put("OptionPane.background", FUNDO);
        UIManager.put("Label.foreground", TEXTO1);
    }

    /** Botão de cantos 8; o primário usa o acento, os demais só um contorno discreto. */
    static JButton botao(String texto, boolean primario, Runnable acao) {
        JButton b = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sobre = getModel().isRollover();
                g2.setColor(primario ? (sobre ? ACENTO_HOVER : ACENTO) : (sobre ? SELECAO : SUPERFICIE));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                if (!primario) { g2.setColor(LINHA); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8); }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setFont(FORTE);
        b.setForeground(primario ? Color.WHITE : TEXTO1);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> acao.run());
        return b;
    }

    /** Item do menu lateral: seleção é um degrau de superfície com linha fina. */
    static JComponent itemMenu(String texto, Runnable acao, java.util.function.BooleanSupplier ativo) {
        JComponent c = new JComponent() {
            boolean sobre;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sobre = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sobre = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { acao.run(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                boolean on = ativo.getAsBoolean();
                if (on || sobre) {
                    g2.setColor(on ? SUPERFICIE : SELECAO);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                    if (on) { g2.setColor(LINHA); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8); }
                }
                g2.setFont(on ? FORTE : TEXTO);
                g2.setColor(on ? TEXTO1 : TEXTO2);
                g2.drawString(texto, 12, getHeight() / 2 + 5);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(208, 36));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return c;
    }
}
