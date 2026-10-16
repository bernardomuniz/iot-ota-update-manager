//gestor-de-atualizações
package engtelecom.std;
import module java.base;
import java.util.Map;

public class ClienteDeAtualizacaoTCP {

    private final ClienteMulticast clienteMulticast;
    private final int portaTCP = 1234;

    public ClienteDeAtualizacaoTCP(ClienteMulticast clienteMulticast) {
        this.clienteMulticast = clienteMulticast;
    }

    public void realizarConexaoTCP(String enderecoServidor) {
        double versaoDeFirmware = clienteMulticast.getVersion();

        try (
                var socket = new Socket(enderecoServidor, portaTCP);
                var reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                var writer = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {

            System.out.println(String.format("[+] Conectando em [%s:%d]... Sucesso! Enviando a nova versão: v%.1f...", enderecoServidor, portaTCP, versaoDeFirmware));

            //Lendo a resposta do servidor da versão de firmware
            String respostaServidor = reader.readLine();

            if (respostaServidor != null) {
                //convertendo a resposta do servidor para double
                double versaoIot = Double.parseDouble(respostaServidor);
                //se a versão de firmware do iot for menor do que a versao do gestor, ele atualiza
                if (versaoIot < versaoDeFirmware) {
                    String versaoFormatada = String.format("%.1f", versaoDeFirmware);
                    writer.write(versaoFormatada);
                    writer.newLine();
                    writer.flush();
                    System.out.println(String.format("  -> Dispositivo [%s:%d] atualizado com sucesso para a versão: v%.1f!", enderecoServidor, portaTCP, versaoDeFirmware));
                }else{
                    //se a versão de firmware do iot for igual ou maior que a versao do gestor, ele não faz nada e só comunica ao usuário
                    System.out.println(String.format("  -> Dispositivo [%s:%d] já está em versão igual ou superior à do Gestor: v%.1f", enderecoServidor, portaTCP, versaoDeFirmware));
                }
            }
        } catch (Exception e) {
            System.out.println(String.format("[!] Conectando em [%s:%d]... ERRO: %s", enderecoServidor, portaTCP, e.getMessage()));
            clienteMulticast.getDispositivosAtivos().remove(enderecoServidor);
            System.out.println(String.format("  -> Dispositivo IOT [%s:%d] removido da lista de aparelhos ativos...", enderecoServidor, portaTCP, versaoDeFirmware));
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
