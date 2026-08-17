import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Parte A - Servidor TCP (orientado a conexao, confiavel).
 *
 * O ServerSocket faz o bind na porta e fica bloqueado em accept() ate um cliente
 * chegar. Depois do handshake, a mesma conexao permanece aberta para varias trocas
 * de mensagem, ate o cliente enviar "sair".
 */
public class ServidorTCP {

    // TODO(aluno): troque pelos DOIS ULTIMOS DIGITOS da sua matricula (secao 3.3 do roteiro).
    // Use o MESMO valor no ClienteTCP.java.
    static final int OFFSET = 0;

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public static void main(String[] args) throws IOException {
        int porta = 5000 + OFFSET;

        try (ServerSocket servidor = new ServerSocket(porta)) {
            System.out.println("[TCP] Servidor aguardando conexoes na porta " + porta + "...");

            // accept() bloqueia ate um cliente conectar. Como e chamado uma unica vez
            // (fora de laco), este servidor atende apenas UM cliente - ver Pergunta 3 da Parte A.
            try (Socket cliente = servidor.accept();
                 BufferedReader entrada = new BufferedReader(
                         new InputStreamReader(cliente.getInputStream()));
                 PrintWriter saida = new PrintWriter(cliente.getOutputStream(), true)) {

                System.out.println("[TCP] Cliente conectado: " + cliente.getRemoteSocketAddress());

                String mensagem;
                while ((mensagem = entrada.readLine()) != null) {
                    System.out.println("[TCP] Recebido: " + mensagem);

                    if (mensagem.equalsIgnoreCase("sair")) {
                        saida.println("Encerrando conexao. Ate mais!");
                        break;
                    }

                    // Tarefa 4.5.3: comando "hora" responde com o relogio do SERVIDOR.
                    if (mensagem.equalsIgnoreCase("hora")) {
                        saida.println("Monitor responde: agora sao " + LocalDateTime.now().format(FORMATO));
                        continue;
                    }

                    saida.println("Monitor responde: recebi sua mensagem -> \"" + mensagem + "\"");
                }
            }
        }

        System.out.println("[TCP] Servidor encerrado.");
    }
}
