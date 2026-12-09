package ensamblador;

import ensamblador.modelo.CodigoError;
import ensamblador.modelo.CodigoMaquina;
import ensamblador.modelo.Operando;
import ensamblador.modelo.Registro;
import ensamblador.modelo.TipoOperando;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Codificación de instrucciones a bytes IA-32 (Cuarta Etapa, D12; ampliada en la Quinta).
 * Recibe el mnemónico, los operandos ya resueltos y la dirección de la instrucción.
 * No lee tokens, no escribe archivos y no modifica tablas.
 *
 * Tamaño: el tamaño del registro decide la codificación (8 bits: opcodes pares;
 * 16 bits: prefijo 66; 32 bits: forma base). Los campos que dependen de una etiqueta
 * no resuelta se dejan en 00 y se describen en el CodigoMaquina (backpatching).
 */
public final class Codificador {

    private static final Set<String> SOPORTADAS = Set.of("MOV", "ADD", "SUB", "CMP", "AND", "OR", "XOR",
            "INC", "DEC", "PUSH", "POP", "JMP", "CALL", "JE", "JNE", "JL", "JG", "JLE", "JGE", "RET", "NOP", "INT");

    /** Opcode base de la forma r/m, reg (decisión D21). */
    private static final Map<String, Integer> ALU_BASE = Map.of(
            "ADD", 0x00, "OR", 0x08, "AND", 0x20, "SUB", 0x28, "XOR", 0x30, "CMP", 0x38);

    /** Dígito /n del campo reg en la forma 80/81 con inmediato. */
    private static final Map<String, Integer> ALU_DIGITO = Map.of(
            "ADD", 0, "OR", 1, "AND", 4, "SUB", 5, "XOR", 6, "CMP", 7);

    /** Opcode de los saltos condicionales cortos rel8 (decisión D26). */
    private static final Map<String, Integer> SALTO_CORTO = Map.of(
            "JE", 0x74, "JNE", 0x75, "JL", 0x7C, "JGE", 0x7D, "JLE", 0x7E, "JG", 0x7F);

    private Codificador() {
    }

