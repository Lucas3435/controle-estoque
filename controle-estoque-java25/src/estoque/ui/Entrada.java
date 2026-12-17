package estoque.ui;

import java.util.Scanner;

/** Leitura do teclado, repetindo a pergunta quando o número é inválido. */
class Entrada {
    private final Scanner scanner = new Scanner(System.in);

    String texto(String rotulo) {
        System.out.print(rotulo + ": ");
        return scanner.nextLine().trim();
    }

    int inteiro(String rotulo) {
        while (true) {
            try { return Integer.parseInt(texto(rotulo)); }
            catch (NumberFormatException _) { System.out.println("Digite um número inteiro."); }
        }
    }

    double decimal(String rotulo) {
        while (true) {
            try { return Double.parseDouble(texto(rotulo).replace(',', '.')); }
            catch (NumberFormatException _) { System.out.println("Digite um número, ex.: 9,90"); }
        }
    }
}
