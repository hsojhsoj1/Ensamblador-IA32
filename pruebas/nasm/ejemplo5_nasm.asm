; Equivalente en NASM de ejemplo5.asm. Cada salto usa el formato que implementa el ensamblador
; (short para rel8, near para rel32). NASM codificaría "mov [var], eax" como A3 (forma moffs);
; aquí se escribe la forma 89 /r con ModR/M 05 y disp32, que es la que usa nuestro ensamblador
; (ambas formas son válidas).
bits 32
org 0
inicio: mov eax, 5
db 0x89, 0x05
dd var
je short otro
jmp near fin
otro: mov eax, 1
fin: nop
times 0x20 - ($-$$) db 0
var: dd 0
