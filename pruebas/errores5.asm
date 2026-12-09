; errores5.asm - Quinta Etapa: errores detectados por el ensamblador
BITS 32
FARF_SIN_DEFINIR_AQUI:
INICIO: MOV EAX, 1
INICIO: NOP                   ; SIMBOLO_DUPLICADO
JMP NOEXISTE                  ; SIMBOLO_NO_DEFINIDO (al final)
MOV AL, EAX                   ; COMBINACION_INVALIDA: tamaños distintos
MOV AX, 70000                 ; FUERA_DE_RANGO (16 bits)
ADD AL, 300                   ; FUERA_DE_RANGO (8 bits)
MOV 5, EAX                    ; COMBINACION_INVALIDA: destino inmediato
JE FARF                       ; FUERA_DE_RANGO: rel8 hacia adelante, demasiado lejos
LEJOS: NOP
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
DB 1, 2, 3
JE LEJOS                      ; FUERA_DE_RANGO: rel8 hacia atrás, demasiado lejos
FARF: RET
ROL EAX, 1                    ; MNEMONICO_INVALIDO
FOO                           ; MNEMONICO_INVALIDO
MOV EAX,                      ; SINTAXIS
MOV EAX, [NOEXISTE2]          ; SIMBOLO_NO_DEFINIDO
SIN_USO: NOP                  ; advertencia: etiqueta sin uso
END
