"""Parte B - Cliente UDP.

sendto() nunca falha por "servidor desligado": o datagrama e entregue ao sistema
operacional e a funcao retorna. Quem trava e o recvfrom() seguinte, aguardando uma
resposta que nao vem (Pergunta 1 da Parte B).
"""

import socket

# TODO(aluno): use o MESMO OFFSET configurado no servidor_udp.py (secao 3.3 do roteiro).
OFFSET = 0

HOST = "localhost"
PORTA = 5001 + OFFSET

with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as cliente:
    print(f"[UDP] Pronto para enviar na porta {PORTA}. Digite 'sair' para encerrar.")

    while True:
        mensagem = input("> ")
        cliente.sendto(mensagem.encode("utf-8"), (HOST, PORTA))

        if mensagem.lower() == "sair":
            break

        dados, _ = cliente.recvfrom(1024)
        print(dados.decode("utf-8"))
