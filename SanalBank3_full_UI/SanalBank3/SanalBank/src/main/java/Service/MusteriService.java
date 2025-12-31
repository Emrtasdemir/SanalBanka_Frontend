package Service;

import Entity.Hesap;
import Entity.Kart;
import Entity.Kredi;
import Entity.Musteri;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MusteriService {

    // Her müşteri için hesap listesi
    private final Map<Integer, List<Hesap>> musteriHesapHaritasi = new HashMap<>();

    // Her müşteri için kart listesi
    private final Map<Integer, List<Kart>> musteriKartHaritasi = new HashMap<>();

    // Her müşteri için kredi listesi
    private final Map<Integer, List<Kredi>> musteriKrediHaritasi = new HashMap<>();

    // HESAP İŞLEMLERİ

    public void hesapEkle(Musteri musteri, Hesap hesap) {
        if (musteri == null || hesap == null) {
            throw new IllegalArgumentException("Müşteri ve hesap null olamaz");
        }

        int musteriId = musteri.getMusteriId();
        List<Hesap> liste = musteriHesapHaritasi.get(musteriId);
        if (liste == null) {
            liste = new ArrayList<>();
            musteriHesapHaritasi.put(musteriId, liste);
        }

        liste.add(hesap);
    }

    public List<Hesap> hesaplariListele(Musteri musteri) {
        if (musteri == null) {
            throw new IllegalArgumentException("Müşteri null olamaz");
        }

        int musteriId = musteri.getMusteriId();
        List<Hesap> liste = musteriHesapHaritasi.get(musteriId);
        if (liste == null) {
            return List.of();
        }
        return new ArrayList<>(liste);
    }

    // KART İŞLEMLERİ

    public void kartEkle(Musteri musteri, Kart kart) {
        if (musteri == null || kart == null) {
            throw new IllegalArgumentException("Müşteri ve kart null olamaz");
        }

        int musteriId = musteri.getMusteriId();
        List<Kart> liste = musteriKartHaritasi.get(musteriId);
        if (liste == null) {
            liste = new ArrayList<>();
            musteriKartHaritasi.put(musteriId, liste);
        }

        liste.add(kart);
    }

    public List<Kart> kartlariListele(Musteri musteri) {
        if (musteri == null) {
            throw new IllegalArgumentException("Müşteri null olamaz");
        }

        int musteriId = musteri.getMusteriId();
        List<Kart> liste = musteriKartHaritasi.get(musteriId);
        if (liste == null) {
            return List.of();
        }
        return new ArrayList<>(liste);
    }

    // KREDİ İŞLEMLERİ

    public void krediBasvuru(Musteri musteri, Kredi kredi) {
        if (musteri == null || kredi == null) {
            throw new IllegalArgumentException("Müşteri ve kredi null olamaz");
        }

        int musteriId = musteri.getMusteriId();
        List<Kredi> liste = musteriKrediHaritasi.get(musteriId);
        if (liste == null) {
            liste = new ArrayList<>();
            musteriKrediHaritasi.put(musteriId, liste);
        }

        liste.add(kredi);

        System.out.println("Müşteri Id " + musteriId
                + " için kredi başvurusu alındı. Kredi Id: " + kredi.getKrediId());
    }

    public List<Kredi> kredileriListele(Musteri musteri) {
        if (musteri == null) {
            throw new IllegalArgumentException("Müşteri null olamaz");
        }

        int musteriId = musteri.getMusteriId();
        List<Kredi> liste = musteriKrediHaritasi.get(musteriId);
        if (liste == null) {
            return List.of();
        }
        return new ArrayList<>(liste);
    }

    // MÜŞTERİ BİLGİLERİ

    public void bilgiGoruntule(Musteri musteri) {
        if (musteri == null) {
            System.out.println("Müşteri bulunamadı");
            return;
        }

        System.out.println("=== Müşteri Bilgileri ===");
        System.out.println("Müşteri Id : " + musteri.getMusteriId());
        System.out.println("Ad         : " + musteri.getAd());
        System.out.println("Soyad      : " + musteri.getSoyad());
        System.out.println("TC No      : " + musteri.getTcNo());
        System.out.println("E-mail     : " + musteri.getEmail());
        System.out.println("Telefon    : " + musteri.getTelefon());
        System.out.println("Adres      : " + musteri.getAdres());
        System.out.println("Şube Id    : " + musteri.getSubeId());
    }

    // yeniBilgi'yi adres olarak kabul ediyoruz
    public void bilgiGuncelle(Musteri musteri, String yeniBilgi) {
        if (musteri == null) {
            throw new IllegalArgumentException("Müşteri null olamaz");
        }

        musteri.setAdres(yeniBilgi);
    }

    // internet şubesi profil ekranı için
    public void iletisimBilgisiGuncelle(Musteri musteri, String email, String telefon, String adres) {
        if (musteri == null) {
            throw new IllegalArgumentException("Müşteri null olamaz");
        }

        if (email != null) {
            musteri.setEmail(email);
        }
        if (telefon != null) {
            musteri.setTelefon(telefon);
        }
        if (adres != null) {
            musteri.setAdres(adres);
        }
    }
}