    public static CodigoMaquina codificar(String mnem, List<Operando> ops, long dir, int linea)
            throws ErrorEnsamblador {
        if (!SOPORTADAS.contains(mnem)) {
            throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO,
                    "la instrucción " + mnem + " aún no se codifica", linea);
        }
        if (ops.size() == 2 && ops.get(0).getTipo() == TipoOperando.INMEDIATO) {
            throw new ErrorEnsamblador(CodigoError.COMBINACION_INVALIDA,
                    "el destino no puede ser un valor inmediato", linea);
        }
        Partes p = new Partes();
        switch (mnem) {
            case "RET":
                p.add(0xC3);
                break;
            case "NOP":
                p.add(0x90);
                break;
            case "INT":
                codificarInt(ops.get(0), p, linea);
                break;
            case "INC":
            case "DEC":
                codificarIncDec(mnem, ops.get(0), p, linea);
                break;
            case "PUSH":
            case "POP":
                codificarPushPop(mnem, ops.get(0), p, linea);
                break;
            case "JMP":
            case "CALL":
                codificarSaltoLargo(mnem, ops.get(0), dir, p, linea);
                break;
            case "JE":
            case "JNE":
            case "JL":
            case "JG":
            case "JLE":
            case "JGE":
                codificarSaltoCorto(mnem, ops.get(0), dir, p, linea);
                break;
            case "MOV":
                codificarMov(ops.get(0), ops.get(1), p, linea);
                break;
            default:
                codificarBinaria(mnem, ops.get(0), ops.get(1), p, linea);
                break;
        }
        return p.construir();
    }

    private static void codificarInt(Operando op, Partes p, int linea) throws ErrorEnsamblador {
        if (op.getTipo() != TipoOperando.INMEDIATO) {
            throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO, "INT solo acepta un valor inmediato", linea);
        }
        if (op.getNumero() < 0 || op.getNumero() > 255) {
            throw new ErrorEnsamblador(CodigoError.FUERA_DE_RANGO, "INT admite valores de 0 a 255", linea);
        }
        p.add(0xCD);
        p.add((int) op.getNumero());
    }

    private static void codificarIncDec(String mnem, Operando op, Partes p, int linea) throws ErrorEnsamblador {
        if (op.getTipo() != TipoOperando.REGISTRO) {
            throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO, mnem + " solo acepta un registro en esta etapa", linea);
        }
        Registro r = op.getRegistro();
        boolean inc = mnem.equals("INC");
        if (r.getTamano() == 8) {
            p.add(0xFE);
            p.add(construirModrm(3, inc ? 0 : 1, r.getCodigo()));
            return;
        }
        prefijoTamano(r.getTamano(), p);
        p.add((inc ? 0x40 : 0x48) + r.getCodigo());
    }

    private static void codificarPushPop(String mnem, Operando op, Partes p, int linea) throws ErrorEnsamblador {
        if (op.getTipo() != TipoOperando.REGISTRO) {
            throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO, mnem + " solo acepta un registro en esta etapa", linea);
        }
        Registro r = op.getRegistro();
        if (r.getTamano() == 8) {
            throw new ErrorEnsamblador(CodigoError.COMBINACION_INVALIDA, mnem + " no acepta registros de 8 bits", linea);
        }
        prefijoTamano(r.getTamano(), p);
        p.add((mnem.equals("PUSH") ? 0x50 : 0x58) + r.getCodigo());
    }

    /** JMP rel32 (E9) y CALL rel32 (E8). El desplazamiento es destino - (dir + 5). */
    private static void codificarSaltoLargo(String mnem, Operando op, long dir, Partes p, int linea)
            throws ErrorEnsamblador {
        if (op.getTipo() != TipoOperando.ETIQUETA) {
            throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO, mnem + " solo acepta una etiqueta en esta etapa", linea);
        }
        int longitud = 5;
        p.add(mnem.equals("JMP") ? 0xE9 : 0xE8);
        if (op.isResuelto()) {
            long rel = op.getNumero() - (dir + longitud);
            Conversion.verificarRelativo(rel, 4, linea);
            p.addValor(rel, 4);
        } else {
            p.pendiente(op.getSimbolo(), 4, true);
        }
    }

    /** JE, JNE, JL, JG, JLE y JGE rel8 (opcode en SALTO_CORTO). El desplazamiento es destino - (dir + 2). */
    private static void codificarSaltoCorto(String mnem, Operando op, long dir, Partes p, int linea)
            throws ErrorEnsamblador {
        if (op.getTipo() != TipoOperando.ETIQUETA) {
            throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO, mnem + " solo acepta una etiqueta en esta etapa", linea);
        }
        int longitud = 2;
        p.add(SALTO_CORTO.get(mnem));
        if (op.isResuelto()) {
            long rel = op.getNumero() - (dir + longitud);
            Conversion.verificarRelativo(rel, 1, linea);
            p.addValor(rel, 1);
        } else {
            p.pendiente(op.getSimbolo(), 1, true);
        }
    }

    /** MOV con registro e inmediato (B0+r / B8+r) o con etiqueta (B8+r, dirección absoluta). */
    private static void codificarMov(Operando dst, Operando src, Partes p, int linea) throws ErrorEnsamblador {
        if (dst.getTipo() == TipoOperando.REGISTRO) {
            Registro r = dst.getRegistro();
            int n = r.getTamano() / 8;
            if (src.getTipo() == TipoOperando.INMEDIATO) {
                Conversion.verificarRango(src.getNumero(), n, linea);
                prefijoTamano(r.getTamano(), p);
                p.add((n == 1 ? 0xB0 : 0xB8) + r.getCodigo());
                p.addValor(src.getNumero(), n);
                return;
            }
            if (src.getTipo() == TipoOperando.ETIQUETA) {
                if (n != 4) {
                    throw new ErrorEnsamblador(CodigoError.COMBINACION_INVALIDA,
                            "solo MOV con registro de 32 bits acepta una etiqueta", linea);
                }
                p.add(0xB8 + r.getCodigo());
                if (src.isResuelto()) {
                    Conversion.verificarRango(src.getNumero(), 4, linea);
                    p.addValor(src.getNumero(), 4);
                } else {
                    p.pendiente(src.getSimbolo(), 4, false);
                }
                return;
            }
        }
        codificarBinaria("MOV", dst, src, p, linea);
    }

    /** ADD, SUB, CMP, AND, OR, XOR y MOV en formas registro-registro, registro-inmediato y con memoria directa. */
    private static void codificarBinaria(String mnem, Operando dst, Operando src, Partes p, int linea)
            throws ErrorEnsamblador {
        boolean mov = mnem.equals("MOV");
        if (dst.getTipo() == TipoOperando.REGISTRO && src.getTipo() == TipoOperando.REGISTRO) {
            int t = dst.getRegistro().getTamano();
            if (src.getRegistro().getTamano() != t) {
                throw new ErrorEnsamblador(CodigoError.COMBINACION_INVALIDA,
                        "los registros deben tener el mismo tamaño: " + dst.getValor() + " y " + src.getValor(), linea);
            }
            prefijoTamano(t, p);
            int op = mov ? 0x88 : ALU_BASE.get(mnem);
            p.add(op + (t == 8 ? 0 : 1));
            p.add(construirModrm(3, src.getRegistro().getCodigo(), dst.getRegistro().getCodigo()));
            return;
        }
        if (!mov && dst.getTipo() == TipoOperando.REGISTRO && src.getTipo() == TipoOperando.INMEDIATO) {
            Registro r = dst.getRegistro();
            int n = r.getTamano() / 8;
            Conversion.verificarRango(src.getNumero(), n, linea);
            prefijoTamano(r.getTamano(), p);
            if (r.getCodigo() == 0) {
                // AL, AX o EAX: forma corta del acumulador, sin ModR/M (decisión D25).
                p.add(ALU_BASE.get(mnem) + (n == 1 ? 4 : 5));
            } else {
                p.add(n == 1 ? 0x80 : 0x81);
                p.add(construirModrm(3, ALU_DIGITO.get(mnem), r.getCodigo()));
            }
            p.addValor(src.getNumero(), n);
            return;
        }
        if (dst.getTipo() == TipoOperando.REGISTRO && src.getTipo() == TipoOperando.MEMORIA) {
            Registro r = dst.getRegistro();
            int t = r.getTamano();
            prefijoTamano(t, p);
            int op = mov ? (t == 8 ? 0x8A : 0x8B) : ALU_BASE.get(mnem) + (t == 8 ? 2 : 3);
            p.add(op);
            codificarMemoriaDirecta(src, r.getCodigo(), p, linea);
            return;
        }
        if (dst.getTipo() == TipoOperando.MEMORIA && src.getTipo() == TipoOperando.REGISTRO) {
            Registro r = src.getRegistro();
            int t = r.getTamano();
            prefijoTamano(t, p);
            int op = mov ? (t == 8 ? 0x88 : 0x89) : ALU_BASE.get(mnem) + (t == 8 ? 0 : 1);
            p.add(op);
            codificarMemoriaDirecta(dst, r.getCodigo(), p, linea);
            return;
        }
        throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO,
                "la forma " + Conversion.formaOperandos(List.of(dst, src)) + " de " + mnem + " aún no se codifica", linea);
    }

    /** Memoria directa: ModR/M 00 reg 101 seguido de disp32 (dirección absoluta). */
    private static void codificarMemoriaDirecta(Operando m, int reg, Partes p, int linea) throws ErrorEnsamblador {
        if (m.getSimbolo() == null && !m.isResuelto()) {
            throw new ErrorEnsamblador(CodigoError.NO_SOPORTADO,
                    "las direcciones con registros o expresiones aún no se codifican", linea);
        }
        p.add(construirModrm(0, reg, 5));
        if (m.isResuelto()) {
            Conversion.verificarRango(m.getNumero(), 4, linea);
            p.addValor(m.getNumero(), 4);
        } else {
            p.pendiente(m.getSimbolo(), 4, false);
        }
    }

    /** Prefijo 66H para operandos de 16 bits (IA-32 en modo de 32 bits). */
    private static void prefijoTamano(int tamano, Partes p) {
        if (tamano == 16) {
            p.add(0x66);
        }
    }

    /** ModR/M = (mod << 6) | (reg << 3) | rm. */
    public static int construirModrm(int mod, int reg, int rm) {
        return (mod << 6) | (reg << 3) | rm;
    }

    /** Acumula los bytes y registra el campo pendiente, si existe. */
    private static final class Partes {
        private final List<Integer> bytes = new ArrayList<>();
        private int posPendiente = -1;
        private int tamPendiente = 0;
        private boolean relativa = false;
        private String simbolo = null;

        void add(int b) {
            bytes.add(b & 0xFF);
        }

        void addValor(long v, int n) {
            for (int i = 0; i < n; i++) {
                add((int) ((v >>> (8 * i)) & 0xFF));
            }
        }

        void pendiente(String nombre, int n, boolean rel) {
            posPendiente = bytes.size();
            tamPendiente = n;
            relativa = rel;
            simbolo = nombre;
            addValor(0, n);
        }

        CodigoMaquina construir() {
            byte[] b = new byte[bytes.size()];
            for (int i = 0; i < b.length; i++) {
                b[i] = (byte) bytes.get(i).intValue();
            }
            return new CodigoMaquina(b, posPendiente, tamPendiente, relativa, simbolo);
        }
    }
}
