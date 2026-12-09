; solapa5.asm - Quinta Etapa: los datos sin ORG empiezan en 0 y solapan el código
BITS 32
.code
MOV EAX, 1
.data
DW 1, 2
END
