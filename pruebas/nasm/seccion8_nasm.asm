; Equivalente en NASM de seccion8.asm (ejemplo de la sección 8 del enunciado).
; Se ensambla con nasm -f bin -O0, como indica la nota del enunciado.
bits 32
org 0
inicio:
  mov eax, 0
  jmp fin
  mov eax, 10
  add eax, 5
fin:
  mov ebx, eax
