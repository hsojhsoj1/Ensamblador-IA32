package ensamblador;

import ensamblador.modelo.CodigoError;
import ensamblador.modelo.CodigoMaquina;
import ensamblador.modelo.Instruccion;
import ensamblador.modelo.LineaFuente;
import ensamblador.modelo.Operando;
import ensamblador.modelo.ReferenciaPendiente;
import ensamblador.modelo.Simbolo;
import ensamblador.modelo.TipoOperando;
import ensamblador.modelo.TipoSeccion;
import ensamblador.modelo.TipoToken;
import ensamblador.modelo.Token;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Módulo de control (Quinta Etapa). Es el único que conoce el orden del proceso:
 * lee las líneas, registra etiquetas y constantes, ejecuta directivas, codifica
 * instrucciones, registra referencias pendientes, resuelve el backpatching,
 * emite advertencias y escribe el listado y el objeto.
 *
 * Una sola pasada sobre el fuente más una pasada de parchado (decisiones D20 y D23).
 */
public final class Ensamblador {

    /** Una línea del listado: número, dirección de inicio, bytes emitidos y texto. */
    private record Entrada(int numero, long dir, int len, String texto) {
    }

    private final String rutaFuente;
    private final Analizador lexico = new Analizador();
    private final TablaSimbolos simbolos = new TablaSimbolos();
    private final TablaReferencias referencias = new TablaReferencias();
    private final Objeto objeto = new Objeto();
    private final List<Entrada> entradas = new ArrayList<>();
    private long dirCodigo = Constantes.DIR_CODIGO_INICIAL;
    private long dirDatos = Constantes.DIR_DATOS_INICIAL;
    private TipoSeccion seccion = TipoSeccion.CODIGO;
    private boolean finPrograma = false;
    private int numErrores = 0;

    private Ensamblador(String rutaFuente) {
        this.rutaFuente = rutaFuente;
    }

    /**
     * Ensambla el archivo. Devuelve 0 si no hubo errores y 1 si los hubo.
     * rutaListado y rutaObjeto pueden ser null (el listado va a la salida estándar).
     */
    public static int ensamblar(String rutaFuente, String rutaListado, String rutaObjeto) {
        return new Ensamblador(rutaFuente).ejecutar(rutaListado, rutaObjeto);
    }

    private int ejecutar(String rutaListado, String rutaObjeto) {
        List<LineaFuente> lineas;
        try {
            lineas = Archivos.leerArchivo(rutaFuente);
        } catch (ErrorEnsamblador e) {
            Errores.reportar(System.err, rutaFuente, e.getNumeroLinea(), e.getCodigo(), e.getDetalle());
            return 1;
        }
        for (LineaFuente linea : lineas) {
            if (finPrograma) {
                break;
            }
            long dir = dirActual();
            int len = 0;
            try {
                len = procesarLinea(linea);
            } catch (ErrorEnsamblador e) {
                informar(e, linea.getNumero());
            }
            entradas.add(new Entrada(linea.getNumero(), dir, len, linea.getTexto()));
        }
        resolverReferencias();
        advertenciasEtiquetas();
        try {
            escribirSalidas(rutaListado, rutaObjeto);
        } catch (IOException e) {
            Errores.reportar(System.err, rutaListado != null ? rutaListado : rutaObjeto,
                    0, CodigoError.ARCHIVO, e.getMessage());
            numErrores++;
        }
        return numErrores == 0 ? 0 : 1;
    }

    /** Procesa una línea y devuelve cuántos bytes emitió. */
    private int procesarLinea(LineaFuente linea) throws ErrorEnsamblador {
        int num = linea.getNumero();
        List<Token> t = new ArrayList<>();
        for (Token tk : lexico.tokenizarLinea(linea)) {
            if (tk.tipo() != TipoToken.TOKEN_COMENTARIO && tk.tipo() != TipoToken.TOKEN_FIN_LINEA) {
                t.add(tk);
            }
        }
        if (t.isEmpty()) {
            return 0;
        }
        for (Token tk : t) {
            if (tk.tipo() == TipoToken.TOKEN_DESCONOCIDO) {
                throw new ErrorEnsamblador(CodigoError.OPERANDO_INVALIDO,
                        "columna " + tk.columna() + ": '" + tk.lexema() + "' no es válido", num);
            }
        }
        String etiqueta = null;
        int pos = 0;
        Token primero = t.get(0);
        if (primero.esEtiqueta()) {
            etiqueta = primero.lexema().substring(0, primero.lexema().length() - 1);
            pos = 1;
        } else if (primero.tipo() == TipoToken.TOKEN_IDENTIFICADOR && t.size() > 1
                && t.get(1).tipo() == TipoToken.TOKEN_DIRECTIVA) {
            if (t.get(1).lexema().equalsIgnoreCase("EQU")) {
                definirConstante(primero.lexema(), t.subList(2, t.size()), num);
                return 0;
            }
            etiqueta = primero.lexema();
            pos = 1;
        }
        if (etiqueta != null) {
            definirEtiqueta(etiqueta, num);
        }
        if (pos >= t.size()) {
            return 0;
        }
        Token mnem = t.get(pos);
        if (mnem.tipo() == TipoToken.TOKEN_DIRECTIVA) {
            return procesarDirectiva(mnem, t.subList(pos + 1, t.size()), num);
        }
        Instruccion ins = AnalizadorSintactico.analizar(t);
        return emitirInstruccion(ins, num);
    }

