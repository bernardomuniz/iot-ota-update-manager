package engtelecom.std;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DispositivoIoT {
    private String ip;
    private int porta;
    private double versao;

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

    public double getVersao() {
        return versao;
    }

    public void setVersao(double versao) {
        this.versao = versao;
    }
}
