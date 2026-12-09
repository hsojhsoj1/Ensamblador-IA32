package ensamblador.modelo;

/** Causa de un ErrorEnsamblador (Segunda Entrega, sección 3.2). Cada valor lleva su mensaje. */
public enum CodigoError {
    OK("sin error"),
    ARCHIVO("no se pudo abrir o leer el archivo"),
    LINEA_LARGA("la línea excede el máximo de 256 caracteres"),
    SINTAXIS("error de sintaxis"),
    MNEMONICO_INVALIDO("mnemónico o directiva no reconocido"),
    OPERANDO_INVALIDO("operando inválido"),
    NUM_OPERANDOS("número de operandos incorrecto"),
    COMBINACION_INVALIDA("combinación de operandos no válida para la instrucción"),
    SIMBOLO_DUPLICADO("símbolo definido más de una vez"),
    SIMBOLO_NO_DEFINIDO("símbolo no definido"),
    FUERA_DE_RANGO("valor fuera de rango"),
    INSTRUCCION_LARGA("la instrucción excede 15 bytes"),
    NO_SOPORTADO("instrucción o combinación no soportada"),
    SOLAPAMIENTO("la dirección ya contiene bytes de otra instrucción o dato");

    private final String mensaje;

    CodigoError(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMensaje() {
        return mensaje;
    }
}
