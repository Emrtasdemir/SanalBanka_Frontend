package Service;

import Entity.KrediKarti;

import java.time.LocalDate;

public class KrediKartiService extends KartService {

    @Override
    public void kartBilgisiGoster() {
        // Parametresiz versiyon için basit uyarı
        System.out.println("Kredi kartı bilgisi için kart nesnesi alan metodu kullanın.");
    }

    @Override
    public void kartDurumGoster() {
        // Parametresiz versiyon için basit uyarı
        System.out.println("Kredi kartı durumu için kart nesnesi alan metodu kullanın.");
    }

    // Asıl kullanılacak versiyon: kart bilgisi göster
    public void kartBilgisiGoster(KrediKarti kart) {
        System.out.println("=== Kredi Kartı Bilgileri ===");
        System.out.println("Kart No        : " + kart.getKartNo());
        System.out.println("Müşteri Id     : " + kart.getMusteriId());
        System.out.println("Hesap No       : " + kart.getHesapNo());
        System.out.println("Toplam Limit   : " + kart.getLimit());
        System.out.println("Mevcut Borç    : " + kart.getBorc());
        System.out.println("Kullanılabilir : " + (kart.getLimit() - kart.getBorc()));
        System.out.println("Son Kullanma   : " + kart.getSonKullanma());
    }

    // Asıl kullanılacak versiyon: kart durumu göster
    public void kartDurumGoster(KrediKarti kart) {
        LocalDate bugun = LocalDate.now();
        if (kart.getSonKullanma().isBefore(bugun)) {
            System.out.println("Kartın son kullanma tarihi geçmiş. Kart PASİF.");
            return;
        }

        if (kart.getBorc() >= kart.getLimit()) {
            System.out.println("Kart limiti dolmuş. Yeni harcama yapılamaz.");
        } else {
            System.out.println("Kart aktif. Kullanılabilir limit: " + (kart.getLimit() - kart.getBorc()));
        }
    }

    // Borç göster
    public double borcGoster(KrediKarti kart) {
        return kart.getBorc();
    }

    // Limit güncelle
    public void limitGuncelle(KrediKarti kart, double yeniLimit) {
        if (yeniLimit < kart.getBorc()) {
            throw new IllegalArgumentException("Yeni limit mevcut borcun altında olamaz");
        }
        kart.setLimit(yeniLimit);
    }

    // Basit faiz hesabı (örnek olarak %3 aylık faiz)
    public double faizHesapla(KrediKarti kart) {
        double faizOrani = 0.03; // %3
        return kart.getBorc() * faizOrani;
    }
}
