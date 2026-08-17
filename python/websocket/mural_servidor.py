"""Parte D - Servidor WebSocket em Python (mural de avisos em tempo real).

Requer a biblioteca websockets:  pip install websockets

Diferente do Multicast, o servidor mantem explicitamente o conjunto de conexoes
abertas e reenvia a mensagem para cada uma delas.
"""

import asyncio
import websockets

# TODO(aluno): troque pelos DOIS ULTIMOS DIGITOS da sua matricula (secao 3.3 do roteiro).
# Use o MESMO valor no mural_cliente.py.
OFFSET = 0
PORTA = 8888 + OFFSET

clientes_conectados = set()


async def tratar_conexao(websocket):
    """Executa uma vez por cliente conectado, e vive enquanto a conexao existir."""
    clientes_conectados.add(websocket)
    print(f"[WebSocket] Novo aluno conectado. Total: {len(clientes_conectados)}")

    await websocket.send("Bem-vindo(a) ao mural de avisos da turma!")

    try:
        # O laco async for termina sozinho quando o cliente fecha a conexao.
        async for mensagem in websocket:
            print(f"[WebSocket] Recebido: {mensagem}")
            aviso_formatado = f"Aviso da turma: {mensagem}"
            websockets.broadcast(clientes_conectados, aviso_formatado)
    except websockets.exceptions.ConnectionClosed:
        pass
    finally:
        clientes_conectados.discard(websocket)
        print(f"[WebSocket] Aluno desconectado. Total: {len(clientes_conectados)}")


async def main():
    print(f"[WebSocket] Servidor do mural iniciado na porta {PORTA}.")
    async with websockets.serve(tratar_conexao, "0.0.0.0", PORTA):
        await asyncio.Future()  # mantem o servidor rodando indefinidamente


asyncio.run(main())
