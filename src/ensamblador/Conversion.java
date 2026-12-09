package ensamblador;

import ensamblador.modelo.CodigoError;
import ensamblador.modelo.FormaInstruccion;
import ensamblador.modelo.Operando;
import java.util.List;

/** Conversión de literales, forma de los operandos y verificación de rangos. */
public final class Conversion {

    private Conversion() {
    }

    /** Convierte un literal: decimal, 0x..., sufijo h, sufijo b o carácter 'A'. */
    public static long textoAValor(String texto) throws ErrorEnsamblador {
        if (texto.length() == 3 && texto.charAt(0) == '\'' && texto.charAt(2) == '\'') {
            return texto.charAt(1);
        }
        String s = texto.toUpperCase();
        try {
            if (s.startsWith("0X")) {
                return Long.parseLong(s.substring(2), 16);
            }
            if (s.endsWith("H")) {
                return Long.parseLong(s.substring(0, s.length() - 1), 16);
            }
            if (s.endsWith("B")) {
                return Long.parseLong(s.substring(0, s.length() - 1), 2);
            }
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw new ErrorEnsamblador(CodigoError.OPERANDO_INVALIDO, texto);
        }
    }

    /** Forma de los operandos, por ejemplo R_IMM. */
    public static FormaInstruccion formaOperandos(List<Operando> operandos) {
        if (operandos.isEmpty()) {
            return FormaInstruccion.NINGUNA;
        }
        StringBuilder sb = new StringBuilder();
        for (Operando op : operandos) {
            if (sb.length() > 0) {
                sb.append('_');
            }
            sb.append(nombreForma(op));
        }
        try {
            return FormaInstruccion.valueOf(sb.toString());
        } catch (IllegalArgumentException e) {
            return FormaInstruccion.INVALIDA;
        }
    }

    private static String nombreForma(Operando op) {
        switch (op.getTipo()) {
            case REGISTRO:
                return "R";
            case INMEDIATO:
                return "IMM";
            case MEMORIA:
                return "M";
            default:
                return "ETQ";
        }
    }

    /** Verifica que un valor sin signo o con signo quepa en 'bytes' bytes (-2^(n-1) a 2^n-1). */
    public static void verificarRango(long valor, int bytes, int linea) throws ErrorEnsamblador {
        long min = -(1L << (8 * bytes - 1));
        long max = (1L << (8 * bytes)) - 1;
        if (valor < min || valor > max) {
            throw new ErrorEnsamblador(CodigoError.FUERA_DE_RANGO,
                    "el valor " + valor + " no cabe en " + (8 * bytes) + " bits", linea);
        }
    }

    /** Verifica un desplazamiento relativo con signo: rel8 en [-128, 127], rel32 en int. */
    public static void verificarRelativo(long rel, int bytes, int linea) throws ErrorEnsamblador {
        long min = -(1L << (8 * bytes - 1));
        long max = (1L << (8 * bytes - 1)) - 1;
        if (rel < min || rel > max) {
            throw new ErrorEnsamblador(CodigoError.FUERA_DE_RANGO,
                    "desplazamiento " + rel + " fuera de [" + min + ", " + max + "]", linea);
        }
    }

    /** Los 'n' bytes menos significativos de v en Little Endian. */
    public static byte[] aLittleEndian(long v, int n) {
        byte[] b = new byte[n];
        for (int i = 0; i < n; i++) {
            b[i] = (byte) ((v >>> (8 * i)) & 0xFF);
        }
        return b;
    }
}
