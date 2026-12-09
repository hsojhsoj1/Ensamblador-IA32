package ensamblador;

import ensamblador.modelo.Simbolo;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Tabla de símbolos (Quinta Etapa, sección 3). Las claves se guardan en mayúsculas,
 * por lo que la búsqueda no distingue mayúsculas. Un símbolo usado antes de su
 * definición queda como no definido hasta que aparece su declaración.
 */
public final class TablaSimbolos {

    private final Map<String, Simbolo> tabla = new LinkedHashMap<>();

    public boolean existe(String nombre) {
        return tabla.containsKey(nombre.toUpperCase());
    }

    public Optional<Simbolo> buscar(String nombre) {
        return Optional.ofNullable(tabla.get(nombre.toUpperCase()));
    }

    /** Devuelve el símbolo; si no existe, lo crea como no definido. */
    public Simbolo buscarOCrear(String nombre, int linea) {
        String clave = nombre.toUpperCase();
        Simbolo s = tabla.get(clave);
        if (s == null) {
            s = new Simbolo(nombre, 0, false, false, linea);
            tabla.put(clave, s);
        }
        return s;
    }

    public Collection<Simbolo> todos() {
        return tabla.values();
    }

    public int cantidad() {
        return tabla.size();
    }
}
