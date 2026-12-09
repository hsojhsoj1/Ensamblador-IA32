#!/bin/bash
# Compila el proyecto, ensambla los archivos de prueba y compara con NASM cuando está instalado.
set -u
cd "$(dirname "$0")"
javac -encoding UTF-8 -d out src/ensamblador/*.java src/ensamblador/modelo/*.java || exit 1
for f in ejemplo5 validos5 errores5 errores5_org solapa5 ejemplo4 seccion8 saltos5; do
  echo "== $f"
  java -cp out ensamblador.Main "pruebas/$f.asm" "pruebas/salida_$f.lst" "pruebas/salida_$f.hex"
  echo "   codigo de salida: $?"
done
if command -v nasm > /dev/null; then
  nasm -f bin pruebas/nasm/ejemplo5_nasm.asm -o pruebas/nasm/ejemplo5_nasm.bin
  nasm -f bin pruebas/nasm/validos5_nasm.asm -o pruebas/nasm/validos5_nasm.bin
  nasm -f bin -O0 pruebas/nasm/seccion8_nasm.asm -o pruebas/nasm/seccion8_nasm.bin
  nasm -f bin -O0 pruebas/nasm/saltos5_nasm.asm -o pruebas/nasm/saltos5_nasm.bin
  python3 pruebas/comparar_nasm.py pruebas/salida_ejemplo5.hex pruebas/nasm/ejemplo5_nasm.bin
  python3 pruebas/comparar_nasm.py pruebas/salida_validos5.hex pruebas/nasm/validos5_nasm.bin
  python3 pruebas/comparar_nasm.py pruebas/salida_seccion8.hex pruebas/nasm/seccion8_nasm.bin
  python3 pruebas/comparar_nasm.py pruebas/salida_saltos5.hex pruebas/nasm/saltos5_nasm.bin
else
  echo "NASM no instalado: se omite la comparación."
fi
