//dispositivos-IOT
package engtelecom.std;
import module java.base;
import java.net.Socket;

public class ServidorDeAtualizacaoTCP implements Runnable {
    private static final System.Logger LOG = System.getLogger(ServidorDeAtualizacaoTCP.class.getName());
    private final int porta;
    private final ServidorMulticast dispositivoIOT;

    public ServidorDeAtualizacaoTCP(int porta, ServidorMulticast dispositivoIOT) {
        this.porta = porta;
        this.dispositivoIOT = dispositivoIOT;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(porta)) {

            String ipLocal = InetAddress.getLocalHost().getHostAddress();
            System.out.println("\u2591\u2592\u2592 Iniciando o servidor TCP \u2592\u2592\u2591");
            IO.println(String.format("Servidor aguardando conexões em %s:%d", ipLocal, porta));

            while (!Thread.currentThread().isInterrupted()) {
                // accept() bloqueia a thread principal até que um cliente se conecte
                Socket clienteSocket = serverSocket.accept();
                // Submete o atendimento do cliente a uma virtual thread
                processarConexao(clienteSocket);

            }
        } catch (Exception e) {
            LOG.log(System.Logger.Level.ERROR, "Erro: {0}", e.getMessage());
        }
    }

    public void processarConexao(Socket clienteSocket) {
        var endereco = clienteSocket.getInetAddress().getHostAddress();
        int porta = clienteSocket.getPort();
        IO.println(String.format("Cliente conectado: %s:%d", endereco, porta));
        String novaVersaoDeFirmare = "";

        try (clienteSocket;
             // Estabelecendo os fluxos de entrada e saída
             var reader = new BufferedReader(
                     new InputStreamReader(clienteSocket.getInputStream(), StandardCharsets.UTF_8));
             var writer = new BufferedWriter(
                     new OutputStreamWriter(clienteSocket.getOutputStream(), StandardCharsets.UTF_8))) {
            //Escreve a versão de firmware do dispositivo IOT
            writer.write(dispositivoIOT.getVersao());

            //Lê a nova versão de firmware escrita pelo gestor
            novaVersaoDeFirmare = reader.readLine();
            //Atualiza a versão
            dispositivoIOT.setVersao(novaVersaoDeFirmare);

            //Encerra a conexão TCP
            writer.newLine();
            writer.flush();
            writer.close();
            reader.close();
            clienteSocket.close();

        } catch (IOException e) {
            String msg;
            if (e instanceof SocketException se && se.getMessage().contains("Connection reset")) {
                msg = "Cliente desconectou abruptamente\n";
            } else {
                msg = String.format("Erro: %s\n", e.getMessage());
            }
            LOG.log(System.Logger.Level.ERROR, "[{0}:{1}] {2}", endereco, porta, msg);
        }
        IO.println(String.format("Cliente desconectado: %s:%d", endereco, porta));
    }

    }

