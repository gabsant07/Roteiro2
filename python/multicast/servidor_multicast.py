"""Parte C - Emissor Multicast.

O emissor nao entra no grupo: apenas envia datagramas para o endereco de grupo.
"""

import socket
import time

# TODO(aluno): troque pelos DOIS ULTIMOS DIGITOS da sua matricula (secao 3.3 do roteiro).
# OBRIGATORIO nesta parte: sem OFFSET voce recebe os avisos dos colegas da mesma rede.
OFFSET = 0

GRUPO_MULTICAST = "230.0.0.1"
PORTA = 4446 + OFFSET

# TTL = quantos roteadores o pacote pode atravessar. 1 = so a rede local;
# 2 permite um salto. Limita o alcance do trafego (Pergunta 2 da Parte C).
TTL = 2

sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM, socket.IPPROTO_UDP)
sock.setsockopt(socket.IPPROTO_IP, socket.IP_MULTICAST_TTL, TTL)

print(f"[Multicast] Enviando avisos para o grupo {GRUPO_MULTICAST}:{PORTA} (TTL={TTL})")

for contador in range(1, 6):
    mensagem = f"Aviso #{contador}: a aula comeca em {5 - contador} minuto(s)!"
    sock.sendto(mensagem.encode("utf-8"), (GRUPO_MULTICAST, PORTA))
    print(f"[Multicast] Enviado: {mensagem}")
    time.sleep(2)

sock.close()
print("[Multicast] Emissor encerrado.")
