package ensamblador.modelo;

/**
 * Resultado de codificar una instrucción. Si un campo depende de una etiqueta
 * aún no definida, esos bytes van en 00 y se describe el pendiente:
 * posPendiente (desde el inicio de la instrucción), tamPendiente, si es relativo
 * y el símbolo. Si no hay pendiente, posPendiente vale -1.
 */
public record CodigoMaquina(byte[] bytes, int posPendiente, int tamPendiente,
                            boolean relativa, String simbolo) {

    /** Bytes en hexadecimal mayúsculas separados por espacios: "B8 0A 00 00 00". */
    public String hex() {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(String.format("%02X", b & 0xFF));
        }
        return sb.toString();
    }
}
