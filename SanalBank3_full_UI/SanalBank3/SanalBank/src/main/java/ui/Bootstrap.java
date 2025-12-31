package ui;

import Entity.Banka;
import Entity.BankaSubesi;
import Entity.Hesap;
import Entity.Kart;
import Entity.Kredi;
import Entity.Musteri;
import Factory.KartFactory;
import Service.BankaService;

import java.time.LocalDate;
import java.util.List;

/**
 * Uygulama ilk açıldığında demo veriyi kurar.
 * - Banka + varsayılan şube
 * - 3 demo müşteri
 * - Her müşteri için en az 1 hesap
 * - Kartlar + örnek kredi başvurusu
 */
public final class Bootstrap {

    private Bootstrap() {
    }

    public static BankaSubesi seedDemo(BankaService banka) {
        if (banka.getBanka() == null) {
            banka.bankaKur(new Banka(
                    1,
                    "Sanal Banka",
                    "İstanbul / Merkez",
                    "+90 212 000 00 00"
            ));
        }

        // Şube yoksa 5 adet örnek şube ekle (şube seçimi için)
        List<BankaSubesi> mevcutSubeler = banka.subeleriListele();
        if (mevcutSubeler.isEmpty()) {
            banka.subeEkle(new BankaSubesi(1, "Kadıköy Şubesi", "Kadıköy / İstanbul", "+90 216 000 00 00", banka.getBanka().getBankaId()));
            banka.subeEkle(new BankaSubesi(2, "Beşiktaş Şubesi", "Beşiktaş / İstanbul", "+90 212 100 00 00", banka.getBanka().getBankaId()));
            banka.subeEkle(new BankaSubesi(3, "Üsküdar Şubesi", "Üsküdar / İstanbul", "+90 216 200 00 00", banka.getBanka().getBankaId()));
            banka.subeEkle(new BankaSubesi(4, "Kartal Şubesi", "Kartal / İstanbul", "+90 216 300 00 00", banka.getBanka().getBankaId()));
            banka.subeEkle(new BankaSubesi(5, "Çankaya Şubesi", "Çankaya / Ankara", "+90 312 400 00 00", banka.getBanka().getBankaId()));
        }

        // Varsayılan şube: ilk şube
        BankaSubesi sube = banka.subeleriListele().get(0);

        // Eğer müşteri yoksa demo müşteriler ekle
        if (banka.musterileriListele().isEmpty()) {
            BankaSubesi s1 = banka.subeBul(1);
            BankaSubesi s2 = banka.subeBul(2);
            BankaSubesi s3 = banka.subeBul(3);

            Musteri m1 = new Musteri(1001, "Ali", "Yılmaz", "11111111111", "1234", "ali@mail.com", "5551111111", "Üsküdar / İstanbul", s1.getSubeId());
            Musteri m2 = new Musteri(1002, "Ayşe", "Kaya", "22222222222", "1234", "ayse@mail.com", "5552222222", "Beşiktaş / İstanbul", s2.getSubeId());
            Musteri m3 = new Musteri(1003, "Mehmet", "Demir", "33333333333", "1234", "mehmet@mail.com", "5553333333", "Kartal / İstanbul", s3.getSubeId());

            banka.musteriSubeyeEkle(s1, m1);
            banka.musteriSubeyeEkle(s2, m2);
            banka.musteriSubeyeEkle(s3, m3);

            // Hesaplar
            Hesap h1 = new Hesap.Builder(5001, 12500.50, "Vadesiz", m1.getMusteriId()).aciklama("Maaş hesabı").build();
            Hesap h2 = new Hesap.Builder(5002, 8750.00, "Vadesiz", m2.getMusteriId()).aciklama("Günlük").build();
            Hesap h3 = new Hesap.Builder(5003, 2500.00, "Birikim", m3.getMusteriId()).aciklama("Birikim").build();

            banka.hesapAc(s1, m1, h1);
            banka.hesapAc(s2, m2, h2);
            banka.hesapAc(s3, m3, h3);

            // Kartlar
            Kart k1 = KartFactory.bankaKartiOlustur(90000001, LocalDate.now().plusYears(3), 123, m1.getMusteriId(), h1.getHesapNo(), 20000);
            Kart k2 = KartFactory.krediKartiOlustur(90000002, LocalDate.now().plusYears(4), 321, m1.getMusteriId(), 50000, 1200.75, h1.getHesapNo());

            Kart k3 = KartFactory.bankaKartiOlustur(90000003, LocalDate.now().plusYears(2), 456, m2.getMusteriId(), h2.getHesapNo(), 15000);

            banka.kartEkle(m1, k1);
            banka.kartEkle(m1, k2);
            banka.kartEkle(m2, k3);

            // 3. müşteri için de kart olsun
            Kart k4 = KartFactory.bankaKartiOlustur(90000004, LocalDate.now().plusYears(3), 654, m3.getMusteriId(), h3.getHesapNo(), 10000);
            banka.kartEkle(m3, k4);

            // Kredi (demo)
            Kredi kredi = new Kredi.Builder(7001, 25000, m1.getMusteriId(), 2.49)
                    .vade(12)
                    .aciklama("İhtiyaç kredisi")
                    .build();
            banka.krediBasvuruYap(m1, kredi);
        }

        return sube;
    }
}
