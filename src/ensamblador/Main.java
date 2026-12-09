package ensamblador;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Punto de entrada. Solo invoca a Ensamblador.ensamblar() (Segunda Entrega, sección 1.2).
 * Uso: java -cp out ensamblador.Main <fuente.asm> [listado.lst] [objeto.hex]
 */
public class Main {

    public static void main(String[] args) {
        // Salida en UTF-8 para que los acentos de los mensajes se vean bien en cualquier sistema.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        if (args.length < 1) {
            System.out.println("Uso: java -cp out ensamblador.Main <fuente.asm> [listado.lst] [objeto.hex]");
            System.exit(1);
        }
        String listado = args.length > 1 ? args[1] : null;
        String objeto = args.length > 2 ? args[2] : null;
        System.exit(Ensamblador.ensamblar(args[0], listado, objeto));
    }
}