    /** Codifica una instrucción, la escribe en la imagen y registra su pendiente, si lo hay. */
    private int emitirInstruccion(Instruccion ins, int num) throws ErrorEnsamblador {
        List<Operando> ops = new ArrayList<>();
        for (Operando op : ins.getOperandos()) {
            ops.add(preparar(op, num));
        }
        long dir = dirActual();
        CodigoMaquina cod = Codificador.codificar(ins.getMnemonico(), ops, dir, num);
        byte[] bytes = cod.bytes();
        objeto.escribir(dir, bytes);
        if (cod.simbolo() != null) {
            referencias.agregar(new ReferenciaPendiente(cod.simbolo(),
                    (int) (dir + cod.posPendiente()), dir + bytes.length,
                    cod.tamPendiente(), cod.relativa(), num));
        }
        avanzar(bytes.length);
        return bytes.length;
    }

    /**
     * Sustituye lo que ya se conoce: un EQU se vuelve inmediato y una etiqueta
     * definida se vuelve su dirección. Lo no definido queda pendiente.
     */
    private Operando preparar(Operando op, int num) {
        boolean esNombre = op.getTipo() == TipoOperando.ETIQUETA
                || (op.getTipo() == TipoOperando.MEMORIA && op.getSimbolo() != null);
        if (!esNombre) {
            return op;
        }
        Simbolo s = simbolos.buscarOCrear(op.getSimbolo(), num);
        s.setUsada(true);
        boolean constante = s.isDefinida() && s.isConstante();
        if (op.getTipo() == TipoOperando.ETIQUETA) {
            if (constante) {
                return Operando.inmediato(s.getNombre(), s.getDireccion());
            }
            return Operando.etiqueta(s.getNombre(), s.getDireccion(), s.isDefinida());
        }
        if (constante) {
            return Operando.memoriaDirecta(op.getValor(), s.getDireccion());
        }
        return Operando.memoriaSimbolo(op.getValor(), s.getNombre(), s.getDireccion(), s.isDefinida());
    }

    private void definirEtiqueta(String nombre, int num) throws ErrorEnsamblador {
        Simbolo s = simbolos.buscarOCrear(nombre, num);
        if (s.isDefinida()) {
            throw new ErrorEnsamblador(CodigoError.SIMBOLO_DUPLICADO,
                    nombre + " (ya definida en la línea " + s.getLineaDefinicion() + ")", num);
        }
        s.definir(dirActual(), num);
    }

    private void definirConstante(String nombre, List<Token> args, int num) throws ErrorEnsamblador {
        long valor = valorUnico(args, num);
        Simbolo s = simbolos.buscarOCrear(nombre, num);
        if (s.isDefinida()) {
            throw new ErrorEnsamblador(CodigoError.SIMBOLO_DUPLICADO,
                    nombre + " (ya definido en la línea " + s.getLineaDefinicion() + ")", num);
        }
        s.definirConstante(valor, num);
    }

