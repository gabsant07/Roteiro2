"""Parte D - Cliente WebSocket em Python.

Requer a biblioteca websockets:  pip install websockets

Duas tarefas rodam ao mesmo tempo: uma escuta o servidor, outra le o teclado.
E essa simultaneidade que caracteriza o full-duplex - nao ha "vez" de falar.
"""

import asyncio
import websockets

# TODO(aluno): use o MESMO OFFSET configurado no mural_servidor.py (secao 3.3 do roteiro).
OFFSET = 0
PORTA = 8888 + OFFSET


async def escutar(websocket):
    """Imprime tudo que chega do servidor, sem bloquear o envio."""
    async for mensagem in websocket:
        print(f"\n{mensagem}")
        print("> ", end="", flush=True)


async def main():
    uri = f"ws://localhost:{PORTA}"

    async with websockets.connect(uri) as websocket:
        print(f"[WebSocket] Conectado ao mural na porta {PORTA}. Digite 'sair' para encerrar.")
        tarefa_escuta = asyncio.create_task(escutar(websocket))

        # input() e bloqueante: roda em uma thread separada para nao travar o event loop.
        loop = asyncio.get_running_loop()
        while True:
            mensagem = await loop.run_in_executor(None, input, "> ")
            if mensagem.lower() == "sair":
                break
            await websocket.send(mensagem)

        tarefa_escuta.cancel()


asyncio.run(main())
