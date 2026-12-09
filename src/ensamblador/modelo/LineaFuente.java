package ensamblador.modelo;

import java.util.ArrayList;
import java.util.List;

/** Una línea del archivo fuente (Segunda Entrega, sección 3.4). */
public class LineaFuente {
    private final int numero;
    private final String texto;
    private String etiqueta;
    private String mnemonico;
    private final List<String> operandos;
    private TipoLinea tipo;

    public LineaFuente(int numero, String texto) {
        this.numero = numero;
        this.texto = texto;
        this.etiqueta = "";
        this.mnemonico = "";
        this.operandos = new ArrayList<>();
        this.tipo = TipoLinea.SIN_CLASIFICAR;
    }

    public int getNumero() { return numero; }
    public String getTexto() { return texto; }
    public String getEtiqueta() { return etiqueta; }
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }
    public String getMnemonico() { return mnemonico; }
    public void setMnemonico(String mnemonico) { this.mnemonico = mnemonico; }
    public List<String> getOperandos() { return operandos; }
    public TipoLinea getTipo() { return tipo; }
    public void setTipo(TipoLinea tipo) { this.tipo = tipo; }

    @Override
    public String toString() {
        return numero + ": " + texto;
    }
}
