package ensamblador;

import ensamblador.modelo.ReferenciaPendiente;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Tabla de referencias pendientes (tabla de referencias cruzadas), Quinta Etapa sección 4. */
public final class TablaReferencias {

    private final List<ReferenciaPendiente> lista = new ArrayList<>();

    public void agregar(ReferenciaPendiente referencia) {
        lista.add(referencia);
    }

    public int cantidad() {
        return lista.size();
    }

    public ReferenciaPendiente obtener(int indice) {
        return lista.get(indice);
    }

    public List<ReferenciaPendiente> lista() {
        return Collections.unmodifiableList(lista);
    }
}
