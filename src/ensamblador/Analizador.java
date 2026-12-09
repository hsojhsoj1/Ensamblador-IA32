package ensamblador;

import ensamblador.modelo.LineaFuente;
import ensamblador.modelo.Registro;
import ensamblador.modelo.TipoToken;
import ensamblador.modelo.Token;
import java.util.ArrayList;
import java.util.List;

/**
 * Análisis léxico (Tercera Entrega). Convierte cada línea en tokens con tipo, lexema,
 * línea y columna. Quinta Etapa: el reconocimiento de registros usa Registro (D18)
 * en lugar de Registro32, y se reconocen JL, JG, JLE y JGE como mnemónicos (D26).
 */
public class Analizador {

    private static final String[] MNEMONICOS = {
        "MOV", "ADD", "SUB", "CMP", "AND", "OR", "XOR", "INC", "DEC",
        "PUSH", "POP", "LEA", "JMP", "JE", "JNE", "JL", "JG", "JLE", "JGE", "CALL", "RET", "NOP", "INT"
    };

    private static final String[] DIRECTIVAS = {
        "BITS", "ORG", "DB", "DW", "DD", "EQU", "END"
    };

    private static final String[] DIRECTIVAS_PUNTO = {
        ".CODE", ".DATA"
    };

    public List<Token> tokenizar(List<LineaFuente> lineas) {
        List<Token> tokens = new ArrayList<>();
        for (LineaFuente linea : lineas) {
            tokens.addAll(tokenizarLinea(linea));
        }
        return tokens;
    }

    /** Tokeniza una línea. Siempre termina con TOKEN_FIN_LINEA. */
    public List<Token> tokenizarLinea(LineaFuente linea) {
        List<Token> tokens = new ArrayList<>();
        String texto = linea.getTexto();
        int numero = linea.getNumero();
        int i = 0;
        while (i < texto.length()) {
            char c = texto.charAt(i);
            int columna = i + 1;

            if (c == ' ' || c == '\t') {
                i++;
                continue;
            }
            if (c == ';') {
                tokens.add(new Token(TipoToken.TOKEN_COMENTARIO, texto.substring(i), numero, columna));
                break;
            }
            switch (c) {
                case ',':
                    tokens.add(new Token(TipoToken.TOKEN_COMA, ",", numero, columna));
                    i++;
                    continue;
                case '[':
                    tokens.add(new Token(TipoToken.TOKEN_CORCHETE_ABRE, "[", numero, columna));
                    i++;
                    continue;
                case ']':
                    tokens.add(new Token(TipoToken.TOKEN_CORCHETE_CIERRA, "]", numero, columna));
                    i++;
                    continue;
                case '+':
                case '-':
                case '*':
                    tokens.add(new Token(TipoToken.TOKEN_OPERADOR, String.valueOf(c), numero, columna));
                    i++;
                    continue;
                default:
                    break;
            }
            if (c == '\'') {
                i = leerCaracter(texto, i, numero, tokens);
                continue;
            }
            if (c == '.') {
                i = leerDirectivaPunto(texto, i, numero, tokens);
                continue;
            }
            if (esDigito(c)) {
                i = leerNumero(texto, i, numero, tokens);
                continue;
            }
            if (esLetra(c) || c == '_') {
                i = leerPalabra(texto, i, numero, tokens);
                continue;
            }
            tokens.add(new Token(TipoToken.TOKEN_DESCONOCIDO, String.valueOf(c), numero, columna));
            i++;
        }
        tokens.add(new Token(TipoToken.TOKEN_FIN_LINEA, "", numero, texto.length() + 1));
        return tokens;
    }

    private int leerPalabra(String texto, int inicio, int numero, List<Token> tokens) {
        int i = inicio;
        while (i < texto.length() && esCaracterDePalabra(texto.charAt(i))) {
            i++;
        }
        String palabra = texto.substring(inicio, i);
        if (i < texto.length() && texto.charAt(i) == ':') {
            tokens.add(new Token(TipoToken.TOKEN_IDENTIFICADOR, palabra + ":", numero, inicio + 1));
            return i + 1;
        }
        tokens.add(new Token(clasificarPalabra(palabra), palabra, numero, inicio + 1));
        return i;
    }

