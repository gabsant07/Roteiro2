import java.net.*;

/**
 * Parte B - Servidor UDP (sem conexao, sem garantia de entrega).
 *
 * Nao existe accept() nem conexao: o socket so fica escutando datagramas. Cada
 * pacote que chega ja traz o endereco e a porta de origem, e e por eles que a
 * resposta e devolvida - o servidor nao guarda estado de "quem esta conectado".
 */
public class ServidorUDP {

    // TODO(aluno): troque pelos DOIS ULTIMOS DIGITOS da sua matricula (secao 3.3 do roteiro).
    // Use o MESMO valor no ClienteUDP.java.
    static final int OFFSET = 0;

    public static void main(String[] args) throws Exception {
        int porta = 5001 + OFFSET;
        byte[] buffer = new byte[1024];

        try (DatagramSocket socket = new DatagramSocket(porta)) {
            System.out.println("[UDP] Servidor aguardando datagramas na porta " + porta + "...");

            while (true) {
                DatagramPacket pacoteRecebido = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacoteRecebido);

                String mensagem = new String(pacoteRecebido.getData(), 0, pacoteRecebido.getLength());
                System.out.println("[UDP] Recebido de " + pacoteRecebido.getAddress()
                        + ":" + pacoteRecebido.getPort() + " -> " + mensagem);

                String resposta = "Monitor responde: recebi sua mensagem -> \"" + mensagem + "\"";
                byte[] dadosResposta = resposta.getBytes();

                // O destino da resposta vem do proprio pacote recebido.
                DatagramPacket pacoteResposta = new DatagramPacket(
                        dadosResposta, dadosResposta.length,
                        pacoteRecebido.getAddress(), pacoteRecebido.getPort());
                socket.send(pacoteResposta);
            }
        }
    }
}
