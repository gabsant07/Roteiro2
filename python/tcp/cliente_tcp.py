"""Parte A - Cliente TCP.

connect() ja dispara o handshake. Sem servidor no ar, levanta ConnectionRefusedError
imediatamente - contraste direto com o cliente UDP da Parte B.
"""

import socket

# TODO(aluno): use o MESMO OFFSET configurado no servidor_tcp.py (secao 3.3 do roteiro).
OFFSET = 0

HOST = "localhost"
PORTA = 5000 + OFFSET

with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as cliente:
    cliente.connect((HOST, PORTA))
    print(f"[TCP] Conectado ao servidor na porta {PORTA}.")
    print("[TCP] Digite 'hora' para pedir o horario do servidor, ou 'sair' para encerrar.")

    # makefile("r") permite ler a resposta linha a linha, como o BufferedReader do Java.
    arquivo = cliente.makefile("r")

    while True:
        mensagem = input("> ")
        cliente.sendall((mensagem + "\n").encode("utf-8"))
        print(arquivo.readline().strip())

        if mensagem.lower() == "sair":
            break
