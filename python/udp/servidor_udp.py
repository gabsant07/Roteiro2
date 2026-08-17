"""Parte B - Servidor UDP (sem conexao, sem garantia de entrega).

Sem listen() e sem accept(): recvfrom() devolve os dados junto com o endereco de
origem, e e para esse endereco que a resposta e enviada.
"""

import socket

# TODO(aluno): troque pelos DOIS ULTIMOS DIGITOS da sua matricula (secao 3.3 do roteiro).
# Use o MESMO valor no cliente_udp.py.
OFFSET = 0

HOST = "0.0.0.0"
PORTA = 5001 + OFFSET

with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as servidor:
    servidor.bind((HOST, PORTA))
    print(f"[UDP] Servidor aguardando datagramas na porta {PORTA}...")

    while True:
        dados, endereco_cliente = servidor.recvfrom(1024)
        mensagem = dados.decode("utf-8")
        print(f"[UDP] Recebido de {endereco_cliente}: {mensagem}")

        resposta = f'Monitor responde: recebi sua mensagem -> "{mensagem}"'
        servidor.sendto(resposta.encode("utf-8"), endereco_cliente)
