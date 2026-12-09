package ensamblador.modelo;

/**
 * Entrada de la tabla de símbolos (Quinta Etapa, sección 3).
 * definida = false significa que el nombre se usó antes de declararse.
 * constante = true para los nombres de EQU (su valor está en direccion).
 */
public class Simbolo {
    private final String nombre;
    private long direccion;
    private boolean definida;
    private boolean usada;
    private boolean constante;
    private int lineaDefinicion;

    public Simbolo(String nombre, long direccion, boolean definida, boolean constante, int linea) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.definida = definida;
        this.constante = constante;
        this.lineaDefinicion = linea;
        this.usada = false;
    }

    /** Marca la etiqueta como definida en una dirección. */
    public void definir(long dir, int linea) {
        this.direccion = dir;
        this.definida = true;
        this.constante = false;
        this.lineaDefinicion = linea;
    }

    /** Marca el nombre como constante (EQU) con su valor. */
    public void definirConstante(long valor, int linea) {
        this.direccion = valor;
        this.definida = true;
        this.constante = true;
        this.lineaDefinicion = linea;
    }

    public String getNombre() { return nombre; }
    public long getDireccion() { return direccion; }
    public void setDireccion(long direccion) { this.direccion = direccion; }
    public boolean isDefinida() { return definida; }
    public boolean isUsada() { return usada; }
    public void setUsada(boolean usada) { this.usada = usada; }
    public boolean isConstante() { return constante; }
    public int getLineaDefinicion() { return lineaDefinicion; }
}
