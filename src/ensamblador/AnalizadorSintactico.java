package ensamblador;

import ensamblador.modelo.CodigoError;
import ensamblador.modelo.Instruccion;
import ensamblador.modelo.Operando;
import ensamblador.modelo.Registro;
import ensamblador.modelo.TipoToken;
import ensamblador.modelo.Token;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Análisis sintáctico (Cuarta Etapa). Agrupa los tokens de UNA línea en una Instruccion.
 * Quinta Etapa: los operandos de memoria simples ([VAR] y [100]) quedan clasificados
 * con su símbolo o dirección; las formas complejas se marcan y no se codifican aún.
 */
public final class AnalizadorSintactico {

    /** Número de operandos de cada mnemónico (decisión D16). */
    private static final Map<String, Integer> ARIDAD = Map.ofEntries(
            Map.entry("MOV", 2), Map.entry("ADD", 2), Map.entry("SUB", 2), Map.entry("CMP", 2),
            Map.entry("AND", 2), Map.entry("OR", 2), Map.entry("XOR", 2), Map.entry("LEA", 2),
            Map.entry("INC", 1), Map.entry("DEC", 1), Map.entry("PUSH", 1), Map.entry("POP", 1),
            Map.entry("JMP", 1), Map.entry("JE", 1), Map.entry("JNE", 1), Map.entry("CALL", 1),
            Map.entry("JL", 1), Map.entry("JG", 1), Map.entry("JLE", 1), Map.entry("JGE", 1),
            Map.entry("INT", 1), Map.entry("RET", 0), Map.entry("NOP", 0));

    private AnalizadorSintactico() {
    }

    /** Devuelve la instrucción de la línea o null si no tiene instrucción. */
    public static Instruccion analizar(List<Token> todos) throws ErrorEnsamblador {
        List<Token> t = new ArrayList<>();
        for (Token tk : todos) {
            if (tk.tipo() != TipoToken.TOKEN_COMENTARIO && tk.tipo() != TipoToken.TOKEN_FIN_LINEA) {
                t.add(tk);
            }
        }
        if (t.isEmpty()) {
            return null;
        }
        for (Token tk : t) {
            if (tk.tipo() == TipoToken.TOKEN_DESCONOCIDO) {
                throw error(CodigoError.OPERANDO_INVALIDO, tk, "'" + tk.lexema() + "' no es válido");
            }
        }
        int pos = 0;
        if (t.get(0).esEtiqueta()) {
            if (t.size() == 1) {
                return null;
            }
            pos = 1;
        }
        Token mnem = t.get(pos);
        if (mnem.tipo() == TipoToken.TOKEN_DIRECTIVA) {
            throw error(CodigoError.NO_SOPORTADO, mnem, "la directiva " + mnem.lexema() + " se procesa en el Ensamblador");
        }
        if (mnem.tipo() != TipoToken.TOKEN_MNEMONICO) {
            throw error(CodigoError.MNEMONICO_INVALIDO, mnem, "'" + mnem.lexema() + "'");
        }
        String nombre = mnem.lexema().toUpperCase();
        List<List<Token>> grupos = dividirOperandos(t.subList(pos + 1, t.size()));
        Instruccion ins = new Instruccion(nombre, mnem.numeroLinea());
        for (List<Token> grupo : grupos) {
            ins.agregarOperando(clasificar(grupo));
        }
        int esperados = ARIDAD.get(nombre);
        if (grupos.size() != esperados) {
            throw error(CodigoError.NUM_OPERANDOS, mnem,
                    nombre + " requiere " + esperados + " operando(s), se recibieron " + grupos.size());
        }
        return ins;
    }

    private static List<List<Token>> dividirOperandos(List<Token> resto) throws ErrorEnsamblador {
        List<List<Token>> grupos = new ArrayList<>();
        if (resto.isEmpty()) {
            return grupos;
        }
        List<Token> actual = new ArrayList<>();
        int profundidad = 0;
        Token abre = null;
        for (Token tk : resto) {
            if (tk.tipo() == TipoToken.TOKEN_COMA && profundidad == 0) {
                if (actual.isEmpty()) {
                    throw error(CodigoError.SINTAXIS, tk, "falta un operando antes de la coma");
                }
                grupos.add(actual);
                actual = new ArrayList<>();
                continue;
            }
            if (tk.tipo() == TipoToken.TOKEN_CORCHETE_ABRE) {
                profundidad++;
                abre = tk;
            } else if (tk.tipo() == TipoToken.TOKEN_CORCHETE_CIERRA) {
                if (profundidad == 0) {
                    throw error(CodigoError.SINTAXIS, tk, "']' sin '[' correspondiente");
                }
                profundidad--;
            }
            actual.add(tk);
        }
        if (profundidad > 0) {
            throw error(CodigoError.SINTAXIS, abre, "falta ']' de cierre");
        }
        if (actual.isEmpty()) {
            throw error(CodigoError.SINTAXIS, resto.get(resto.size() - 1), "falta un operando después de la coma");
        }
        grupos.add(actual);
        return grupos;
    }

