package ensamblador.modelo;

/**
 * Forma de los operandos. Se obtiene uniendo las formas de cada operando
 * (R, IMM, M, ETQ) con guion bajo, por ejemplo R_IMM. Su uso principal es
 * construir mensajes de error; la codificación decide por el tipo de cada operando.
 */
public enum FormaInstruccion {
    NINGUNA,
    R, IMM, ETQ, M,
    R_R, R_IMM, R_ETQ, R_M,
    IMM_R, IMM_IMM, IMM_ETQ, IMM_M,
    ETQ_R, ETQ_IMM, ETQ_ETQ, ETQ_M,
    M_R, M_IMM, M_ETQ, M_M,
    INVALIDA
}
