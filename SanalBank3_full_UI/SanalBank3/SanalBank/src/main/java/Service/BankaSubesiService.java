package Service;

import Entity.BankaSubesi;
import Entity.Hesap;
import Entity.Musteri;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BankaSubesiService {

    // Her şube için müşteri listesi
    private final Map<Integer, List<Musteri>> subeMusteriHaritasi = new HashMap<>();

    // Her şube için hesap listesi
    private final Map<Integer, List<Hesap>> subeHesapHaritasi = new HashMap<>();

    //MÜŞTERİ İŞLEMLERİ

    public void musteriEkle(BankaSubesi sube, Musteri musteri) {
        if (sube == null || musteri == null) {
            throw new IllegalArgumentException("Şube ve müşteri null olamaz");
        }

        int subeId = sube.getSubeId();
        List<Musteri> liste = subeMusteriHaritasi.get(subeId);
        if (liste == null) {
            liste = new ArrayList<>();
            subeMusteriHaritasi.put(subeId, liste);
        }

        liste.add(musteri);
    }

    public void musteriSil(BankaSubesi sube, int musteriId) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }

        int subeId = sube.getSubeId();
        List<Musteri> liste = subeMusteriHaritasi.get(subeId);
        if (liste != null) {
            liste.removeIf(m -> m.getMusteriId() == musteriId);
        }
    }

    public List<Musteri> musterileriListele(BankaSubesi sube) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }

        int subeId = sube.getSubeId();
        List<Musteri> liste = subeMusteriHaritasi.get(subeId);
        if (liste == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(liste);
    }

    //HESAP İŞLEMLERİ

    public void hesapEkle(BankaSubesi sube, Hesap hesap) {
        if (sube == null || hesap == null) {
            throw new IllegalArgumentException("Şube ve hesap null olamaz");
        }

        int subeId = sube.getSubeId();
        List<Hesap> liste = subeHesapHaritasi.get(subeId);
        if (liste == null) {
            liste = new ArrayList<>();
            subeHesapHaritasi.put(subeId, liste);
        }

        liste.add(hesap);
    }

    public void hesapSil(BankaSubesi sube, int hesapId) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }

        int subeId = sube.getSubeId();
        List<Hesap> liste = subeHesapHaritasi.get(subeId);
        if (liste != null) {
            // hesapId'yi HesapNo olarak kabul ediyoruz
            liste.removeIf(h -> h.getHesapNo() == hesapId);
        }
    }

    public void hesapGuncelle(BankaSubesi sube, Hesap hesap) {
        if (sube == null || hesap == null) {
            throw new IllegalArgumentException("Şube ve hesap null olamaz");
        }

        int subeId = sube.getSubeId();
        List<Hesap> liste = subeHesapHaritasi.get(subeId);
        if (liste == null) {
            return;
        }

        for (int i = 0; i < liste.size(); i++) {
            Hesap mevcut = liste.get(i);
            if (mevcut.getHesapNo() == hesap.getHesapNo()) {
                liste.set(i, hesap); // aynı hesapNo'lu hesabı güncel nesneyle değiştir
                return;
            }
        }
    }

    public Hesap hesapAra(BankaSubesi sube, int hesapId) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }

        int subeId = sube.getSubeId();
        List<Hesap> liste = subeHesapHaritasi.get(subeId);
        if (liste == null) {
            return null;
        }

        for (Hesap h : liste) {
            if (h.getHesapNo() == hesapId) { // hesapId'yi HesapNo olarak kabul ediyoruz
                return h;
            }
        }
        return null;
    }

    public List<Hesap> hesaplariListele(BankaSubesi sube) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }

        int subeId = sube.getSubeId();
        List<Hesap> liste = subeHesapHaritasi.get(subeId);
        if (liste == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(liste);
    }

    //ŞUBE İŞLEMLERİ

    public void bankaSubeBilgiGoster(BankaSubesi sube) {
        if (sube == null) {
            System.out.println("Şube bulunamadı");
            return;
        }

        System.out.println("=== Şube Bilgileri ===");
        System.out.println("Şube Id : " + sube.getSubeId());
        System.out.println("İsim    : " + sube.getIsim());
        System.out.println("Adres   : " + sube.getAdres());
        System.out.println("Telefon : " + sube.getTelefon());
        System.out.println("Banka Id: " + sube.getBankaId());
    }

    public void bankaSubeBilgiGuncelle(BankaSubesi sube, String yeniBilgi) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }

        sube.setAdres(yeniBilgi);
    }
}

