package ensamblador.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Instrucción estructurada: mnemónico, operandos clasificados y línea de origen (D13). */
public class Instruccion {
    private final String mnemonico;
    private final int linea;
    private final List<Operando> operandos = new ArrayList<>();

    public Instruccion(String mnemonico, int linea) {
        this.mnemonico = mnemonico;
        this.linea = linea;
    }

    public void agregarOperando(Operando operando) {
        operandos.add(operando);
    }

    public String getMnemonico() { return mnemonico; }
    public int getLinea() { return linea; }

    public List<Operando> getOperandos() {
        return Collections.unmodifiableList(operandos);
    }
}