    private int procesarDirectiva(Token d, List<Token> args, int num) throws ErrorEnsamblador {
        switch (d.lexema().toUpperCase()) {
            case "BITS":
                if (valorUnico(args, num) != 32) {
                    throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO, "solo se admite BITS 32", num);
                }
                return 0;
            case ".CODE":
                seccion = TipoSeccion.CODIGO;
                return 0;
            case ".DATA":
                seccion = TipoSeccion.DATOS;
                return 0;
            case "ORG": {
                long v = valorUnico(args, num);
                if (v < 0 || v > 0xFFFFFFFFL) {
                    throw new ErrorEnsamblador(CodigoError.FUERA_DE_RANGO, "ORG fuera de 32 bits", num);
                }
                if (seccion == TipoSeccion.CODIGO) {
                    dirCodigo = v;
                } else {
                    dirDatos = v;
                }
                return 0;
            }
            case "END":
                finPrograma = true;
                return 0;
            case "DB":
                return datos(1, args, num);
            case "DW":
                return datos(2, args, num);
            case "DD":
                return datos(4, args, num);
            case "EQU":
                throw new ErrorEnsamblador(CodigoError.SINTAXIS, "EQU necesita un nombre antes", num);
            default:
                throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO, "la directiva " + d.lexema() + " no está implementada", num);
        }
    }

    /** DB, DW y DD: hasta 3 valores separados por comas, en Little Endian. */
    private int datos(int tam, List<Token> args, int num) throws ErrorEnsamblador {
        if (args.isEmpty()) {
            throw new ErrorEnsamblador(CodigoError.SINTAXIS, "falta el valor", num);
        }
        List<Long> valores = new ArrayList<>();
        int i = 0;
        while (i < args.size()) {
            Token tk = args.get(i);
            if (tk.tipo() != TipoToken.TOKEN_NUMERO) {
                throw new ErrorEnsamblador(CodigoError.OPERANDO_INVALIDO,
                        "se esperaba un número o carácter, no '" + tk.lexema() + "'", num);
            }
            long v = Conversion.textoAValor(tk.lexema());
            Conversion.verificarRango(v, tam, num);
            valores.add(v);
            i++;
            if (i < args.size()) {
                if (args.get(i).tipo() != TipoToken.TOKEN_COMA) {
                    throw new ErrorEnsamblador(CodigoError.SINTAXIS, "falta una coma entre valores", num);
                }
                i++;
                if (i >= args.size()) {
                    throw new ErrorEnsamblador(CodigoError.SINTAXIS, "falta un valor después de la coma", num);
                }
            }
        }
        if (valores.size() > Constantes.MAX_OPERANDOS) {
            throw new ErrorEnsamblador(CodigoError.NUM_OPERANDOS,
                    "DB, DW y DD aceptan hasta 3 valores por línea", num);
        }
        byte[] bytes = new byte[valores.size() * tam];
        for (int k = 0; k < valores.size(); k++) {
            System.arraycopy(Conversion.aLittleEndian(valores.get(k), tam), 0, bytes, k * tam, tam);
        }
        long dir = dirActual();
        objeto.escribir(dir, bytes);
        avanzar(bytes.length);
        return bytes.length;
    }

    private long valorUnico(List<Token> args, int num) throws ErrorEnsamblador {
        if (args.size() != 1 || args.get(0).tipo() != TipoToken.TOKEN_NUMERO) {
            throw new ErrorEnsamblador(CodigoError.OPERANDO_INVALIDO, "se esperaba un solo número", num);
        }
        return Conversion.textoAValor(args.get(0).lexema());
    }

    /** Backpatching (Quinta Etapa, sección 6): completa cada referencia pendiente. */
    private void resolverReferencias() {
        for (ReferenciaPendiente r : referencias.lista()) {
            Optional<Simbolo> os = simbolos.buscar(r.getSimbolo());
            if (os.isEmpty() || !os.get().isDefinida()) {
                informar(new ErrorEnsamblador(CodigoError.SIMBOLO_NO_DEFINIDO,
                        "'" + r.getSimbolo() + "'"), r.getNumeroLinea());
                continue;
            }
            Simbolo s = os.get();
            s.setUsada(true);
            try {
                long valor = s.getDireccion();
                if (r.isRelativa()) {
                    valor = valor - r.getDireccionSiguiente();
                    Conversion.verificarRelativo(valor, r.getTamano(), r.getNumeroLinea());
                } else {
                    Conversion.verificarRango(valor, r.getTamano(), r.getNumeroLinea());
                }
                objeto.parchar(r.getPosicion(), Conversion.aLittleEndian(valor, r.getTamano()));
                r.setResuelta(true);
            } catch (ErrorEnsamblador e) {
                informar(e, r.getNumeroLinea());
            }
        }
    }

    private void advertenciasEtiquetas() {
        for (Simbolo s : simbolos.todos()) {
            if (s.isDefinida() && !s.isConstante() && !s.isUsada()) {
                System.err.println(rutaFuente + ":" + s.getLineaDefinicion()
                        + ": advertencia: la etiqueta " + s.getNombre() + " se declaró pero nunca se usó");
            }
        }
    }

    private void informar(ErrorEnsamblador e, int linea) {
        int l = e.getNumeroLinea() > 0 ? e.getNumeroLinea() : linea;
        Errores.reportar(System.err, rutaFuente, l, e.getCodigo(), e.getDetalle());
        numErrores++;
    }

    private void escribirSalidas(String rutaListado, String rutaObjeto) throws IOException {
        PrintWriter lst = rutaListado == null
                ? new PrintWriter(System.out, true)
                : new PrintWriter(Files.newBufferedWriter(Path.of(rutaListado), StandardCharsets.UTF_8));
        lst.println("LISTADO DE: " + rutaFuente);
        lst.println();
        for (Entrada e : entradas) {
            lst.printf("%08X  %-24s %4d  %s%n", e.dir(), bytesEn(e.dir(), e.len()), e.numero(), e.texto());
        }
        lst.println();
        lst.println("Errores: " + numErrores);
        lst.flush();
        if (rutaListado != null) {
            lst.close();
        }
        if (rutaObjeto != null) {
            try (PrintWriter obj = new PrintWriter(
                    Files.newBufferedWriter(Path.of(rutaObjeto), StandardCharsets.UTF_8))) {
                objeto.volcarHex(obj);
            }
        }
    }

    private String bytesEn(long dir, int len) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(String.format("%02X", objeto.leer(dir + i) & 0xFF));
        }
        return sb.toString();
    }

    private long dirActual() {
        return seccion == TipoSeccion.CODIGO ? dirCodigo : dirDatos;
    }

    private void avanzar(int n) {
        if (seccion == TipoSeccion.CODIGO) {
            dirCodigo += n;
        } else {
            dirDatos += n;
        }
    }
}
