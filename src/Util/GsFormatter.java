package Util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class GsFormatter {

    private static final DecimalFormat DF;

    static {
        DecimalFormatSymbols dfs = new DecimalFormatSymbols();
        dfs.setGroupingSeparator('.');
        DF = new DecimalFormat("#,###");
        DF.setDecimalFormatSymbols(dfs);
    }

    /** Convierte "1.234.567" -> 1234567 */
    public static int parseEntero(String texto) {
        if (texto == null) return 0;
        String limpio = texto.replace(".", "").trim();
        if (limpio.isEmpty() || limpio.equals("-")) return 0;
        return Integer.parseInt(limpio);
    }

    /** Convierte 1234567 -> "1.234.567" */
    public static String format(long valor) {
        return DF.format(valor);
    }

    /** Formatea un texto si es número. Si no, devuelve el mismo. */
    public static String formatTextoNumerico(String texto) {
        if (texto == null) return "";
        String limpio = texto.replace(".", "").trim();
        if (limpio.isEmpty()) return "";
        try {
            long valor = Long.parseLong(limpio);
            return format(valor);
        } catch (NumberFormatException e) {
            return texto;
        }
    }

    /** Evita que escriban letras. Útil para KeyTyped */
    public static boolean esDigito(char c) {
        return c >= '0' && c <= '9';
    }
    
    public static String formatDecimal(double valor) {
        java.text.DecimalFormatSymbols dfs = new java.text.DecimalFormatSymbols();
        dfs.setDecimalSeparator(',');
        dfs.setGroupingSeparator('.');
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.00");
        df.setDecimalFormatSymbols(dfs);
        return df.format(valor);
    }
    
}
