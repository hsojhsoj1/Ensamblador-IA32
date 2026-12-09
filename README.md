# Ensamblador IA-32 en Java - Quinta Etapa

Ensamblador de un subconjunto de IA-32 (x86 de 32 bits) escrito en Java 17.
Traduce un archivo fuente `.asm` a código máquina en hexadecimal y genera un listado.
Resuelve etiquetas hacia adelante y hacia atrás mediante backpatching.
No es un enlazador: no genera ejecutables del sistema operativo.

## Requisitos
- JDK 17 o superior (se usan `record` y `Map.ofEntries`).
- Opcional, para comparar: NASM 2.16 o superior.

## Compilación
    javac -encoding UTF-8 -d out src/ensamblador/*.java src/ensamblador/modelo/*.java

## Ejecución
    java -cp out ensamblador.Main <fuente.asm> [listado.lst] [objeto.hex]

- Sin listado, el listado va a la salida estándar.
- El código de salida es 0 si no hubo errores y 1 si los hubo.
- Los errores van a la salida de error con el formato `archivo:linea: error: mensaje (detalle)`.
- Las advertencias (etiquetas declaradas y nunca usadas) no cambian el código de salida.

## Pruebas
Ejecutar `bash ejecutar_pruebas.sh` desde la raíz del proyecto. El script compila,
ensambla cada archivo de `pruebas/` y compara los bytes de `ejemplo5`, `validos5`, `seccion8` y `saltos5` con NASM.

| Archivo | Qué prueba |
|---|---|
| pruebas/ejemplo5.asm | Ejemplo de la sección 2.6 de la Segunda Entrega, con ORG 0: referencia absoluta, salto corto y salto largo hacia adelante. |
| pruebas/validos5.asm | Registros de 8, 16 y 32 bits, saltos hacia atrás y hacia adelante, EQU, DB/DW/DD, INT, PUSH/POP, CALL. |
| pruebas/errores5.asm | Duplicados, símbolos no definidos, tamaños incompatibles, rangos, saltos fuera de rango, mnemónicos inválidos, sintaxis y etiquetas sin uso. |
| pruebas/errores5_org.asm | ORG fuera de la imagen de 64 KB. |
| pruebas/solapa5.asm | Datos sin ORG que se superponen con el código (SOLAPAMIENTO). |
| pruebas/ejemplo4.asm | Regresión de la Cuarta Etapa (MOV, ADD y SUB). |
| pruebas/seccion8.asm | Ejemplo de la sección 8 del enunciado de la Quinta Etapa; se compara con `nasm -f bin -O0`. |
| pruebas/saltos5.asm | JL, JG, JLE y JGE hacia atrás y hacia adelante, y forma corta del acumulador (AL, AX, EAX) con inmediato. |
| pruebas/nasm/ | Equivalentes en NASM y `comparar_nasm.py` para la comparación de bytes. |

## Módulos
- Main: punto de entrada; solo invoca a Ensamblador.ensamblar().
- Ensamblador: módulo de control; registra etiquetas, ejecuta directivas, codifica, resuelve referencias y escribe las salidas.
- Archivos: lectura del archivo fuente (UTF-8, máximo 256 caracteres por línea).
- Analizador: análisis léxico (tokens con tipo, lexema, línea y columna).
- AnalizadorSintactico: agrupa los tokens en una Instruccion y clasifica sus operandos.
- Codificador: convierte una instrucción en bytes IA-32 (MOV, ADD, SUB, CMP, AND, OR, XOR, INC, DEC, PUSH, POP, JMP, CALL, JE, JNE, JL, JG, JLE, JGE, RET, NOP, INT).
  Con AL, AX o EAX e inmediato usa la forma corta del acumulador (04/05, 2C/2D, 3C/3D, 24/25, 0C/0D, 34/35).
- Conversion: literales, forma de los operandos y verificación de rangos.
- TablaSimbolos, TablaReferencias, Objeto: tabla de símbolos, referencias pendientes e imagen de 64 KB.
- Errores y ErrorEnsamblador: mensajes y excepciones.

## Limitaciones
- La imagen del código objeto cubre 64 KB desde la dirección 0. Un ORG fuera de ese rango se reporta como FUERA_DE_RANGO.
- Las formas con memoria complejas ([EBX+4], [EAX+ECX*4+8]) se reconocen pero no se codifican (NO_SOPORTADO).
- Los saltos condicionales implementados son JE, JNE, JL, JG, JLE y JGE, todos en su forma rel8 (-128 a 127 bytes).
- MOV entre AL, AX o EAX y memoria directa usa 88-8B con ModR/M; NASM usa A0-A3. Ambas formas son válidas.
- Las etiquetas de instrucciones llevan dos puntos (INICIO:). Las de DB, DW, DD y EQU pueden omitirlos.
- Un EQU debe declararse antes de usarse; si se usa antes, se trata como etiqueta.
