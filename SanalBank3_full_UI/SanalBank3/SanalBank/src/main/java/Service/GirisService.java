package Service;

import Entity.Musteri;

import java.util.HashSet;
import java.util.Set;

public class GirisService {

    // Aktif oturumdaki müşterilerin id'lerini tutuyoruz
    private final Set<Integer> aktifOturumlar = new HashSet<>();

    public void girisYap(Musteri musteri, String sifre) {
        if (musteri == null) {
            throw new IllegalArgumentException("Musteri null olamaz");
        }

        if (sifreDogrula(musteri, sifre)) {
            aktifOturumlar.add(musteri.getMusteriId());
            System.out.println("Giriş başarılı: " + musteri.getAd() + " " + musteri.getSoyad());
        } else {
            System.out.println("Hatalı şifre, giriş başarısız.");
        }
    }

    public void cikisYap(Musteri musteri) {
        if (musteri == null) {
            throw new IllegalArgumentException("Musteri null olamaz");
        }

        aktifOturumlar.remove(musteri.getMusteriId());
        System.out.println("Çıkış yapıldı: " + musteri.getAd() + " " + musteri.getSoyad());
    }

    // MusteriId üzerinden aktif oturum kontrolü
    public boolean oturumAktifMi(int musteriId) {
        return aktifOturumlar.contains(musteriId);
    }


    // Şifre doğrulama
    // - Yeni sürüm: Musteri.sifre alanı üzerinden kontrol edilir.
    // - Uyumluluk: sifre boş/null ise eski davranış (tcNo) ile devam edilir.
    public boolean sifreDogrula(Musteri musteri, String sifre) {
        if (musteri == null || sifre == null) {
            return false;
        }

        String beklenen = musteri.getSifre();
        if (beklenen == null || beklenen.isBlank()) {
            beklenen = musteri.getTcNo();
        }

        return beklenen != null && beklenen.equals(sifre);
    }


    public boolean oturumAktifMi(Musteri musteri) {
        if (musteri == null) {
            return false;
        }
        return aktifOturumlar.contains(musteri.getMusteriId());
    }
}
