package ensamblador;

import ensamblador.modelo.CodigoError;
import java.io.PrintWriter;

/**
 * Imagen del código objeto (decisión D22): 64 KB desde la dirección base (0).
 * Cada byte sabe si ya fue escrito, para detectar solapamientos (SOLAPAMIENTO).
 */
public final class Objeto {

    private final byte[] memoria = new byte[Constantes.TAM_IMAGEN];
    private final boolean[] ocupado = new boolean[Constantes.TAM_IMAGEN];
    private final int base = Constantes.DIR_BASE_IMAGEN;

    /** Escribe bytes nuevos; falla si la dirección no está en la imagen o ya tiene datos. */
    public void escribir(long dir, byte[] bytes) throws ErrorEnsamblador {
        verificarDireccion(dir, bytes.length);
        int ini = (int) (dir - base);
        for (int i = 0; i < bytes.length; i++) {
            if (ocupado[ini + i]) {
                throw new ErrorEnsamblador(CodigoError.SOLAPAMIENTO,
                        String.format("dirección %08X", dir + i));
            }
        }
        for (int i = 0; i < bytes.length; i++) {
            memoria[ini + i] = bytes[i];
            ocupado[ini + i] = true;
        }
    }

    /** Sobrescribe bytes reservados (00) con su valor final; no verifica solapamiento. */
    public void parchar(int dir, byte[] bytes) {
        int ini = dir - base;
        for (int i = 0; i < bytes.length; i++) {
            memoria[ini + i] = bytes[i];
        }
    }

    public byte leer(long dir) {
        return memoria[(int) (dir - base)];
    }

    /** Vuelca los tramos ocupados en hexadecimal, hasta 16 bytes por línea. */
    public void volcarHex(PrintWriter destino) {
        int i = 0;
        while (i < memoria.length) {
            if (!ocupado[i]) {
                i++;
                continue;
            }
            int ini = i;
            while (i < memoria.length && ocupado[i]) {
                i++;
            }
            for (int j = ini; j < i; j += 16) {
                StringBuilder sb = new StringBuilder();
                int fin = Math.min(j + 16, i);
                for (int k = j; k < fin; k++) {
                    if (k > j) {
                        sb.append(' ');
                    }
                    sb.append(String.format("%02X", memoria[k] & 0xFF));
                }
                destino.printf("%08X: %s%n", base + j, sb);
            }
        }
    }

    private void verificarDireccion(long dir, int n) throws ErrorEnsamblador {
        if (dir < base || dir + n > base + memoria.length) {
            throw new ErrorEnsamblador(CodigoError.FUERA_DE_RANGO,
                    String.format("la dirección %08X queda fuera de la imagen de 64 KB", dir));
        }
    }
}
