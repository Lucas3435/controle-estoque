package estoque;

import estoque.model.*;
import estoque.service.EstoqueService;
import estoque.ui.ConsoleUI;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        EstoqueService service = new EstoqueService();
        carregarExemplos(service);
        new ConsoleUI(service).iniciar();
    }

    /** Dados fictícios (produtos Natura, 10 distribuidoras) para facilitar a apresentação. */
    static void carregarExemplos(EstoqueService s) {
        String[][] linhas = {{"Perfumaria", "Colônias e perfumes"}, {"Corpo e banho", "Hidratantes e sabonetes"},
                {"Rosto", "Tratamento facial"}, {"Cabelos", "Shampoos e tratamentos"}, {"Maquiagem", "Rosto, olhos e lábios"},
                {"Presentes", "Kits para presentear"}, {"Material de apoio", "Sacolas, catálogos e amostras"}};
        for (String[] l : linhas) s.categorias().salvar(new Categoria(s.categorias().proximoId(), l[0], l[1]));

        String[][] distribuidoras = {
            {"Distribuidora Potiguar de Cosméticos", "20481530000106", "contato@potiguar.exemplo.com"},
            {"Nordeste Beleza Atacado", "31572641000144", "contato@nordestebeleza.exemplo.com"},
            {"Litoral Norte Distribuição", "42683752000144", "contato@litoralnorte.exemplo.com"},
            {"Cajueiro Logística de Cosméticos", "53794863000144", "contato@cajueiro.exemplo.com"},
            {"Dunas Comercial de Perfumaria", "64805974000125", "contato@dunas.exemplo.com"},
            {"Mossoró Higiene e Beleza", "75916085000151", "contato@mossoro.exemplo.com"},
            {"Seridó Embalagens e Papelaria", "86027196000123", "contato@serido.exemplo.com"},
            {"Parnamirim Distribuidora", "97138207000169", "contato@parnamirim.exemplo.com"},
            {"Ponta Negra Atacadista", "18249318000176", "contato@pontanegra.exemplo.com"},
            {"Agreste Suprimentos de Beleza", "29350429000190", "contato@agreste.exemplo.com"}};
        for (String[] d : distribuidoras)
            s.fornecedores().salvar(new Fornecedor(s.fornecedores().proximoId(), d[0], d[1], d[2]));

        LocalDate hoje = LocalDate.now();
        // nome, preço, estoque mínimo, id da categoria, volume (ml), dias até vencer, quantidade inicial
        Object[][] cosmeticos = {
            {"Kaiak Masculino Desodorante Colônia", 139.90, 4, 1, 100, 400, 9},
            {"Kaiak Feminino Desodorante Colônia", 139.90, 4, 1, 100, 380, 11},
            {"Essencial Exclusivo Masculino", 289.90, 3, 1, 100, 520, 6},
            {"Essencial Exclusivo Feminino", 299.90, 3, 1, 100, 500, 2},
            {"Luna Desodorante Colônia", 169.90, 4, 1, 75, 450, 8},
            {"Humor Paixão Desodorante Colônia", 109.90, 5, 1, 75, 25, 10},
            {"Ilía Desodorante Colônia", 199.90, 3, 1, 50, 600, 5},
            {"Sagaz Desodorante Colônia", 129.90, 4, 1, 100, 350, 12},
            {"Ekos Castanha Hidratante Corporal", 79.90, 6, 2, 400, 300, 5},
            {"Ekos Maracujá Hidratante Corporal", 79.90, 6, 2, 400, 320, 14},
            {"Ekos Castanha Sabonete em Barra", 29.90, 10, 2, 90, 480, 26},
            {"Ekos Pitanga Sabonete em Barra", 29.90, 10, 2, 90, 470, 7},
            {"Tododia Sabonete em Barra", 29.90, 10, 2, 90, 500, 24},
            {"Tododia Macadâmia Hidratante", 69.90, 5, 2, 400, 20, 12},
            {"Tododia Ameixa Preta Hidratante", 69.90, 5, 2, 400, 420, 15},
            {"Tododia Algodão Desodorante Corporal", 59.90, 5, 2, 200, 390, 9},
            {"Tododia Refil Sabonete Líquido", 39.90, 8, 2, 300, 360, 18},
            {"Mamãe e Bebê Hidratante", 59.90, 4, 2, 200, 280, 3},
            {"Chronos Sérum Antissinais", 129.90, 3, 3, 30, 200, 7},
            {"Chronos Creme Facial Dia FPS 50", 109.90, 4, 3, 40, 260, 10},
            {"Chronos Creme Facial Noite", 119.90, 4, 3, 40, 270, 8},
            {"Chronos Água Micelar", 79.90, 4, 3, 200, 330, 13},
            {"Chronos Protetor Solar Facial", 89.90, 5, 3, 50, -12, 6},
            {"Chronos Gel de Limpeza", 49.90, 6, 3, 150, 410, 4},
            {"Lumina Shampoo Cachos", 44.90, 8, 4, 300, 440, 20},
            {"Lumina Condicionador Cachos", 44.90, 8, 4, 300, 440, 17},
            {"Lumina Máscara de Tratamento", 69.90, 5, 4, 250, 380, 9},
            {"Lumina Leave-in", 54.90, 5, 4, 200, 360, 11},
            {"Plant Shampoo Fortalecedor", 39.90, 8, 4, 300, 15, 16},
            {"Plant Condicionador Fortalecedor", 39.90, 8, 4, 300, 460, 5},
            {"Una Batom Cremoso", 59.90, 6, 5, 4, 540, 14},
            {"Una Base Líquida", 89.90, 4, 5, 30, 480, 8},
            {"Una Máscara de Cílios", 69.90, 5, 5, 8, 300, 10},
            {"Una Pó Compacto", 64.90, 4, 5, 10, 560, 6},
            {"Una Delineador Líquido", 54.90, 4, 5, 3, 340, 3},
            {"Kit Presente Ekos Castanha", 149.90, 3, 6, 490, 330, 8},
            {"Kit Presente Kaiak Masculino", 219.90, 3, 6, 200, 380, 4},
            {"Kit Presente Tododia", 129.90, 3, 6, 600, 400, 9},
            {"Kit Presente Chronos", 239.90, 2, 6, 110, 280, 5}};
        for (int i = 0; i < cosmeticos.length; i++) {
            Object[] c = cosmeticos[i];
            Fornecedor f = s.fornecedores().buscar(1 + i % 10);
            int id = s.produtos().proximoId();
            s.produtos().salvar(new ProdutoCosmetico(id, (String) c[0], (double) c[1], (int) c[2],
                    s.categorias().buscar((int) c[3]), f, hoje.plusDays((int) c[5]), (int) c[4]));
            s.movimentar(id, TipoMovimentacao.ENTRADA, (int) c[6]);
        }

        // nome, preço, estoque mínimo, uso, quantidade inicial
        Object[][] apoio = {
            {"Sacola de presente média", 3.50, 20, "embalagem de presente", 60},
            {"Sacola de presente grande", 4.50, 15, "embalagem de presente", 12},
            {"Catálogo do ciclo", 1.20, 30, "divulgação aos clientes", 90},
            {"Amostra Chronos (sachê)", 0.50, 40, "brinde em pedidos", 150},
            {"Cartão de agradecimento", 0.40, 25, "entrega de pedidos", 8}};
        for (int i = 0; i < apoio.length; i++) {
            Object[] a = apoio[i];
            int id = s.produtos().proximoId();
            s.produtos().salvar(new MaterialApoio(id, (String) a[0], (double) a[1], (int) a[2],
                    s.categorias().buscar(7), s.fornecedores().buscar(7 + i % 4), (String) a[3]));
            s.movimentar(id, TipoMovimentacao.ENTRADA, (int) a[4]);
        }
    }
}
