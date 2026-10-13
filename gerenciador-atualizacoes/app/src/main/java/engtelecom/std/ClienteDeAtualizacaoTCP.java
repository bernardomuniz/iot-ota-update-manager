//gestor-de-atualizações
package engtelecom.std;
import module java.base
import java.util.Map;

public class ClienteDeAtualizacaoTCP {

    private static final System.Logger LOG = System.getLogger(ClienteDeAtualizacaoTCP.class.getName());
    private final ClienteMulticast clienteMulticast;
    private final int porta = 1234;


    public ClienteDeAtualizacaoTCP(String enderecoServidor, ClienteMulticast clienteMulticast) {
        this.enderecoServidor = enderecoServidor;
        this.clienteMulticast = clienteMulticast;

    }

    public void conexaoTCP(String enderecoServidor) {
        String versaoDeFirmwareIOT = "";

        try (
                var socket = new Socket(enderecoServidor, porta);
                var reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                var writer = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

            System.out.println(String.format("[+] Conectando em [%s:%d]... Sucesso! Enviando a nova versão: v%.1f", enderecoServidor, porta, clienteMulticast.getVersion()));

            //Lendo a resposta do servidor da versão de firmware
            versaoDeFirmwareIOT = reader.readLine();

            //se a versão de firmware do iot for menor do que a versao do gestor, ele atualiza
            if (Double.parseDouble(versaoDeFirmwareIOT) < versao) {
                writer.write(String.valueOf(versao));
            }else{
                //se a versão de firmware do iot for igual a versao do gestor, ele não faz nada e só comunica ao usuário
                System.out.println(String.format("  -> Dispositivo [%s:%d] já está na última versão de atualização: v%.1f", enderecoServidor, porta, versao));
            }

            //fecha a conexão TCP
            writer.newLine();
            writer.flush();



        } catch (Exception e) {
            System.out.println(String.format("[!] Conectando em [%s:%d]... ERRO: " + e.getMessage(), enderecoServidor, porta, versao));
            //tratar aqui se caso a conexão for recusada
        }
    }

    public void realizarAtualizacao(){
        Map <String, DispositivoIOTModelo> listaDeClientesIOT = clienteMulticast.getDispositivosAtivos();
        //Para cada dispositivo abre uma conexão TCP
        for(String key : listaDeClientesIOT.keySet()) {
            conexaoTCP(listaDeClientesIOT.get(key));
        }

    }

}
