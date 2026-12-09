package ensamblador;

import ensamblador.modelo.CodigoError;

/**
 * Excepción de los módulos de bajo nivel (decisión D7). Lleva el código, un detalle
 * y el número de línea si se conoce (0 = no aplica).
 */
public class ErrorEnsamblador extends Exception {
    private static final long serialVersionUID = 1L;

    private final CodigoError codigo;
    private final String detalle;
    private final int numeroLinea;

    public ErrorEnsamblador(CodigoError codigo, String detalle) {
        this(codigo, detalle, 0);
    }

    public ErrorEnsamblador(CodigoError codigo, String detalle, int numeroLinea) {
        super(codigo.getMensaje() + (detalle != null ? " (" + detalle + ")" : ""));
        this.codigo = codigo;
        this.detalle = detalle;
        this.numeroLinea = numeroLinea;
    }

    public CodigoError getCodigo() { return codigo; }
    public String getDetalle() { return detalle; }
    public int getNumeroLinea() { return numeroLinea; }
}
