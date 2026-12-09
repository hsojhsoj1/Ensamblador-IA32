; ejemplo5.asm - Quinta Etapa: ejemplo de la sección 2.6 con ORG 0
BITS 32
.code
ORG 0
INICIO: MOV EAX, 5            ; inmediato de 32 bits
MOV [VAR], EAX                ; VAR aún no definida: referencia absoluta
JE OTRO                       ; OTRO aún no definida: salto corto (rel8)
JMP FIN                       ; FIN aún no definida: salto largo (rel32)
OTRO: MOV EAX, 1
FIN: NOP
.data
ORG 0x20
VAR: DD 0
END
