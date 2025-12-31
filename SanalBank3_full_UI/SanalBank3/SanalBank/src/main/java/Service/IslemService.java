package Service;

import Entity.Dekont;
import Entity.Islem;

import java.time.LocalDateTime;

public class IslemService {

    // Dekont numaraları için basit sayaç
    private int sonDekontNo = 1000;

    // İşlemi tamamlar
    public void islemGerceklestir(Islem islem) {
        if (islem == null) {
            throw new IllegalArgumentException("Islem null olamaz");
        }

        // Tarih boşsa şu anki zamanı ata
        if (islem.getTarih() == null) {
            islem.setTarih(LocalDateTime.now());
        }


    }

    // İşlemden bir dekont nesnesi üret
    public Dekont dekontOlustur(Islem islem) {
        if (islem == null) {
            throw new IllegalArgumentException("Islem null olamaz");
        }

        sonDekontNo++;  // her dekont için yeni numara

        String detay = "IslemId: " + islem.getIslemId()
                + ", Tip: " + islem.getIslemTipi()
                + ", Miktar: " + islem.getMiktar()
                + ", HesapNo: " + islem.getHesapNo();

        return new Dekont(
                islem.getIslemId(),   // islemID (FK)
                sonDekontNo,          // dekontNO (PK)
                islem.getTarih(),     // tarih
                detay                 // detay
        );
    }

    // İşlem bilgilerini string olarak döndür
    public String islemDetayiGoster(Islem islem) {
        if (islem == null) {
            return "Islem bulunamadı";
        }

        return "Islem Id: " + islem.getIslemId()
                + "\nTip: " + islem.getIslemTipi()
                + "\nMiktar: " + islem.getMiktar()
                + "\nTarih: " + islem.getTarih()
                + "\nHesap No: " + islem.getHesapNo();
    }
}

