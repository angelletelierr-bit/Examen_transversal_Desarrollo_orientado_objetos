package cl.duoc.bicicletas.util;

import java.text.NumberFormat;
import java.util.Locale;


public final class FormatoMoneda {

    private static final Locale CHILE = Locale.forLanguageTag("es-CL");

    private FormatoMoneda() {
        // Clase utilitaria: no se instancia
    }

    public static String pesos(long monto) {
        NumberFormat formato = NumberFormat.getIntegerInstance(CHILE);
        formato.setGroupingUsed(true);
        return "$" + formato.format(monto);
    }
}
