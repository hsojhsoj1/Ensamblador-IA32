package ensamblador.modelo;

/**
 * Un elemento léxico de una línea fuente (Tercera Entrega). Es un record porque
 * solo se crea y se consulta.
 */
public record Token(TipoToken tipo, String lexema, int numeroLinea, int columna) {

    /** Una etiqueta es un identificador que termina en dos puntos (INICIO:). */
    public boolean esEtiqueta() {
        return tipo == TipoToken.TOKEN_IDENTIFICADOR && lexema.endsWith(":");
    }
}
