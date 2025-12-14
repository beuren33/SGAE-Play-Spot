package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

public class ValidacaoUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern CPF_PATTERN =
            Pattern.compile("^\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}$");

    private static final Pattern TELEFONE_PATTERN =
            Pattern.compile("^\\(\\d{2}\\)\\s\\d{4,5}-\\d{4}$");

    public static boolean validarEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean validarCPF(String cpf) {
        if (cpf == null || !CPF_PATTERN.matcher(cpf).matches()) {
            return false;
        }

        cpf = cpf.replaceAll("[^0-9]", "");

        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        //111.111.111-11

        try {
            int[] digits = cpf.chars().map(Character::getNumericValue).toArray();

            int sum = 0;
            for (int i = 0; i < 9; i++) {
                sum += digits[i] * (10 - i);
            }
            int firstDigit = 11 - (sum % 11);
            if (firstDigit >= 10) firstDigit = 0;

            sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += digits[i] * (11 - i);
            }
            int secondDigit = 11 - (sum % 11);
            if (secondDigit >= 10) secondDigit = 0;

            return digits[9] == firstDigit && digits[10] == secondDigit;

        } catch (Exception e) {
            return false;
        }
    }

    public static boolean validarTelefone(String telefone) {
        return telefone != null && TELEFONE_PATTERN.matcher(telefone).matches();
    }

    public static boolean validarSenha(String senha) {
        return senha != null && senha.length() >= 6;
    }

    public static boolean validarNome(String nome) {
        return nome != null && nome.trim().length() >= 2 && nome.matches("^[a-zA-ZÀ-ÿ\\s]+$");
    }

    public static boolean validarDataFutura(LocalDate data) {
        return data != null && !data.isBefore(LocalDate.now());
    }


    public static String formatarTelefone(String telefone) {
        if (telefone == null) return null;
        telefone = telefone.replaceAll("[^0-9]", "");
        if (telefone.length() == 11) {
            return telefone.replaceAll("(\\d{2})(\\d{5})(\\d{4})", "($1) $2-$3");
        } else if (telefone.length() == 10) {
            return telefone.replaceAll("(\\d{2})(\\d{4})(\\d{4})", "($1) $2-$3");
        }
        return telefone;
    }

    public static String formatarData(LocalDate data) {
        if (data == null) return null;
        return data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public static String formatarMoeda(double valor) {
        return String.format("R$ %.2f", valor);
    }
}