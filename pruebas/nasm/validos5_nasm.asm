; Equivalente en NASM de validos5.asm. strict dword evita la forma corta de CMP (83 /7 ib).
bits 32
org 0
limite equ 3
inicio: mov eax, 0
ciclo: inc ecx
add eax, ecx
cmp ecx, strict dword limite
jne short ciclo
mov al, 7
mov bx, 0x1234
mov ah, bl
add dx, cx
push ebp
pop ebp
int 0x80
call fin
je short fin
mov esp, 0FFh
fin: ret
times 0x40 - ($-$$) db 0
tabla dw 1, 2, 3
msg db "H", "O", "L"
var dd 0x12345678
