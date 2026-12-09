; saltos5.asm - Quinta Etapa: JL, JG, JLE y JGE hacia atrás y
; hacia adelante, y forma corta del acumulador con inmediato
BITS 32
.code
ORG 0
ARRIBA: CMP EAX, 10     ; 3D 0A 00 00 00 (acumulador)
JL ARRIBA               ; 7C F9, hacia atrás
JG ADELANTE             ; 7F 1E, hacia adelante
JLE ARRIBA              ; 7E F5, hacia atrás
JGE ADELANTE            ; 7D 1A, hacia adelante
ADD EAX, 5              ; 05 05 00 00 00
SUB AX, 2               ; 66 2D 02 00
AND AL, 0Fh             ; 24 0F
OR EAX, 1               ; 0D 01 00 00 00
XOR AL, 1               ; 34 01
CMP AL, 'A'             ; 3C 41
ADD EBX, 5              ; 81 C3 05 00 00 00 (forma general)
ADELANTE: RET           ; C3
END