    private static Operando clasificar(List<Token> g) throws ErrorEnsamblador {
        Token primero = g.get(0);
        if (primero.tipo() == TipoToken.TOKEN_CORCHETE_ABRE) {
            return clasificarMemoria(g);
        }
        if (g.size() > 1) {
            for (Token tk : g) {
                if (tk.tipo() == TipoToken.TOKEN_OPERADOR) {
                    throw error(CodigoError.OPERANDO_INVALIDO, tk,
                            "el operador '" + tk.lexema() + "' solo puede usarse dentro de corchetes");
                }
            }
            throw error(CodigoError.SINTAXIS, g.get(1), "falta una coma entre operandos");
        }
        switch (primero.tipo()) {
            case TOKEN_REGISTRO:
                return Operando.registro(Registro.buscar(primero.lexema()));
            case TOKEN_NUMERO:
                return Operando.inmediato(primero.lexema(), valorDe(primero));
            case TOKEN_IDENTIFICADOR:
                if (primero.esEtiqueta()) {
                    throw error(CodigoError.SINTAXIS, primero, "una etiqueta no puede usarse como operando");
                }
                return Operando.etiqueta(primero.lexema(), 0, false);
            default:
                throw error(CodigoError.OPERANDO_INVALIDO, primero,
                        "'" + primero.lexema() + "' no es un operando válido");
        }
    }

    private static Operando clasificarMemoria(List<Token> g) throws ErrorEnsamblador {
        int cierre = -1;
        for (int i = 0; i < g.size(); i++) {
            if (g.get(i).tipo() == TipoToken.TOKEN_CORCHETE_CIERRA) {
                cierre = i;
                break;
            }
        }
        if (cierre != g.size() - 1) {
            throw error(CodigoError.SINTAXIS, g.get(cierre + 1), "sobra texto después de ']'");
        }
        List<Token> dentro = g.subList(1, cierre);
        if (dentro.isEmpty()) {
            throw error(CodigoError.SINTAXIS, g.get(cierre), "corchetes vacíos");
        }
        StringBuilder texto = new StringBuilder("[");
        boolean esperaTermino = true;
        for (Token tk : dentro) {
            if (esperaTermino) {
                if (!esTermino(tk)) {
                    throw error(CodigoError.OPERANDO_INVALIDO, tk,
                            "'" + tk.lexema() + "' no puede usarse en una dirección");
                }
            } else if (tk.tipo() != TipoToken.TOKEN_OPERADOR) {
                throw error(CodigoError.SINTAXIS, tk,
                        "se esperaba +, - o * y se encontró '" + tk.lexema() + "'");
            }
            texto.append(tk.lexema());
            esperaTermino = !esperaTermino;
        }
        if (esperaTermino) {
            throw error(CodigoError.SINTAXIS, g.get(cierre), "falta un elemento después del operador");
        }
        texto.append(']');
        if (dentro.size() == 1) {
            Token unico = dentro.get(0);
            if (unico.tipo() == TipoToken.TOKEN_NUMERO) {
                return Operando.memoriaDirecta(texto.toString(), valorDe(unico));
            }
            if (unico.tipo() == TipoToken.TOKEN_IDENTIFICADOR && !unico.esEtiqueta()) {
                return Operando.memoriaSimbolo(texto.toString(), unico.lexema(), 0, false);
            }
        }
        return Operando.memoria(texto.toString());
    }

    private static boolean esTermino(Token tk) {
        return tk.tipo() == TipoToken.TOKEN_REGISTRO
                || tk.tipo() == TipoToken.TOKEN_NUMERO
                || (tk.tipo() == TipoToken.TOKEN_IDENTIFICADOR && !tk.esEtiqueta());
    }

    private static long valorDe(Token tk) throws ErrorEnsamblador {
        try {
            return Conversion.textoAValor(tk.lexema());
        } catch (ErrorEnsamblador e) {
            throw error(e.getCodigo(), tk, e.getDetalle());
        }
    }

    private static ErrorEnsamblador error(CodigoError codigo, Token tk, String detalle) {
        return new ErrorEnsamblador(codigo, "columna " + tk.columna() + ": " + detalle, tk.numeroLinea());
    }
}
