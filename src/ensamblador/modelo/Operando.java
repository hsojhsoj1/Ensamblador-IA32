package ensamblador.modelo;

/**
 * Operando clasificado. Se crea con fábricas estáticas (decisión D14).
 * resuelto indica si el valor ya se conoce; si es false y tiene símbolo,
 * el valor se completará con backpatching.
 */
public class Operando {
    private final TipoOperando tipo;
    private final String valor;
    private final int tamano;
    private final long numero;
    private final Registro registro;
    private final String simbolo;
    private final boolean resuelto;

    private Operando(TipoOperando tipo, String valor, int tamano, long numero,
                     Registro registro, String simbolo, boolean resuelto) {
        this.tipo = tipo;
        this.valor = valor;
        this.tamano = tamano;
        this.numero = numero;
        this.registro = registro;
        this.simbolo = simbolo;
        this.resuelto = resuelto;
    }

    public static Operando registro(Registro reg) {
        return new Operando(TipoOperando.REGISTRO, reg.name(), reg.getTamano(), 0L, reg, null, true);
    }

    public static Operando inmediato(String texto, long numero) {
        return new Operando(TipoOperando.INMEDIATO, texto, 0, numero, null, null, true);
    }

    /** Etiqueta: si no está resuelta, numero no tiene significado todavía. */
    public static Operando etiqueta(String nombre, long direccion, boolean resuelto) {
        return new Operando(TipoOperando.ETIQUETA, nombre, 32, direccion, null, nombre, resuelto);
    }

    /** Memoria con forma compleja ([EBX+4]); aún no se codifica. */
    public static Operando memoria(String texto) {
        return new Operando(TipoOperando.MEMORIA, texto, 32, 0L, null, null, false);
    }

    /** Memoria con dirección numérica conocida, como [100]. */
    public static Operando memoriaDirecta(String texto, long direccion) {
        return new Operando(TipoOperando.MEMORIA, texto, 32, direccion, null, null, true);
    }

    /** Memoria con símbolo, como [VAR]. */
    public static Operando memoriaSimbolo(String texto, String nombre, long direccion, boolean resuelto) {
        return new Operando(TipoOperando.MEMORIA, texto, 32, direccion, null, nombre, resuelto);
    }

    public TipoOperando getTipo() { return tipo; }
    public String getValor() { return valor; }
    public int getTamano() { return tamano; }
    public long getNumero() { return numero; }
    public Registro getRegistro() { return registro; }
    public String getSimbolo() { return simbolo; }
    public boolean isResuelto() { return resuelto; }

    @Override
    public String toString() {
        return tipo + " " + valor;
    }
}
