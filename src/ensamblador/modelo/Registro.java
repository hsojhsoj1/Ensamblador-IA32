package ensamblador.modelo;

/**
 * Registros de propósito general IA-32 de 32, 16 y 8 bits (decisión D18).
 * tamano es el ancho en bits y codigo el número de 3 bits usado en ModR/M,
 * SIB y opcodes tipo B8+r. Ej.: AH (8 bits, código 4) no colisiona con ESP (32 bits, código 4)
 * porque el tamaño forma parte de la identidad del registro.
 */
public enum Registro {
    EAX(32, 0), ECX(32, 1), EDX(32, 2), EBX(32, 3), ESP(32, 4), EBP(32, 5), ESI(32, 6), EDI(32, 7),
    AX(16, 0), CX(16, 1), DX(16, 2), BX(16, 3), SP(16, 4), BP(16, 5), SI(16, 6), DI(16, 7),
    AL(8, 0), CL(8, 1), DL(8, 2), BL(8, 3), AH(8, 4), CH(8, 5), DH(8, 6), BH(8, 7);

    private final int tamano;
    private final int codigo;

    Registro(int tamano, int codigo) {
        this.tamano = tamano;
        this.codigo = codigo;
    }

    public int getTamano() { return tamano; }
    public int getCodigo() { return codigo; }

    /** Busca un registro por nombre sin distinguir mayúsculas; null si no existe. */
    public static Registro buscar(String nombre) {
        for (Registro r : values()) {
            if (r.name().equalsIgnoreCase(nombre)) {
                return r;
            }
        }
        return null;
    }
}
