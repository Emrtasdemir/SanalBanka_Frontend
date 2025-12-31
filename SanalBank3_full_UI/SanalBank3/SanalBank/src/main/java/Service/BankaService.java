package Service;

import Entity.Banka;
import Entity.BankaSubesi;
import Entity.BankaKarti;
import Entity.Hesap;
import Entity.Kredi;
import Entity.KrediKarti;
import Entity.Kart;
import Entity.Musteri;
import Entity.Islem;
import Entity.Dekont;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

public class BankaService {  // Singleton + Facade

    // ========= Singleton =========

    private static volatile BankaService instance;

    private BankaService() { }

    public static BankaService getInstance() {
        if (instance == null) {                      // 1. kontrol
            synchronized (BankaService.class) {
                if (instance == null) {              // 2. kontrol
                    instance = new BankaService();
                }
            }
        }
        return instance;
    }

    // Banka / Şube / Müşteri verileri

    private Banka banka;
    private final List<BankaSubesi> subeler = new ArrayList<>();
    private final List<Musteri> musteriler = new ArrayList<>();

    // Dekontlar
    private final List<Dekont> dekontlar = new ArrayList<>();

    //İç servisler (Facade'in kullandıkları)

    private final BankaSubesiService bankaSubesiService = new BankaSubesiService();
    private final MusteriService musteriService = new MusteriService();
    private final GirisService girisService = new GirisService();
    // Hesap servisinin gerçek implementasyonu
    private final HesapService hesapServiceImpl = new HesapService();
    // Proxy üzerinden yetkilendirilmiş hesap işlemleri
    private final IHesapService hesapService =
            new GuvenliHesapServiceProxy(hesapServiceImpl, girisService);
    private final BankaKartiService bankaKartiService = new BankaKartiService();
    private final KrediKartiService krediKartiService = new KrediKartiService();
    private final KrediService krediService = new KrediService();
    private final IslemService islemService = new IslemService();
    private final DekontService dekontService = new DekontService();
    private final IslemKanaliService islemKanaliService = new IslemKanaliService();

    //Banka İşlemleri

    public void bankaKur(Banka banka) {

        this.banka = banka;
    }

    public Banka getBanka() {

        return banka;
    }

    public void bankaBilgileriGuncelle(Banka banka, String yeniBilgi) {
        if (banka == null) {
            throw new IllegalArgumentException("Banka null olamaz");
        }

        banka.setMerkezAdres(yeniBilgi);
    }

    public void bankaBilgiGoster(Banka banka) {
        if (banka == null) {
            System.out.println("Banka bulunamadı");
            return;
        }

        System.out.println("=== Banka Bilgileri ===");
        System.out.println("Banka Id : " + banka.getBankaId());
        System.out.println("İsim     : " + banka.getIsim());
        System.out.println("Adres    : " + banka.getMerkezAdres());
        System.out.println("Telefon  : " + banka.getTelefon());
    }

    //Şube İşlemleri

