package utils;

import java.util.regex.Pattern;

public class Validador {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public static boolean validarEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean validarTexto(String texto, int minLength, int maxLength) {
        if (texto == null) {
            return false;
        }
        String trimmed = texto.trim();
        return trimmed.length() >= minLength && trimmed.length() <= maxLength;
    }

    public static boolean validarNumeroPositivo(Number numero) {
        return numero != null && numero.doubleValue() > 0;
    }

    public static boolean validarHorario(String horario) {
        if (horario == null || horario.trim().isEmpty()) {
            return false;
        }
        return horario.matches("^[A-Za-z0-9\\s:-]+$");
    }

    public static boolean validarSemestre(String semestre) {
        if (semestre == null || semestre.trim().isEmpty()) {
            return false;
        }
        return semestre.matches("^\\d{4}[\\./]\\d{1}$");
    }

    public static boolean validarObrigatorio(Object objeto) {
        return objeto != null;
    }

    public static boolean validarObrigatorio(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }
}
//.