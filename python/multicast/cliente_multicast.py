"""Parte C - Receptor Multicast.

Alem do bind na porta, e preciso pedir a entrada no grupo com IP_ADD_MEMBERSHIP.
"""

import socket
import struct

# TODO(aluno): use o MESMO OFFSET configurado no servidor_multicast.py (secao 3.3 do roteiro).
OFFSET = 0

GRUPO_MULTICAST = "230.0.0.1"
PORTA = 4446 + OFFSET

sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM, socket.IPPROTO_UDP)

# SO_REUSEADDR permite abrir VARIOS clientes na mesma porta, na mesma maquina -
# necessario para o teste com dois receptores simultaneos (tarefa 6.6.1).
sock.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)

# No Windows o SO_REUSEADDR acima ja basta. Em macOS/Linux e preciso tambem o
# SO_REUSEPORT, senao o segundo cliente falha com "Address already in use".
if hasattr(socket, "SO_REUSEPORT"):
    sock.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEPORT, 1)

sock.bind(("", PORTA))

# Estrutura ip_mreq: endereco do grupo (4 bytes) + interface local (INADDR_ANY = o SO escolhe).
grupo = socket.inet_aton(GRUPO_MULTICAST)
solicitacao_membro = struct.pack("4sL", grupo, socket.INADDR_ANY)
sock.setsockopt(socket.IPPROTO_IP, socket.IP_ADD_MEMBERSHIP, solicitacao_membro)

print(f"[Multicast] Inscrito no grupo {GRUPO_MULTICAST}:{PORTA}. Aguardando avisos...")

while True:
    dados, endereco = sock.recvfrom(1024)
    print(f"[Multicast] Recebido: {dados.decode('utf-8')}")
