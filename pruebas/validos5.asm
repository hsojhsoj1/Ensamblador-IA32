; validos5.asm - Quinta Etapa: registros de 8, 16 y 32 bits, saltos hacia atrás y adelante,
; EQU, DB/DW/DD, INT, PUSH/POP, CALL y directivas
BITS 32
.code
ORG 0
LIMITE EQU 3
INICIO: MOV EAX, 0            ; B8 00 00 00 00
CICLO: INC ECX                ; 41
ADD EAX, ECX                  ; 01 C8
CMP ECX, LIMITE               ; 81 F9 03 00 00 00 (LIMITE es constante)
JNE CICLO                     ; salto hacia atrás, rel8 = F5
MOV AL, 7                     ; B0 07 (registro de 8 bits)
MOV BX, 0x1234                ; 66 BB 34 12 (registro de 16 bits)
MOV AH, BL                    ; 88 DC (AH código 4, BL código 3)
ADD DX, CX                    ; 66 01 CA
PUSH EBP                      ; 55
POP EBP                       ; 5D
INT 0x80                      ; CD 80
CALL FIN                      ; salto hacia adelante, rel32
JE FIN                        ; salto hacia adelante, rel8
MOV ESP, 0FFh                 ; BC FF 00 00 00
FIN: RET                      ; C3
.data
ORG 0x40
TABLA DW 1, 2, 3
MSG: DB 'H', 'O', 'L'
VAR: DD 0x12345678
END
