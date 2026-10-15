//gestor-de-atualizações
package engtelecom.std;
import module java.base;
import java.util.Map;

public class ClienteDeAtualizacaoTCP {

    private final ClienteMulticast clienteMulticast;
    private final int porta = 1234;

    public ClienteDeAtualizacaoTCP(ClienteMulticast clienteMulticast) {
        this.clienteMulticast = clienteMulticast;
    }

    public boolean realizarConexaoTCP(String enderecoServidor) {
        double versaoDeFirmware = clienteMulticast.getVersion();

        try (
                var socket = new Socket(enderecoServidor, porta);
                var reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                var writer = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

            System.out.println(String.format("[+] Conectando em [%s:%d]... Sucesso! Enviando a nova versão: v%.1f", enderecoServidor, porta, versaoDeFirmware));

            //Lendo a resposta do servidor da versão de firmware
            String respostaServidor = reader.readLine();

            //se a versão de firmware do iot for menor do que a versao do gestor, ele atualiza
            if (Double.parseDouble(respostaServidor) < versaoDeFirmware) {
                String versaoFormatada = String.format("%.1f", versaoDeFirmware);
                writer.write(versaoFormatada);
                writer.newLine();
                writer.flush();
            }else{
                //se a versão de firmware do iot for igual a versao do gestor, ele não faz nada e só comunica ao usuário
                System.out.println(String.format("  -> Dispositivo [%s:%d] já está na última versão de atualização: v%.1f", enderecoServidor, porta, versaoDeFirmware));
            }

            return true;
        } catch (Exception e) {
            System.out.println(String.format("[!] Conectando em [%s:%d]... ERRO: " + e.getMessage(), enderecoServidor, porta, versaoDeFirmware));
            clienteMulticast.getDispositivosAtivos().remove(enderecoServidor);
            System.out.println(String.format("  -> Dispositivo IOT [%s:%d] removido da lista de aparelhos ativos...", enderecoServidor, porta, versaoDeFirmware));

            return false;
        }
    }

    public void realizarAtualizacao(){
        Map <String, DispositivoIOTModelo> listaDeClientesIOT = clienteMulticast.getDispositivosAtivos();

        //Para cada dispositivo abre uma conexão TCP
        for (String key : listaDeClientesIOT.keySet()) {
            String enderecoServidor = String.valueOf(listaDeClientesIOT.get(key).getIp());
            realizarConexaoTCP(enderecoServidor);
        }

    }

}
