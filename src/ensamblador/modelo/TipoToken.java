package ensamblador.modelo;

/** Clases de elementos léxicos que reconoce el Analizador (Tercera Entrega). */
public enum TipoToken {
    TOKEN_MNEMONICO("Mnemónico"),
    TOKEN_REGISTRO("Registro"),
    TOKEN_IDENTIFICADOR("Identificador / etiqueta"),
    TOKEN_NUMERO("Número"),
    TOKEN_COMA("Coma"),
    TOKEN_CORCHETE_ABRE("Corchete que abre"),
    TOKEN_CORCHETE_CIERRA("Corchete que cierra"),
    TOKEN_OPERADOR("Operador aritmético"),
    TOKEN_DIRECTIVA("Directiva"),
    TOKEN_COMENTARIO("Comentario"),
    TOKEN_FIN_LINEA("Fin de línea"),
    TOKEN_DESCONOCIDO("Desconocido");

    private final String descripcion;

    TipoToken(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
