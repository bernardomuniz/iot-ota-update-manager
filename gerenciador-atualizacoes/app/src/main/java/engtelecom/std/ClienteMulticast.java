package engtelecom.std;
import module java.base;
import java.util.Map;

public class ClienteMulticast implements Runnable {
    private static final System.Logger LOG = System.getLogger(ClienteMulticast.class.getName());
    private static final int BUFFER_SIZE = 256;

    private final String enderecoIP;
    private final int porta;

    private double version = 1.0;
    private final Map<String, DispositivoIOTModelo> dispositivosAtivos = new ConcurrentHashMap<>();

    public ClienteMulticast(String enderecoIP, int porta) {
        this.enderecoIP = enderecoIP;
        this.porta = porta;
    }

    private static List<InetAddress> obterInterfacesIPv4() {
        try {
            return NetworkInterface.networkInterfaces()
                    .flatMap(ni -> ni.inetAddresses())
                    .filter(ip -> !ip.isLoopbackAddress())
                    .filter(ip -> !(ip instanceof Inet6Address))
                    .toList();
        } catch (SocketException e) {
            LOG.log(System.Logger.Level.ERROR, "Erro ao listar interfaces: {0}", e.getMessage());
            return List.of();
        }
    }


    public void run() {
        var interfaces = obterInterfacesIPv4();
        if (interfaces.isEmpty()) {
            LOG.log(System.Logger.Level.WARNING, "Nenhuma interface IPv4 encontrada.");
            return;
        }

        try (var socket = new MulticastSocket(porta)) {

            var enderecoMulticast = InetAddress.getByName(enderecoIP);
            var grupo = new InetSocketAddress(enderecoMulticast, porta);

            // Entra no grupo em todas as interfaces IPv4 disponíveis
            for (var inetAddress : interfaces) {
                socket.joinGroup(grupo, NetworkInterface.getByInetAddress(inetAddress));
            }

            var buffer = new byte[BUFFER_SIZE];


            while (!Thread.currentThread().isInterrupted()){
                var pacote = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacote);

                String ipOrigem = pacote.getAddress().getHostAddress();
                int portaOrigem = pacote.getPort();
                String versaoRecebida = new String(pacote.getData(), 0 , pacote.getLength(), StandardCharsets.UTF_8).strip();

                DispositivoIOTModelo dispositivo = new DispositivoIOTModelo(ipOrigem, portaOrigem, versaoRecebida);
                dispositivosAtivos.put(ipOrigem, dispositivo); //Mapeia IP -> Dispositivo
            }

            // Sai do grupo em todas as interfaces
            for (var inetAddress : interfaces) {
                socket.leaveGroup(grupo, NetworkInterface.getByInetAddress(inetAddress));
            }

        } catch (IOException e) {
            LOG.log(System.Logger.Level.ERROR, "Erro no cliente: {0}", e.getMessage());
        }
    }

    public void listarDispositivosAtivos() {
        for(String key : dispositivosAtivos.keySet()) {
            System.out.printf("Dispositivo [%s:%d] -> Versão atual: v%s\n", dispositivosAtivos.get(key).getIp(), dispositivosAtivos.get(key).getPorta(), dispositivosAtivos.get(key).getVersao());
        }
        System.out.println("Total dispositivos ativos: " + dispositivosAtivos.size());
    }

    public void updateVersion(){
        //ex: versao = 1.1 => 1.1+0.1 = 1.2 * 10 = 12/10 = 1.2
        this.version = Math.round((this.version + 0.1) * 10.0) / 10.0;;
    }

    public double getVersion() {
        return version;
    }

    public int getQuantidadeDispositivos() {
        return dispositivosAtivos.size();
    }

    public Map<String, DispositivoIOTModelo> getDispositivosAtivos(){
        return dispositivosAtivos;
    }
}
