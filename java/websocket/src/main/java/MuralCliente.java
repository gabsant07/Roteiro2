import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.Scanner;
import java.util.concurrent.CompletionStage;

/**
 * Parte D - Cliente WebSocket em Java.
 *
 * Usa a API java.net.http.WebSocket, nativa do JDK 11+ (nao precisa de biblioteca).
 * O recebimento e assincrono (o Listener e chamado quando chega mensagem), enquanto
 * o envio acontece no laco principal - e isso que caracteriza o full-duplex.
 */
public class MuralCliente {

    // TODO(aluno): use o MESMO OFFSET configurado no MuralServidor.java (secao 3.3 do roteiro).
    static final int OFFSET = 0;
    static final int PORTA = 8887 + OFFSET;

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        WebSocket.Listener listener = new WebSocket.Listener() {
            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                System.out.println("\n" + data);
                System.out.print("> ");
                // Pede a proxima mensagem: sem isso o listener recebe apenas uma vez.
                webSocket.request(1);
                return null;
            }
        };

        WebSocket socket = client.newWebSocketBuilder()
                .buildAsync(URI.create("ws://localhost:" + PORTA), listener)
                .join();

        Scanner teclado = new Scanner(System.in);
        System.out.println("[WebSocket] Conectado ao mural na porta " + PORTA + ". Digite 'sair' para encerrar.");

        while (true) {
            System.out.print("> ");
            String mensagem = teclado.nextLine();

            if (mensagem.equalsIgnoreCase("sair")) {
                socket.sendClose(WebSocket.NORMAL_CLOSURE, "Ate mais!").join();
                break;
            }

            socket.sendText(mensagem, true).join();
        }
    }
}