    public void subeEkle(BankaSubesi sube) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }
        subeler.add(sube);
    }

    public void subeSil(BankaSubesi sube) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }
        subeler.removeIf(s -> s.getSubeId() == sube.getSubeId());
    }

    public void subeGuncelle(BankaSubesi sube) {
        if (sube == null) {
            throw new IllegalArgumentException("Şube null olamaz");
        }

        for (int i = 0; i < subeler.size(); i++) {
            BankaSubesi mevcut = subeler.get(i);
            if (mevcut.getSubeId() == sube.getSubeId()) {
                mevcut.setIsim(sube.getIsim());
                mevcut.setAdres(sube.getAdres());
                mevcut.setTelefon(sube.getTelefon());
                mevcut.setBankaId(sube.getBankaId());
                return;
            }
        }
    }

    public List<BankaSubesi> subeleriListele() {
        return new ArrayList<>(subeler);
    }

    // Müşteri İşlemleri

    public void musteriEkle(Musteri musteri) {
        if (musteri == null) {
            throw new IllegalArgumentException("Müşteri null olamaz");
        }
        musteriler.add(musteri);
    }

    public Musteri musteriGoruntule(int musteriId) {
        for (Musteri m : musteriler) {
            if (m.getMusteriId() == musteriId) {
                return m;
            }
        }
        return null;
    }

    public List<Musteri> musterileriListele() {
        return new ArrayList<>(musteriler);
    }

    // Müşteriyi şubeye bağla
    public void musteriSubeyeEkle(BankaSubesi sube, Musteri musteri) {
        bankaSubesiService.musteriEkle(sube, musteri);
        if (!musteriler.contains(musteri)) {
            musteriler.add(musteri);
        }
    }

    public void musteriBilgiGoruntule(Musteri musteri) {
        musteriService.bilgiGoruntule(musteri);
    }

    public void musteriAdresGuncelle(Musteri musteri, String yeniAdres) {
        musteriService.bilgiGuncelle(musteri, yeniAdres);
    }


    public void musteriIletisimGuncelle(Musteri musteri, String email, String telefon, String adres) {
        musteriService.iletisimBilgisiGuncelle(musteri, email, telefon, adres);
    }


    public BankaSubesi subeBul(int subeId) {
        for (BankaSubesi s : subeler) {
            if (s.getSubeId() == subeId) return s;
        }
        return null;
    }


    public double krediFaiziHesapla(double miktar, int vadeAy) {
        if (miktar <= 0) throw new IllegalArgumentException("Miktar pozitif olmalı");
        if (vadeAy <= 0) throw new IllegalArgumentException("Vade pozitif olmalı");


        double faiz = 2.19;
        if (vadeAy > 12) faiz += 0.25;
        if (vadeAy > 24) faiz += 0.35;
        if (vadeAy > 48) faiz += 0.45;

        if (miktar >= 50_000) faiz += 0.20;
        if (miktar >= 100_000) faiz += 0.25;


        return Math.round(faiz * 100.0) / 100.0;
    }

    //Giriş / Çıkış İşlemleri

    public void girisYap(Musteri musteri, String sifre) {

        girisService.girisYap(musteri, sifre);
    }


    public boolean girisYapKontrollu(Musteri musteri, String sifre) {
        if (musteri == null) {
            throw new IllegalArgumentException("Musteri null olamaz");
        }

        boolean ok = girisService.sifreDogrula(musteri, sifre);
        if (ok) {
            girisService.girisYap(musteri, sifre);
        }
        return ok;
    }

    public boolean oturumAktifMi(Musteri musteri) {
        return girisService.oturumAktifMi(musteri);
    }

    public void cikisYap(Musteri musteri) {

        girisService.cikisYap(musteri);
    }

    //Hesap İşlemleri (Proxy üzerinden)

    public void hesapAc(BankaSubesi sube, Musteri musteri, Hesap hesap) {
        bankaSubesiService.hesapEkle(sube, hesap);
        musteriService.hesapEkle(musteri, hesap);
    }


    public List<Hesap> hesaplariListele(Musteri musteri) {
        return musteriService.hesaplariListele(musteri);
    }


    public Hesap hesapBul(int hesapNo) {
        for (BankaSubesi sube : subeler) {
            Hesap h = bankaSubesiService.hesapAra(sube, hesapNo);
            if (h != null) {
                return h;
            }
        }
        return null;
    }

    public void paraYatir(Hesap hesap, double miktar) {
        hesapService.paraYatir(hesap, miktar);
    }

    public void paraCek(Hesap hesap, double miktar) {
        hesapService.paraCek(hesap, miktar);
    }

    public double bakiyeGoster(Hesap hesap) {
        return hesapService.bakiyeGoster(hesap);
    }

    // İşlem geçmişi

    public void islemEkle(Hesap hesap, Islem islem) {
        // Proxy'deki yetki kontrolünü burada uygular
        if (!girisService.oturumAktifMi(hesap.getMusteriId())) {
            throw new SecurityException("Önce sisteme giriş yapılmalı (aktif oturum yok)."
            );
        }
        hesapServiceImpl.islemEkle(hesap, islem);
    }

    public List<Islem> islemGecmisiniGoster(Hesap hesap) {
        if (!girisService.oturumAktifMi(hesap.getMusteriId())) {
            throw new SecurityException("Önce sisteme giriş yapılmalı (aktif oturum yok)."
            );
        }
        return hesapServiceImpl.islemGecmisiniGoster(hesap);
    }

    //Kart İşlemleri

    public void kartEkle(Musteri musteri, Kart kart) {
        musteriService.kartEkle(musteri, kart);
    }

    public List<Kart> kartlariListele(Musteri musteri) {
        return musteriService.kartlariListele(musteri);
    }

    public void bankaKartiBilgiGoster(BankaKarti kart) {
        bankaKartiService.kartBilgisiGoster(kart);
    }

    public void krediKartiBilgiGoster(KrediKarti kart) {
        krediKartiService.kartBilgisiGoster(kart);
    }

    //Kredi İşlemleri

    public void krediBasvuruYap(Musteri musteri, Kredi kredi) {
        musteriService.krediBasvuru(musteri, kredi);
    }

    public List<Kredi> kredileriListele(Musteri musteri) {
        return musteriService.kredileriListele(musteri);
    }

    public String krediDurumuGoster(Kredi kredi) {
        return krediService.krediDurumuGoster(kredi);
    }

    //İşlem / Dekont

    public void islemGerceklestir(Islem islem) {
        islemService.islemGerceklestir(islem);
    }

    public Dekont dekontOlustur(Islem islem) {
        Dekont d = islemService.dekontOlustur(islem);
        dekontKaydet(d);
        return d;
    }


    public Dekont dekontOlustur(Islem islem, String detay) {
        Dekont d = islemService.dekontOlustur(islem);
        if (detay != null && !detay.isBlank()) {
            d.setDetay(detay);
        }
        dekontKaydet(d);
        return d;
    }


    public Dekont dekontBul(int islemId) {
        for (Dekont d : dekontlar) {
            if (d.getIslemID() == islemId) {
                return d;
            }
        }
        return null;
    }

    private void dekontKaydet(Dekont dekont) {
        if (dekont == null) return;
        dekontlar.removeIf(d -> d.getIslemID() == dekont.getIslemID());
        dekontlar.add(dekont);
    }


    public void islemEkleSistem(Hesap hesap, Islem islem) {
        hesapServiceImpl.islemEkle(hesap, islem);
    }


    public Dekont havaleYap(Hesap gonderen, int aliciHesapNo, double miktar, String aciklama,
                            int islemIdGonderen, int islemIdAlici) {
        if (gonderen == null) throw new IllegalArgumentException("Gönderen hesap seçilmeli");
        if (miktar <= 0) throw new IllegalArgumentException("Miktar pozitif olmalı");

        Hesap alici = hesapBul(aliciHesapNo);
        if (alici == null) throw new IllegalArgumentException("Alıcı hesap bulunamadı: " + aliciHesapNo);
        if (alici.getHesapNo() == gonderen.getHesapNo()) {
            throw new IllegalArgumentException("Aynı hesaba havale yapılamaz");
        }

        // Para transferi
        hesapService.paraCek(gonderen, miktar);      // proxy: gönderende oturum ister
        hesapServiceImpl.paraYatir(alici, miktar);   // sistem: alıcıya yatırma

        LocalDateTime now = LocalDateTime.now();

        // İşlem kayıtları
        Islem islemG = new Islem(islemIdGonderen, "Havale Gönderim", miktar, now, gonderen.getHesapNo());
        Islem islemA = new Islem(islemIdAlici, "Havale Alım", miktar, now, alici.getHesapNo());

        // Gönderen: oturum şartlı
        islemEkle(gonderen, islemG);
        // Alıcı: sistem ekler
        islemEkleSistem(alici, islemA);

        // Dekontlar
        String detayG = "İşlem: Havale Gönderim"
                + "\nGönderen Hesap: " + gonderen.getHesapNo()
                + "\nAlıcı Hesap: " + alici.getHesapNo()
                + (aciklama != null && !aciklama.isBlank() ? "\nAçıklama: " + aciklama.trim() : "");

        String detayA = "İşlem: Havale Alım"
                + "\nGönderen Hesap: " + gonderen.getHesapNo()
                + "\nAlıcı Hesap: " + alici.getHesapNo()
                + (aciklama != null && !aciklama.isBlank() ? "\nAçıklama: " + aciklama.trim() : "");

        dekontOlustur(islemA, detayA); // alıcı dekontunu da kaydet
        return dekontOlustur(islemG, detayG);
    }

    public void dekontYazdir(Dekont dekont) {
        dekontService.dekontYazdir(dekont);
    }
}


