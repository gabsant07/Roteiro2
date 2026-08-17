import java.io.IOException;
import java.net.*;

/**
 * Parte C - escolha da interface de rede usada no multicast.
 *
 * Emissor e receptor PRECISAM concordar na interface: se o receptor entra no grupo
 * pelo loopback e o emissor envia pela placa Wi-Fi, os pacotes saem e ninguem recebe -
 * uma falha silenciosa, sem erro nenhum na tela, facil de confundir com bug de codigo.
 *
 * Por isso os dois programas chamam este mesmo metodo.
 */
final class InterfaceMulticast {

    private InterfaceMulticast() {
    }

    /**
     * Procura, nesta ordem:
     *   1. a interface associada ao nome do host (caso normal no Windows);
     *   2. a primeira interface real (ativa, com IPv4, que nao seja loopback nem virtual);
     *   3. o loopback, como ultimo recurso.
     *
     * A ordem importa: o loopback so entrega multicast em alguns sistemas - em macOS,
     * por exemplo, emissor e receptor podem estar os dois no loopback e ainda assim
     * nada ser entregue. Por isso ele fica por ultimo e emite um aviso na tela.
     */
    static NetworkInterface escolher() throws IOException {
        try {
            NetworkInterface iface = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
            if (serve(iface)) {
                return iface;
            }
        } catch (UnknownHostException | SocketException ignorado) {
            // Segue para a varredura abaixo.
        }

        for (NetworkInterface iface : java.util.Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (serve(iface) && temEnderecoIPv4(iface)) {
                return iface;
            }
        }

        NetworkInterface loopback = NetworkInterface.getByInetAddress(InetAddress.getLoopbackAddress());
        if (loopback == null) {
            throw new IOException("Nenhuma interface de rede disponivel para multicast.");
        }

        System.out.println("[Multicast] Aviso: nenhuma interface de rede real disponivel; "
                + "usando loopback. Em alguns sistemas o multicast nao e entregue por ele.");
        return loopback;
    }

    /** Interface utilizavel: existe, esta ativa, suporta multicast e nao e loopback nem virtual. */
    private static boolean serve(NetworkInterface iface) throws SocketException {
        return iface != null
                && iface.isUp()
                && iface.supportsMulticast()
                && !iface.isLoopback()
                && !iface.isVirtual();
    }

    private static boolean temEnderecoIPv4(NetworkInterface iface) {
        return java.util.Collections.list(iface.getInetAddresses()).stream()
                .anyMatch(endereco -> endereco instanceof Inet4Address);
    }
}
