package engtelecom.std;
import module java.base;

public class GestorMulticast {
    private static final System.Logger LOG         = System.getLogger(GestorMulticast.class.getName());
    private static final int           BUFFER_SIZE = 256;
    private static final int           TOTAL_MSGS  = 5;
    private double version = 1.0;
    private HashMap<String, DispositivoIoT> dispositivosativos = new HashMap<>();

    private static List<InetAddress> obterInterfacesIPv4() {
        try {
            return NetworkInterface.networkInterfaces()
                    .flatMap(ni -> ni.inetAddresses())
                    .filter(ip -> !ip.isLoopbackAddress())
                    .filter(ip -> !(ip instanceof Inet6Address))
                    .peek(ip -> LOG.log(System.Logger.Level.INFO, "Interface: {0}", ip.getHostAddress()))
                    .toList();
        } catch (SocketException e) {
            LOG.log(System.Logger.Level.ERROR, "Erro ao listar interfaces: {0}", e.getMessage());
            return List.of();
        }
    }

    public void iniciar(String[] config) {
        System.out.printf("""
                Servidor Multicast
                Grupo : %s
                Porta : %d
                %n""", config[0], Integer.parseInt(config[1]));

        var interfaces = obterInterfacesIPv4();
        if (interfaces.isEmpty()) {
            LOG.log(System.Logger.Level.WARNING, "Nenhuma interface IPv4 encontrada.");
            return;
        }

        try (var socket = new MulticastSocket(Integer.parseInt(config[1]))) {

            var enderecoMulticast = InetAddress.getByName(config[0]);
            var grupo             = new InetSocketAddress(enderecoMulticast, Integer.parseInt(config[1]));

            // Entra no grupo em todas as interfaces IPv4 disponíveis
            for (var inetAddress : interfaces) {
                socket.joinGroup(grupo, NetworkInterface.getByInetAddress(inetAddress));
            }

            var buffer = new byte[BUFFER_SIZE];
            var pacote = new DatagramPacket(buffer, buffer.length);

            for (int i = 0; i < TOTAL_MSGS; i++) {
                socket.receive(pacote);

                String mensagem = new String(pacote.getData(), 0, pacote.getLength(), StandardCharsets.UTF_8)
                        .strip();

                System.out.printf("[%d/%d] %s → %s%n", i + 1, TOTAL_MSGS,
                        pacote.getAddress().getHostAddress(), mensagem);
            }

            // Sai do grupo em todas as interfaces
            for (var inetAddress : interfaces) {
                socket.leaveGroup(grupo, NetworkInterface.getByInetAddress(inetAddress));
            }

        } catch (IOException e) {
            LOG.log(System.Logger.Level.ERROR, "Erro no cliente: {0}", e.getMessage());
        }
    }

    public static void main(String[] args) {
        var config = switch (args.length) {
            case 2 -> new String[]{args[0], args[1]};
            default -> new String[]{"231.0.0.1", "1290"};
        };
        new GestorMulticast().iniciar(config);
    }

    public void updateVersion(){
        version += 0.1;
    }

    public double getVersion() {
        return version;
    }

    public int getQuantidadeDispositivos() {
        return dispositivosativos.size();
    }
}
