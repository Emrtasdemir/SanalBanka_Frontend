package Entity;

import java.time.LocalDateTime;

public class Islem {

    private int islemId; // PK
    private String islemTipi;
    private double miktar;
    private LocalDateTime tarih;
    private int hesapNo; // FK Hesap

    public Islem(int islemId, String islemTipi, double miktar, LocalDateTime tarih, int hesapNo) {
        this.islemId = islemId;
        this.islemTipi = islemTipi;
        this.miktar = miktar;
        this.tarih = tarih;
        this.hesapNo = hesapNo;
    }

    public int getIslemId() {
        return islemId;
    }

    public void setIslemId(int islemId) {
        this.islemId = islemId;
    }

    public String getIslemTipi() {
        return islemTipi;
    }

    public void setIslemTipi(String islemTipi) {
        this.islemTipi = islemTipi;
    }

    public double getMiktar() {
        return miktar;
    }

    public void setMiktar(double miktar) {
        this.miktar = miktar;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        this.tarih = tarih;
    }

    public int getHesapNo() {
        return hesapNo;
    }

    public void setHesapNo(int hesapNo) {
        this.hesapNo = hesapNo;
    }
}
