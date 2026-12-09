package ensamblador;

import ensamblador.modelo.CodigoError;
import ensamblador.modelo.LineaFuente;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Módulo de lectura del archivo fuente (Tercera Entrega, sin cambios). */
public final class Archivos {

    private Archivos() {
    }

    public static BufferedReader abrirLectura(String ruta) throws ErrorEnsamblador {
        try {
            return new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ErrorEnsamblador(CodigoError.ARCHIVO, ruta);
        }
    }

    /** Lee una línea; null al fin del archivo; LINEA_LARGA si supera MAX_LINEA. */
    public static String leerLinea(BufferedReader archivo) throws ErrorEnsamblador {
        String texto;
        try {
            texto = archivo.readLine();
        } catch (IOException e) {
            throw new ErrorEnsamblador(CodigoError.ARCHIVO, e.getMessage());
        }
        if (texto != null && texto.length() > Constantes.MAX_LINEA) {
            throw new ErrorEnsamblador(CodigoError.LINEA_LARGA, texto.length() + " caracteres");
        }
        return texto;
    }

    /** Lee el archivo completo; cada línea conserva su número original (desde 1). */
    public static List<LineaFuente> leerArchivo(String ruta) throws ErrorEnsamblador {
        List<LineaFuente> lineas = new ArrayList<>();
        try (BufferedReader archivo = abrirLectura(ruta)) {
            int numero = 0;
            while (true) {
                numero++;
                String texto;
                try {
                    texto = leerLinea(archivo);
                } catch (ErrorEnsamblador e) {
                    throw new ErrorEnsamblador(e.getCodigo(), e.getDetalle(), numero);
                }
                if (texto == null) {
                    break;
                }
                lineas.add(new LineaFuente(numero, texto));
            }
        } catch (IOException e) {
            throw new ErrorEnsamblador(CodigoError.ARCHIVO, "al cerrar " + ruta);
        }
        return lineas;
    }
}
