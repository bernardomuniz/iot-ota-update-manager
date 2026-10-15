package engtelecom.std;
import module java.base;

public class ServidorMulticast implements Runnable {
    private static final Duration INTERVALO = Duration.ofSeconds(10);
    private static final System.Logger LOG  = System.getLogger(ServidorMulticast.class.getName());
    private static final DateTimeFormatter FORMATO  = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final InetAddress enderecoMulticast;
    private final int porta;
    private String versao;

    public ServidorMulticast(InetAddress enderecoMulticast, int porta) {
        this.enderecoMulticast = enderecoMulticast;
        this.porta = porta;
        this.versao = System.getenv("VERSAO");
    }

    public static ServidorMulticast of(String endereco, int porta) {
        try {
            return new ServidorMulticast(InetAddress.getByName(endereco), porta);
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("Endereço multicast inválido: " + endereco, e);
        }
    }

    @Override
    public void run() {
        LOG.log(System.Logger.Level.INFO, "DispositivoIOT iniciado -> {0}:{1}",
                enderecoMulticast.getHostAddress(), porta);

        try (var socket = new DatagramSocket()) {

            while (!Thread.currentThread().isInterrupted()) {
                String dataHora = LocalDateTime.now().format(FORMATO);

                String mensagemVersao = String.format( "%.1f", Double.parseDouble(getVersao()));
                byte[] buffer   = mensagemVersao.getBytes(StandardCharsets.UTF_8);

                var pacote = new DatagramPacket(buffer, buffer.length, enderecoMulticast, porta);
                socket.send(pacote);

                System.out.println(">>> [" + dataHora + "] Anunciando firmware: " + mensagemVersao);

                Thread.sleep(INTERVALO);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.log(System.Logger.Level.INFO, "Dispositivo IOT interrompido.");
        } catch (IOException e) {
            LOG.log(System.Logger.Level.ERROR, "Erro no IOT: {0}", e.getMessage());
        }
    }

    public  void setVersao(String versao) {
        this.versao = versao;
    }
    public String getVersao() {
        return this.versao;
    }
}
