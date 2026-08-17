import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;

/**
 * Parte D - Servidor WebSocket (mural de avisos em tempo real).
 *
 * Cada cliente entra por um handshake HTTP com "Upgrade: websocket"; a partir dai a
 * conexao TCP permanece aberta e vira full-duplex. Diferente do Multicast, o servidor
 * mantem a lista de conectados (getConnections()) e reenvia a mensagem um a um.
 */
public class MuralServidor extends WebSocketServer {

    // TODO(aluno): troque pelos DOIS ULTIMOS DIGITOS da sua matricula (secao 3.3 do roteiro).
    // Use o MESMO valor no MuralCliente.java.
    static final int OFFSET = 0;
    static final int PORTA = 8887 + OFFSET;

    public MuralServidor(int porta) {
        super(new InetSocketAddress(porta));
    }

    @Override
    public void onOpen(WebSocket conexao, ClientHandshake handshake) {
        System.out.println("[WebSocket] Novo aluno conectado: " + conexao.getRemoteSocketAddress()
                + " (total: " + getConnections().size() + ")");
        conexao.send("Bem-vindo(a) ao mural de avisos da turma!");
    }

    @Override
    public void onMessage(WebSocket conexao, String mensagem) {
        System.out.println("[WebSocket] Recebido: " + mensagem);

        // Broadcast manual: o servidor conhece cada destinatario e envia para todos.
        String avisoFormatado = "Aviso da turma: " + mensagem;
        for (WebSocket cliente : getConnections()) {
            cliente.send(avisoFormatado);
        }
    }

    @Override
    public void onClose(WebSocket conexao, int codigo, String motivo, boolean remoto) {
        System.out.println("[WebSocket] Aluno desconectado: " + conexao.getRemoteSocketAddress()
                + " (codigo " + codigo + ")");
    }

    @Override
    public void onError(WebSocket conexao, Exception ex) {
        ex.printStackTrace();
    }

    @Override
    public void onStart() {
        System.out.println("[WebSocket] Servidor do mural iniciado na porta " + PORTA + ".");
    }

    public static void main(String[] args) {
        MuralServidor servidor = new MuralServidor(PORTA);
        servidor.start();
    }
}
