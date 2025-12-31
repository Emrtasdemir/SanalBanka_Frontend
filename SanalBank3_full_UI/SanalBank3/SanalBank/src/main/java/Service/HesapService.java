package Service;

import Entity.Hesap;
import Entity.Islem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HesapService implements IHesapService {


    // Her hesapNo için işlem listesi tutuyoruz
    private final Map<Integer, List<Islem>> hesapIslemHaritasi = new HashMap<>();

    // Para yatırma
    public void paraYatir(Hesap hesap, double miktar) {
        if (miktar <= 0) {
            throw new IllegalArgumentException("Miktar pozitif olmalı");
        }

        double yeniBakiye = hesap.getBakiye() + miktar;
        hesap.setBakiye(yeniBakiye);
    }

    // Para çekme
    public void paraCek(Hesap hesap, double miktar) {
        if (miktar <= 0) {
            throw new IllegalArgumentException("Miktar pozitif olmalı");
        }

        if (hesap.getBakiye() < miktar) {
            throw new IllegalStateException("Yetersiz bakiye");
        }

        double yeniBakiye = hesap.getBakiye() - miktar;
        hesap.setBakiye(yeniBakiye);
    }

    // Güncel bakiyeyi döndür
    public double bakiyeGoster(Hesap hesap) {

        return hesap.getBakiye();
    }

    // Hesaba ait işlem ekle
    public void islemEkle(Hesap hesap, Islem islem) {
        int hesapNo = hesap.getHesapNo();

        List<Islem> liste = hesapIslemHaritasi.get(hesapNo);
        if (liste == null) {
            liste = new ArrayList<>();
            hesapIslemHaritasi.put(hesapNo, liste);
        }

        liste.add(islem);
    }

    // Hesaba ait işlem geçmişini döndür
    public List<Islem> islemGecmisiniGoster(Hesap hesap) {
        int hesapNo = hesap.getHesapNo();

        List<Islem> liste = hesapIslemHaritasi.get(hesapNo);
        if (liste == null) {
            return List.of();
        }

        return new ArrayList<>(liste);
    }
}
