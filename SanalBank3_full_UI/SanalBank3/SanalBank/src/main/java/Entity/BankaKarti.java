package Entity;

import java.time.LocalDate;

public class BankaKarti extends Kart {

    private int hesapNo; //PK
    private int paraLimiti;

    public BankaKarti(int kartNo, LocalDate sonKullanma, int cvv, int musteriId, int hesapNo, int paraLimiti) {
        super(kartNo, sonKullanma, cvv, musteriId);
        this.hesapNo = hesapNo;
        this.paraLimiti = paraLimiti;
    }

    public int getHesapNo() {
        return hesapNo;
    }

    public void setHesapNo(int hesapNo) {
        this.hesapNo = hesapNo;
    }

    public int getParaLimiti() {
        return paraLimiti;
    }

    public void setParaLimiti(int paraLimiti) {
        this.paraLimiti = paraLimiti;
    }
}
