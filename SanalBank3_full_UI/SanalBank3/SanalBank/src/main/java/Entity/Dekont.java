package Entity;

import java.time.LocalDateTime;

public class Dekont {

    private int islemID; // FK İşlem
    private int dekontNO; // PK
    private LocalDateTime tarih; // İşlem tarihi
    private String detay;

    public Dekont(int islemID, int dekontNO, LocalDateTime tarih, String detay) {
        this.islemID = islemID;
        this.dekontNO = dekontNO;
        this.tarih = tarih;
        this.detay = detay;
    }

    public int getIslemID() {
        return islemID;
    }

    public void setIslemID(int islemID) {
        this.islemID = islemID;
    }

    public int getDekontNO() {
        return dekontNO;
    }

    public void setDekontNO(int dekontNO) {
        this.dekontNO = dekontNO;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public void setTarih(LocalDateTime tarih) {
        this.tarih = tarih;
    }

    public String getDetay() {
        return detay;
    }

    public void setDetay(String detay) {
        this.detay = detay;
    }

}
