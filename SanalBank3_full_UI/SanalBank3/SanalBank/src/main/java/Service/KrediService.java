package Service;

import Entity.Kredi;

public class KrediService {

    public double aylikTaksitHesapla(Kredi kredi) {
        if (kredi == null) {
            throw new IllegalArgumentException("Kredi null olamaz");
        }

        double anapara = kredi.getMiktar();
        double faizOrani = kredi.getFaiz();  // örnek: 0.15 = %15
        int vade = kredi.getVade();          // ay sayısı

        if (vade <= 0) {
            throw new IllegalArgumentException("Vade pozitif olmalı");
        }

        double toplamGeriOdeme = anapara + (anapara * faizOrani);
        return toplamGeriOdeme / vade;
    }

    public double toplamGeriOdeme(Kredi kredi) {
        if (kredi == null) {
            throw new IllegalArgumentException("Kredi null olamaz");
        }

        double aylikTaksit = aylikTaksitHesapla(kredi);
        return aylikTaksit * kredi.getVade();
    }

    // Erken ödeme mantığı
    public void erkenOdeme(Kredi kredi, double miktar) {
        if (kredi == null) {
            throw new IllegalArgumentException("Kredi null olamaz");
        }
        if (miktar <= 0) {
            throw new IllegalArgumentException("Erken ödeme miktarı pozitif olmalı");
        }

        System.out.println("KrediId " + kredi.getKrediId()
                + " için " + miktar + " TL erken ödeme yapıldı.");

    }

    public String krediDurumuGoster(Kredi kredi) {
        if (kredi == null) {
            return "Kredi bulunamadı";
        }

        double aylikTaksit = aylikTaksitHesapla(kredi);
        double toplamGeriOdeme = toplamGeriOdeme(kredi);

        return "Kredi Id      : " + kredi.getKrediId()
                + "\nMüşteri Id   : " + kredi.getMusteriId()
                + "\nKredi Miktarı: " + kredi.getMiktar()
                + "\nFaiz Oranı   : " + kredi.getFaiz()
                + "\nVade (ay)    : " + kredi.getVade()
                + "\nAylık Taksit : " + aylikTaksit
                + "\nToplam Geri Ödeme: " + toplamGeriOdeme;
    }
}
