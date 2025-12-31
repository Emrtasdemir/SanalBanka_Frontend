package Service;

import Entity.BankaKarti;

import java.time.LocalDate;

public class BankaKartiService extends KartService {

    @Override
    public void kartBilgisiGoster() {

        System.out.println("Banka kartı bilgisi için kart nesnesi alan metodu kullanın.");
    }

    @Override
    public void kartDurumGoster() {

        System.out.println("Banka kartı durumu için kart nesnesi alan metodu kullanın.");
    }


    public void kartBilgisiGoster(BankaKarti kart) {
        System.out.println("=== Banka Kartı Bilgileri ===");
        System.out.println("Kart No      : " + kart.getKartNo());
        System.out.println("Müşteri Id   : " + kart.getMusteriId());
        System.out.println("Hesap No     : " + kart.getHesapNo());
        System.out.println("Para Limiti  : " + kart.getParaLimiti());
        System.out.println("Son Kullanma : " + kart.getSonKullanma());
    }


    public void kartDurumGoster(BankaKarti kart) {
        LocalDate bugun = LocalDate.now();
        if (kart.getSonKullanma().isBefore(bugun)) {
            System.out.println("Kartın son kullanma tarihi geçmiş. Kart PASİF.");
        } else {
            System.out.println("Kart aktif.");
        }
    }

    public void paraCek(BankaKarti kart, double miktar) {
        if (miktar <= 0) {
            throw new IllegalArgumentException("Miktar pozitif olmalı");
        }

        int mevcut = kart.getParaLimiti();
        if (mevcut < miktar) {
            throw new IllegalStateException("Kart para limiti yetersiz");
        }

        int yeniLimit = (int) (mevcut - miktar);
        kart.setParaLimiti(yeniLimit);
    }

    public void paraYatir(BankaKarti kart, double miktar) {
        if (miktar <= 0) {
            throw new IllegalArgumentException("Miktar pozitif olmalı");
        }

        int mevcut = kart.getParaLimiti();
        int yeniLimit = (int) (mevcut + miktar);
        kart.setParaLimiti(yeniLimit);
    }

    public double bakiyeGoster(BankaKarti kart) {
        // Şimdilik kart üzerindeki para limiti = bakiye gibi düşünüyoruz
        return kart.getParaLimiti();
    }
}
