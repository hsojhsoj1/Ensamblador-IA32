; Equivalente en NASM de saltos5.asm. Los saltos usan short (rel8) como el ensamblador,
; y -O0 evita la forma corta 83 /0 ib en ADD EBX, 5.
bits 32
org 0
arriba: cmp eax, 10
jl short arriba
jg short adelante
jle short arriba
jge short adelante
add eax, 5
sub ax, 2
and al, 0Fh
or eax, 1
xor al, 1
cmp al, 'A'
add ebx, 5
adelante: ret
