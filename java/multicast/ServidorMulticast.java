import java.io.IOException;
import java.net.*;

/**
 * Parte C - Emissor Multicast.
 *
 * O emissor NAO precisa entrar no grupo nem conhecer os destinatarios: basta enviar
 * datagramas para o endereco de grupo (faixa classe D, 224.0.0.0 a 239.255.255.255).
 * A rede se encarrega de replicar o pacote para quem estiver inscrito.
 */
public class ServidorMulticast {

    // TODO(aluno): troque pelos DOIS ULTIMOS DIGITOS da sua matricula (secao 3.3 do roteiro).
    // OBRIGATORIO nesta parte: sem OFFSET voce recebe os avisos dos colegas da mesma rede.
    static final int OFFSET = 0;

    // TTL = quantos roteadores o pacote pode atravessar. 1 = so a rede local;
    // 2 permite um salto. Serve para limitar o alcance do trafego (Pergunta 2 da Parte C).
    static final int TTL = 2;

    public static void main(String[] args) throws IOException, InterruptedException {
        String grupoMulticast = "230.0.0.1";
        int porta = 4446 + OFFSET;

        InetAddress grupo = InetAddress.getByName(grupoMulticast);

        // MulticastSocket (e nao DatagramSocket) para poder configurar TTL e interface.
        try (MulticastSocket socket = new MulticastSocket()) {
            socket.setTimeToLive(TTL);

            // Mesma interface escolhida pelo cliente - ver InterfaceMulticast.
            NetworkInterface interfaceRede = InterfaceMulticast.escolher();
            socket.setNetworkInterface(interfaceRede);

            System.out.println("[Multicast] Enviando avisos para o grupo " + grupoMulticast + ":" + porta
                    + " (TTL=" + TTL + ", interface '" + interfaceRede.getName() + "')");

            for (int contador = 1; contador <= 5; contador++) {
                String mensagem = "Aviso #" + contador + ": a aula comeca em " + (5 - contador) + " minuto(s)!";
                byte[] dados = mensagem.getBytes();

                DatagramPacket pacote = new DatagramPacket(dados, dados.length, grupo, porta);
                socket.send(pacote);

                System.out.println("[Multicast] Enviado: " + mensagem);
                Thread.sleep(2000);
            }
        }

        System.out.println("[Multicast] Emissor encerrado.");
    }
}
