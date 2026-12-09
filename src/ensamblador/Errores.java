package ensamblador;

import ensamblador.modelo.CodigoError;
import java.io.PrintStream;

/** Traduce un CodigoError a texto e imprime: archivo:linea: error: mensaje (detalle). */
public final class Errores {

    private Errores() {
    }

    public static String mensaje(CodigoError codigo) {
        return codigo.getMensaje();
    }

    /** Imprime el error. Si linea es 0 se omite; detalle puede ser null. */
    public static void reportar(PrintStream destino, String archivo, int linea,
                                CodigoError codigo, String detalle) {
        StringBuilder sb = new StringBuilder();
        sb.append(archivo).append(':');
        if (linea > 0) {
            sb.append(linea).append(':');
        }
        sb.append(" error: ").append(mensaje(codigo));
        if (detalle != null && !detalle.isEmpty()) {
            sb.append(" (").append(detalle).append(')');
        }
        destino.println(sb);
    }
}
