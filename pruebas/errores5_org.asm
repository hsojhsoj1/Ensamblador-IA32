; errores5_org.asm - Quinta Etapa: ORG fuera de la imagen y solapamiento
BITS 32
.code
ORG 00401000h                 ; FUERA_DE_RANGO: la imagen cubre 64 KB desde 0
MOV EAX, 1
.data
DW 1, 2                       ; el contador de datos empieza en 0: solapa el código
END
