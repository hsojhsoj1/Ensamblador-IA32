"""Compara la salida del ensamblador (archivo .hex) con el binario generado por NASM (nasm -f bin)."""
import re
import sys


def leer_hex_ensamblador(ruta, tam):
    """Lee las líneas 'DIRECCION: BB BB ...' y devuelve un arreglo de 'tam' bytes (0 donde no hay datos)."""
    datos = bytearray(tam)
    with open(ruta, encoding="utf-8") as f:
        for linea in f:
            m = re.match(r"^([0-9A-Fa-f]{8}): (.*)$", linea.strip())
            if not m:
                continue
            base = int(m.group(1), 16)
            for i, tok in enumerate(m.group(2).split()):
                datos[base + i] = int(tok, 16)
    return datos


def main(hex_ensamblador, bin_nasm):
    with open(bin_nasm, "rb") as f:
        referencia = bytearray(f.read())
    propio = leer_hex_ensamblador(hex_ensamblador, len(referencia))
    if propio == referencia:
        print(f"COINCIDE: {len(referencia)} bytes idénticos ({hex_ensamblador} vs {bin_nasm})")
        return 0
    for i, (a, b) in enumerate(zip(propio, referencia)):
        if a != b:
            print(f"DIFERENCIA en {i:08X}: ensamblador={a:02X} nasm={b:02X}")
            break
    return 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1], sys.argv[2]))
