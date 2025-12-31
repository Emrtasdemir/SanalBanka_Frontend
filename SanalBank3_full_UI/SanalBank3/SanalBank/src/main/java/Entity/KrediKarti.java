package Entity;

import java.time.LocalDate;

public class KrediKarti extends Kart {
    private double limit;
    private double borc;
    private int hesapNo; // FK Hesap

    public KrediKarti(int kartNo, LocalDate sonKullanma, int cvv, int musteriId, double limit, double borc, int hesapNo) {
        super(kartNo, sonKullanma, cvv, musteriId);
        this.limit = limit;
        this.borc = borc;
        this.hesapNo = hesapNo;
    }

    public double getLimit() {
        return limit;
    }

    public void setLimit(double limit) {
        this.limit = limit;
    }

    public double getBorc() {
        return borc;
    }

    public void setBorc(double borc) {
        this.borc = borc;
    }

    public int getHesapNo() {
        return hesapNo;
    }

    public void setHesapNo(int hesapNo) {
        this.hesapNo = hesapNo;
    }
}
