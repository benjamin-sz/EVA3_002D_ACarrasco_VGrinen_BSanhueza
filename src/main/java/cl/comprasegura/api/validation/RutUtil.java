package cl.comprasegura.api.validation;

import java.util.regex.Pattern;

/** Reglas de RUT identicas a validaciones.js del frontend: sin puntos ni guion, 7 a 9 caracteres. */
public final class RutUtil {

    private static final Pattern FORMATO = Pattern.compile("^[0-9]+[0-9K]$");

    private RutUtil() {
    }

    public static String normalizar(String rut) {
        return rut == null ? null : rut.trim().toUpperCase();
    }

    public static boolean esValido(String valor) {
        String rut = normalizar(valor);
        if (rut == null || rut.contains(".") || rut.contains("-")) {
            return false;
        }
        if (rut.length() < 7 || rut.length() > 9 || !FORMATO.matcher(rut).matches()) {
            return false;
        }
        return digitoVerificador(rut.substring(0, rut.length() - 1))
                .equals(rut.substring(rut.length() - 1));
    }

    static String digitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplo;
            multiplo = multiplo == 7 ? 2 : multiplo + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return "0";
        }
        if (resto == 10) {
            return "K";
        }
        return String.valueOf(resto);
    }
}
