import java.io.IOException;
import java.net.*;

/**
 * Parte C - Receptor Multicast.
 *
 * Diferente do UDP comum, aqui e preciso pedir para entrar no grupo (joinGroup).
 * So depois disso a placa de rede passa a aceitar os pacotes enderecados ao grupo.
 */
public class ClienteMulticast {

    // TODO(aluno): use o MESMO OFFSET configurado no ServidorMulticast.java (secao 3.3 do roteiro).
    static final int OFFSET = 0;

    public static void main(String[] args) throws IOException {
        String grupoMulticast = "230.0.0.1";
        int porta = 4446 + OFFSET;

        try (MulticastSocket socket = new MulticastSocket(porta)) {
            InetAddress grupo = InetAddress.getByName(grupoMulticast);
            InetSocketAddress endpointGrupo = new InetSocketAddress(grupo, porta);

            // Mesma interface escolhida pelo emissor - ver InterfaceMulticast.
            NetworkInterface interfaceRede = InterfaceMulticast.escolher();
            socket.joinGroup(endpointGrupo, interfaceRede);

            System.out.println("[Multicast] Inscrito no grupo " + grupoMulticast + ":" + porta
                    + " via interface '" + interfaceRede.getName() + "'. Aguardando avisos...");

            byte[] buffer = new byte[1024];
            while (true) {
                DatagramPacket pacote = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacote);

                String mensagem = new String(pacote.getData(), 0, pacote.getLength());
                System.out.println("[Multicast] Recebido: " + mensagem);
            }
        }
    }
}
