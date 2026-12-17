package estoque.ui.gui;

import estoque.exception.EstoqueException;
import estoque.exception.ValidacaoException;
import estoque.model.*;
import estoque.service.EstoqueService;
import estoque.util.Validador;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

/** Janela principal: só cuida da tela; as regras ficam em EstoqueService. */
public class JanelaPrincipal extends JFrame {
    private final EstoqueService service;
    private final CardLayout paginas = new CardLayout();
    private final JPanel conteudo = new JPanel(paginas);
    private String atual = "Produtos";
    private final JPanel menu = new JPanel();
    private final JTextField busca = new JTextField(16);
    private final JComboBox<String> filtro = new JComboBox<>(new String[]{"Todos", "Estoque baixo", "Vencem em 30 dias"});
    private final JLabel valor = new JLabel(), repor = new JLabel(), vencem = new JLabel();
    private final RankingLinhas ranking = new RankingLinhas();
    private final DefaultTableModel produtos = modelo("Id", "Produto", "Linha", "Preço", "Nível", "Detalhes");
    private final DefaultTableModel categorias = modelo("Id", "Nome", "Descrição");
    private final DefaultTableModel fornecedores = modelo("Id", "Nome", "CNPJ", "E-mail");
    private final DefaultTableModel historico = modelo("Movimentação");

    static { Tema.instalar(); }

    public JanelaPrincipal(EstoqueService service) {
        super("Controle de estoque");
        this.service = service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tema.FUNDO);

        JTable tp = tabela(produtos, 0, 3);
        tp.getColumnModel().getColumn(4).setCellRenderer(new BarraNivel());
        int[] largura = {48, 256, 140, 104, 190, 238};
        for (int i = 0; i < largura.length; i++) tp.getColumnModel().getColumn(i).setPreferredWidth(largura[i]);
        JTable tc = tabela(categorias, 0, -1), tf = tabela(fornecedores, 0, -1);

