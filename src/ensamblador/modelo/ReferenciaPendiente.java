package ensamblador.modelo;

/**
 * Referencia hacia adelante o absoluta que debe completarse al final (Quinta Etapa, sección 4).
 * posicion es la dirección donde van los bytes; direccionSiguiente es la dirección de la
 * instrucción siguiente (base para los saltos relativos); tamano es 1 o 4 bytes.
 */
public class ReferenciaPendiente {
    private final String simbolo;
    private final int posicion;
    private final long direccionSiguiente;
    private final int tamano;
    private final boolean relativa;
    private final int numeroLinea;
    private boolean resuelta;

    public ReferenciaPendiente(String simbolo, int posicion, long direccionSiguiente,
                               int tamano, boolean relativa, int numeroLinea) {
        this.simbolo = simbolo;
        this.posicion = posicion;
        this.direccionSiguiente = direccionSiguiente;
        this.tamano = tamano;
        this.relativa = relativa;
        this.numeroLinea = numeroLinea;
        this.resuelta = false;
    }

    public String getSimbolo() { return simbolo; }
    public int getPosicion() { return posicion; }
    public long getDireccionSiguiente() { return direccionSiguiente; }
    public int getTamano() { return tamano; }
    public boolean isRelativa() { return relativa; }
    public int getNumeroLinea() { return numeroLinea; }
    public boolean isResuelta() { return resuelta; }
    public void setResuelta(boolean resuelta) { this.resuelta = resuelta; }
}