    private TipoToken clasificarPalabra(String palabra) {
        String mayus = palabra.toUpperCase();
        if (contiene(MNEMONICOS, mayus)) {
            return TipoToken.TOKEN_MNEMONICO;
        }
        if (Registro.buscar(mayus) != null) {
            return TipoToken.TOKEN_REGISTRO;
        }
        if (contiene(DIRECTIVAS, mayus)) {
            return TipoToken.TOKEN_DIRECTIVA;
        }
        return TipoToken.TOKEN_IDENTIFICADOR;
    }

    private int leerNumero(String texto, int inicio, int numero, List<Token> tokens) {
        int i = inicio;
        while (i < texto.length() && esCaracterDePalabra(texto.charAt(i))) {
            i++;
        }
        String lexema = texto.substring(inicio, i);
        TipoToken tipo = esNumeroValido(lexema) ? TipoToken.TOKEN_NUMERO : TipoToken.TOKEN_DESCONOCIDO;
        tokens.add(new Token(tipo, lexema, numero, inicio + 1));
        return i;
    }

    private int leerCaracter(String texto, int inicio, int numero, List<Token> tokens) {
        int cierre = texto.indexOf('\'', inicio + 1);
        if (cierre == -1) {
            tokens.add(new Token(TipoToken.TOKEN_DESCONOCIDO, texto.substring(inicio), numero, inicio + 1));
            return texto.length();
        }
        String lexema = texto.substring(inicio, cierre + 1);
        int largoContenido = cierre - inicio - 1;
        TipoToken tipo = (largoContenido == 1) ? TipoToken.TOKEN_NUMERO : TipoToken.TOKEN_DESCONOCIDO;
        tokens.add(new Token(tipo, lexema, numero, inicio + 1));
        return cierre + 1;
    }

    private int leerDirectivaPunto(String texto, int inicio, int numero, List<Token> tokens) {
        int i = inicio + 1;
        while (i < texto.length() && esCaracterDePalabra(texto.charAt(i))) {
            i++;
        }
        String lexema = texto.substring(inicio, i);
        TipoToken tipo = contiene(DIRECTIVAS_PUNTO, lexema.toUpperCase())
                ? TipoToken.TOKEN_DIRECTIVA
                : TipoToken.TOKEN_DESCONOCIDO;
        tokens.add(new Token(tipo, lexema, numero, inicio + 1));
        return i;
    }

    private boolean esNumeroValido(String lexema) {
        String s = lexema.toUpperCase();
        if (s.startsWith("0X")) {
            return s.length() > 2 && sonDigitosHex(s.substring(2));
        }
        if (s.endsWith("H")) {
            return s.length() > 1 && sonDigitosHex(s.substring(0, s.length() - 1));
        }
        if (s.endsWith("B")) {
            return s.length() > 1 && sonDigitosBinarios(s.substring(0, s.length() - 1));
        }
        return sonDigitosDecimales(s);
    }

    private boolean sonDigitosDecimales(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!esDigito(s.charAt(i))) {
                return false;
            }
        }
        return !s.isEmpty();
    }

    private boolean sonDigitosHex(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!(esDigito(c) || (c >= 'A' && c <= 'F'))) {
                return false;
            }
        }
        return !s.isEmpty();
    }

    private boolean sonDigitosBinarios(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '0' && c != '1') {
                return false;
            }
        }
        return !s.isEmpty();
    }

    private boolean esDigito(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean esLetra(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }

    private boolean esCaracterDePalabra(char c) {
        return esLetra(c) || esDigito(c) || c == '_';
    }

    private boolean contiene(String[] lista, String palabra) {
        for (String elemento : lista) {
            if (elemento.equals(palabra)) {
                return true;
            }
        }
        return false;
    }
}
