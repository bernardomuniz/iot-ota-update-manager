package engtelecom.std;

public class DispositivoIOTModelo {
    private String ip;
    private int porta;
    private String versao;

    public DispositivoIOTModelo(String ip, int porta, String versao) {
        this.ip = ip;
        this.porta = porta;
        this.versao = versao;
    }

    public int getPorta() {
        return porta;
    }

    public void setPorta(int porta) {
        this.porta = porta;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getVersao() {
        return versao;
    }

    public void setVersao(String versao) {
        this.versao = versao;
    }
}
