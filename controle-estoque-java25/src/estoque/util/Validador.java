package estoque.util;

import estoque.exception.ValidacaoException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class Validador {
    private Validador() { }

    /** Texto obrigatório, sem espaços nas pontas. */
    public static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new ValidacaoException(campo + " é obrigatório.");
        return valor.trim();
    }

    /** Número inteiro maior que zero. */
    public static void positivo(int valor, String campo) {
        if (valor <= 0) throw new ValidacaoException(campo + " deve ser maior que zero.");
    }

    /** Confere o formato básico de e-mail. */
    public static String email(String valor) {
        String email = texto(valor, "E-mail");
        if (!email.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) throw new ValidacaoException("E-mail inválido.");
        return email;
    }

    /** Valida os dígitos verificadores (aceita o CNPJ numérico e o alfanumérico). */
    public static String cnpj(String valor) {
        String c = texto(valor, "CNPJ").toUpperCase().replaceAll("[./-]", "");
        if (!c.matches("[0-9A-Z]{12}[0-9]{2}") || c.chars().distinct().count() == 1
                || digito(c, 12) != c.charAt(12) - '0' || digito(c, 13) != c.charAt(13) - '0') {
            throw new ValidacaoException("CNPJ inválido.");
        }
        return c;
    }

    /** Calcula um dígito verificador do CNPJ (módulo 11). */
    private static int digito(String c, int tamanho) {
        int soma = 0, peso = 2;
        for (int i = tamanho - 1; i >= 0; i--) {
            soma += (c.charAt(i) - '0') * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    /** Lê datas no formato dd/mm/aaaa e recusa datas que não existem. */
    public static LocalDate data(String valor) {
        try {
            return LocalDate.parse(valor.trim(),
                    DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT));
        } catch (DateTimeParseException _) {
            throw new ValidacaoException("Data inválida. Use dd/mm/aaaa.");
        }
    }
}