        busca.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.LINHA),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        busca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { atualizar(); }
            public void removeUpdate(DocumentEvent e) { atualizar(); }
            public void changedUpdate(DocumentEvent e) { atualizar(); }
        });
        filtro.addActionListener(e -> atualizar());

        JPanel resumo = new JPanel(new BorderLayout());
        resumo.setOpaque(false);
        JPanel numeros = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        numeros.setOpaque(false);
        numeros.add(numero("Valor em estoque", valor));
        numeros.add(Box.createHorizontalStrut(40));
        numeros.add(numero("Itens para repor", repor));
        numeros.add(Box.createHorizontalStrut(40));
        numeros.add(numero("Vencem em 30 dias", vencem));
        resumo.add(numeros, BorderLayout.WEST);
        resumo.add(ranking, BorderLayout.EAST);

        conteudo.add(pagina("Produtos", resumo, tp,
                barra(rotulo("Buscar"), busca, filtro),
                barra(Tema.botao("Registrar saída", false, () -> movimentar(tp, TipoMovimentacao.SAIDA)),
                        Tema.botao("Novo produto", false, this::novoProduto),
                        Tema.botao("Editar", false, () -> comId(tp, this::editarProduto)),
                        Tema.botao("Excluir", false, () -> excluir(tp, id -> service.produtos().remover(id))),
                        Tema.botao("Registrar entrada", true, () -> movimentar(tp, TipoMovimentacao.ENTRADA)))), "Produtos");
        conteudo.add(pagina("Categorias", null, tc, null, barra(
                Tema.botao("Editar", false, () -> comId(tc, this::categoria)),
                Tema.botao("Excluir", false, () -> excluir(tc, service::removerCategoria)),
                Tema.botao("Nova categoria", true, () -> categoria(0)))), "Categorias");
        conteudo.add(pagina("Fornecedores", null, tf, null, barra(
                Tema.botao("Editar", false, () -> comId(tf, this::fornecedor)),
                Tema.botao("Excluir", false, () -> excluir(tf, service::removerFornecedor)),
                Tema.botao("Novo fornecedor", true, () -> fornecedor(0)))), "Fornecedores");
        conteudo.add(pagina("Histórico", null, tabela(historico, -1, -1), null, null), "Histórico");

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.LATERAL);
        menu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.LINHA),
                BorderFactory.createEmptyBorder(24, 16, 16, 16)));
        JLabel marca = new JLabel("Estoque");
        marca.setFont(new Font("Georgia", Font.PLAIN, 24));
        JLabel sub = new JLabel("Produtos Natura");
        sub.setFont(Tema.PEQUENO);
        sub.setForeground(Tema.TEXTO3);
        menu.add(marca);
        menu.add(sub);
        menu.add(Box.createVerticalStrut(32));
        for (String nome : new String[]{"Produtos", "Categorias", "Fornecedores", "Histórico"}) {
            menu.add(Tema.itemMenu(nome, () -> { atual = nome; paginas.show(conteudo, nome); menu.repaint(); },
                    () -> atual.equals(nome)));
            menu.add(Box.createVerticalStrut(4));
        }
        menu.setPreferredSize(new Dimension(240, 0));

        add(menu, BorderLayout.WEST);
        add(conteudo);
        atualizar();
    }

    private void atualizar() {
        List<Produto> lista = new ArrayList<>(service.buscarPorNome(busca.getText().trim()));
        if (filtro.getSelectedIndex() == 1) lista.retainAll(service.estoqueBaixo());
        if (filtro.getSelectedIndex() == 2) lista.retainAll(service.vencendoEm(30));
        produtos.setRowCount(0);
        for (Produto p : lista)
            produtos.addRow(new Object[]{p.getId(), p.getNome(), p.getCategoria().nome(), Tema.moeda(p.getPreco()), p, p.detalhes()});
        categorias.setRowCount(0);
        service.categorias().listar().forEach(c -> categorias.addRow(new Object[]{c.id(), c.nome(), c.descricao()}));
        fornecedores.setRowCount(0);
        service.fornecedores().listar().forEach(f -> fornecedores.addRow(new Object[]{f.id(), f.nome(), f.cnpj(), f.email()}));
        historico.setRowCount(0);
        service.historico().reversed().forEach(m -> historico.addRow(new Object[]{m.toString()}));
        valor.setText(Tema.moeda(service.valorTotal()));
        int baixos = service.estoqueBaixo().size();
        repor.setText(String.valueOf(baixos));
        repor.setForeground(baixos > 0 ? Tema.ALERTA : Tema.TEXTO1);
        vencem.setText(String.valueOf(service.vencendoEm(30).size()));
        ranking.atualizar(service.produtos().listar());
    }

    // ---------- ações ----------

    private void movimentar(JTable t, TipoMovimentacao tipo) {
        comId(t, id -> {
            JTextField qtd = new JTextField();
            formulario(tipo == TipoMovimentacao.ENTRADA ? "Registrar entrada" : "Registrar saída", () -> {
                service.movimentar(id, tipo, inteiro(qtd, "Quantidade"));
                Produto p = service.produtos().buscar(id);
                if (p.precisaRepor())
                    JOptionPane.showMessageDialog(this, p.mensagemAlerta(), "Repor estoque", JOptionPane.WARNING_MESSAGE);
            }, painel(linha("Quantidade", qtd)));
        });
    }

    private void novoProduto() {
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Cosmético", "Material de apoio"});
        JTextField nome = new JTextField(), preco = new JTextField(), minimo = new JTextField(),
                validade = new JTextField(), volume = new JTextField(), uso = new JTextField();
        JComboBox<Categoria> cat = new JComboBox<>(service.categorias().listar().toArray(new Categoria[0]));
        JComboBox<Fornecedor> forn = new JComboBox<>(service.fornecedores().listar().toArray(new Fornecedor[0]));
        JPanel lv = linha("Validade (dd/mm/aaaa)", validade), lvol = linha("Volume (ml)", volume), luso = linha("Uso", uso);
        luso.setVisible(false);
        tipo.addActionListener(e -> {
            boolean cosmetico = tipo.getSelectedIndex() == 0;
            lv.setVisible(cosmetico);
            lvol.setVisible(cosmetico);
            luso.setVisible(!cosmetico);
            SwingUtilities.getWindowAncestor(tipo).pack();
        });
        formulario("Novo produto", () -> {
            Categoria c = escolhido(cat, "categoria");
            Fornecedor f = escolhido(forn, "fornecedor");
            double p = decimal(preco);
            int min = inteiro(minimo, "Estoque mínimo");
            int id = service.produtos().proximoId();
            service.produtos().salvar(tipo.getSelectedIndex() == 0
                    ? new ProdutoCosmetico(id, nome.getText(), p, min, c, f, Validador.data(validade.getText()), inteiro(volume, "Volume"))
                    : new MaterialApoio(id, nome.getText(), p, min, c, f, uso.getText()));
        }, painel(linha("Tipo", tipo), linha("Nome", nome), linha("Preço", preco), linha("Estoque mínimo", minimo),
                linha("Linha", cat), linha("Fornecedor", forn), lv, lvol, luso));
    }

    private void editarProduto(int id) {
        Produto p = service.produtos().buscar(id);
        JTextField nome = new JTextField(p.getNome()), preco = new JTextField(String.valueOf(p.getPreco())),
                minimo = new JTextField(String.valueOf(p.getEstoqueMinimo()));
        JComboBox<Categoria> cat = new JComboBox<>(service.categorias().listar().toArray(new Categoria[0]));
        JComboBox<Fornecedor> forn = new JComboBox<>(service.fornecedores().listar().toArray(new Fornecedor[0]));
        cat.setSelectedItem(p.getCategoria());
        forn.setSelectedItem(p.getFornecedor());
        formulario("Editar produto", () -> {
            String n = Validador.texto(nome.getText(), "Nome");
            double valorNovo = decimal(preco);
            int min = inteiro(minimo, "Estoque mínimo");
            Categoria c = escolhido(cat, "categoria");
            Fornecedor f = escolhido(forn, "fornecedor");
            new MaterialApoio(0, n, valorNovo, min, c, f, "-"); // valida tudo antes de alterar
            p.setNome(n);
            p.setPreco(valorNovo);
            p.setEstoqueMinimo(min);
            p.setCategoria(c);
            p.setFornecedor(f);
        }, painel(linha("Nome", nome), linha("Preço", preco), linha("Estoque mínimo", minimo),
                linha("Linha", cat), linha("Fornecedor", forn)));
    }

    /** id 0 significa cadastro novo. */
    private void categoria(int id) {
        Categoria atualC = id == 0 ? null : service.categorias().buscar(id);
        JTextField nome = new JTextField(atualC == null ? "" : atualC.nome());
        JTextField descricao = new JTextField(atualC == null ? "" : atualC.descricao());
        formulario(id == 0 ? "Nova categoria" : "Editar categoria", () -> {
            String n = Validador.texto(nome.getText(), "Nome");
            if (id == 0) service.categorias().salvar(new Categoria(service.categorias().proximoId(), n, descricao.getText()));
            else service.atualizarCategoria(new Categoria(id, n, descricao.getText()));
        }, painel(linha("Nome", nome), linha("Descrição", descricao)));
    }

    private void fornecedor(int id) {
        Fornecedor atualF = id == 0 ? null : service.fornecedores().buscar(id);
        JTextField nome = new JTextField(atualF == null ? "" : atualF.nome()),
                cnpj = new JTextField(atualF == null ? "" : atualF.cnpj()),
                email = new JTextField(atualF == null ? "" : atualF.email());
        formulario(id == 0 ? "Novo fornecedor" : "Editar fornecedor", () -> {
            String n = Validador.texto(nome.getText(), "Nome");
            String c = Validador.cnpj(cnpj.getText());
            String e = Validador.email(email.getText());
            if (id == 0) service.fornecedores().salvar(new Fornecedor(service.fornecedores().proximoId(), n, c, e));
            else service.atualizarFornecedor(new Fornecedor(id, n, c, e));
        }, painel(linha("Nome", nome), linha("CNPJ", cnpj), linha("E-mail", email)));
    }

    // ---------- apoio ----------

    /** Repete o formulário até salvar com sucesso ou cancelar; os campos guardam o que foi digitado. */
    private void formulario(String titulo, Runnable salvar, JComponent corpo) {
        while (JOptionPane.showConfirmDialog(this, corpo, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                salvar.run();
                atualizar();
                return;
            } catch (EstoqueException e) {
                erro(e.getMessage());
            }
        }
    }

    private void comId(JTable t, Consumer<Integer> acao) {
        if (t.getSelectedRow() < 0) erro("Selecione uma linha da tabela primeiro.");
        else acao.accept((Integer) t.getValueAt(t.getSelectedRow(), 0));
    }

    private void excluir(JTable t, Consumer<Integer> remover) {
        comId(t, id -> {
            if (JOptionPane.showConfirmDialog(this, "Excluir o registro " + id + "?", "Excluir",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                remover.accept(id);
                atualizar();
            } catch (EstoqueException e) {
                erro(e.getMessage());
            }
        });
    }

    private void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Não foi possível concluir", JOptionPane.ERROR_MESSAGE);
    }

    private static <T> T escolhido(JComboBox<T> caixa, String nome) {
        T item = caixa.getItemAt(caixa.getSelectedIndex());
        if (item == null) throw new ValidacaoException("Cadastre um registro de " + nome + " antes.");
        return item;
    }

    private static int inteiro(JTextField campo, String nome) {
        try { return Integer.parseInt(campo.getText().trim()); }
        catch (NumberFormatException _) { throw new ValidacaoException(nome + ": digite um número inteiro."); }
    }

    private static double decimal(JTextField campo) {
        try { return Double.parseDouble(campo.getText().trim().replace(',', '.')); }
        catch (NumberFormatException _) { throw new ValidacaoException("Preço: digite um número, ex.: 9,90."); }
    }

    // ---------- montagem visual ----------

    private static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.PEQUENO);
        l.setForeground(Tema.TEXTO2);
        return l;
    }

    private static JPanel numero(String rotulo, JLabel valor) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel r = new JLabel(rotulo);
        r.setFont(Tema.PEQUENO);
        r.setForeground(Tema.TEXTO3);
        valor.setFont(Tema.NUMERO);
        valor.setForeground(Tema.TEXTO1);
        p.add(r);
        p.add(Box.createVerticalStrut(8));
        p.add(valor);
        return p;
    }

    private static JPanel linha(String rotulo, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(rotulo);
        l.setFont(Tema.PEQUENO);
        l.setForeground(Tema.TEXTO2);
        if (campo instanceof JTextField) campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.LINHA), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        p.add(l, BorderLayout.NORTH);
        p.add(campo);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return p;
    }

    private static JPanel painel(JPanel... linhas) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(null);
        for (JPanel l : linhas) {
            p.add(l);
            p.add(Box.createVerticalStrut(12));
        }
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        return p;
    }

    private static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int l, int c) { return false; }
        };
    }

    /** colunaId fica discreta; colunaDireita alinha números à direita (-1 = nenhuma). */
    private static JTable tabela(DefaultTableModel modelo, int colunaId, int colunaDireita) {
        JTable t = new JTable(modelo);
        t.setFont(Tema.TEXTO);
        t.setRowHeight(48);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setBackground(Tema.SUPERFICIE);
        DefaultTableCellRenderer celula = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean f, int l, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, l, c);
                setBackground(sel ? Tema.SELECAO : Tema.SUPERFICIE);
                setForeground(c == colunaId ? Tema.TEXTO3 : Tema.TEXTO1);
                setHorizontalAlignment(c == colunaDireita ? RIGHT : LEFT);
                setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINHA),
                        BorderFactory.createEmptyBorder(0, 8, 0, 8)));
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, celula);
        t.setDefaultRenderer(Integer.class, celula);
        JTableHeader cab = t.getTableHeader();
        cab.setReorderingAllowed(false);
        cab.setPreferredSize(new Dimension(0, 36));
        cab.setDefaultRenderer((tb, v, s, f, l, c) -> {
            JLabel r = new JLabel(String.valueOf(v));
            r.setFont(Tema.PEQUENO);
            r.setForeground(Tema.TEXTO3);
            r.setOpaque(true);
            r.setBackground(Tema.SUPERFICIE);
            r.setHorizontalAlignment(c == colunaDireita ? SwingConstants.RIGHT : SwingConstants.LEFT);
            r.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINHA),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)));
            return r;
        });
        return t;
    }

    private static JPanel barra(JComponent... itens) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, -8));
        p.setOpaque(false);
        for (JComponent c : itens) p.add(c);
        return p;
    }

    private static JPanel pagina(String titulo, JComponent resumo, JTable t, JPanel esquerda, JPanel direita) {
        JPanel p = new JPanel(new BorderLayout(0, 24));
        p.setBackground(Tema.FUNDO);
        p.setBorder(BorderFactory.createEmptyBorder(32, 32, 24, 32));
        JLabel h = new JLabel(titulo);
        h.setFont(Tema.TITULO);
        JPanel topo = new JPanel(new BorderLayout(0, 24));
        topo.setOpaque(false);
        JPanel linhaTitulo = new JPanel(new BorderLayout());
        linhaTitulo.setOpaque(false);
        linhaTitulo.add(h, BorderLayout.WEST);
        if (direita != null) linhaTitulo.add(direita, BorderLayout.EAST);
        topo.add(linhaTitulo, BorderLayout.NORTH);
        if (resumo != null) topo.add(resumo);
        JPanel corpo = new JPanel(new BorderLayout(0, 12));
        corpo.setOpaque(false);
        JScrollPane rolagem = new JScrollPane(t);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.LINHA));
        rolagem.getViewport().setBackground(Tema.SUPERFICIE);
        if (esquerda != null) corpo.add(esquerda, BorderLayout.NORTH);
        corpo.add(rolagem);
        p.add(topo, BorderLayout.NORTH);
        p.add(corpo);
        return p;
    }
}
