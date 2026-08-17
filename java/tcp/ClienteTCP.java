import java.io.*;
import java.net.*;

/**
 * Parte A - Cliente TCP.
 *
 * O construtor de Socket ja dispara o handshake de tres vias. Se o servidor nao
 * estiver no ar, ele falha imediatamente com ConnectException - ver Pergunta 1 da Parte A.
 */
public class ClienteTCP {

    // TODO(aluno): use o MESMO OFFSET configurado no ServidorTCP.java (secao 3.3 do roteiro).
    static final int OFFSET = 0;

    public static void main(String[] args) throws IOException {
        String host = "localhost";
        int porta = 5000 + OFFSET;

        try (Socket socket = new Socket(host, porta);
             PrintWriter saida = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("[TCP] Conectado ao servidor na porta " + porta + ".");
            System.out.println("[TCP] Digite 'hora' para pedir o horario do servidor, ou 'sair' para encerrar.");

            String linha;
            while (true) {
                System.out.print("> ");
                linha = teclado.readLine();
                if (linha == null) break;

                saida.println(linha);
                System.out.println(entrada.readLine());

                if (linha.equalsIgnoreCase("sair")) break;
            }
        }
    }
}
