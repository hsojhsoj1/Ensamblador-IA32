package ensamblador;

/**
 * Constantes globales (Segunda Entrega, sección 3.1). En la Quinta Etapa los contadores
 * de código y datos empiezan en 0 (decisión D3) y la imagen cubre 64 KB desde 0 (D22).
 */
public final class Constantes {
    public static final int MAX_LINEA = 256;
    public static final int MAX_ETIQUETA = 32;
    public static final int MAX_OPERANDOS = 3;
    public static final int MAX_PREFIJOS = 4;
    public static final int MAX_BYTES_OPCODE = 3;
    public static final int MAX_BYTES_INSTR = 15;
    public static final int TAM_IMAGEN = 65536;
    public static final int DIR_BASE_IMAGEN = 0x00000000;
    public static final int DIR_CODIGO_INICIAL = 0x00000000;
    public static final int DIR_DATOS_INICIAL = 0x00000000;

    private Constantes() {
    }
}
