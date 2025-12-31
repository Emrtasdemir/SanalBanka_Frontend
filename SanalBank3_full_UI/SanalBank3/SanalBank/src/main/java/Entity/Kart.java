package Entity;

import java.time.LocalDate;


public abstract class Kart {
    private int kartNo;
    private LocalDate sonKullanma;
    private int cvv;
    private int musteriId; // FK Müşteri

    public Kart(int kartNo, LocalDate sonKullanma, int cvv, int musteriId) {
        this.kartNo = kartNo;
        this.sonKullanma = sonKullanma;
        this.cvv = cvv;
        this.musteriId = musteriId;
    }

    public int getKartNo() {
        return kartNo;
    }

    public void setKartNo(int kartNo) {
        this.kartNo = kartNo;
    }

    public LocalDate getSonKullanma() {
        return sonKullanma;
    }

    public void setSonKullanma(LocalDate sonKullanma) {
        this.sonKullanma = sonKullanma;
    }

    public int getCvv() {
        return cvv;
    }

    public void setCvv(int cvv) {
        this.cvv = cvv;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public void setMusteriId(int musteriId) {
        this.musteriId = musteriId;
    }
}
