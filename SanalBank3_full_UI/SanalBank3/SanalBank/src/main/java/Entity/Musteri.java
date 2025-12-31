package Entity;

public class Musteri {
    private int musteriId; //PK
    private String ad;
    private String soyad;
    private String tcNo;

    private String sifre;
    private String email;
    private String telefon;
    private String adres;
    private int subeId; // FK BankaŞubesi

    public Musteri(int musteriId, String ad, String soyad, String tcNo, String email, String telefon, String adres, int subeId) {
        this.musteriId = musteriId;
        this.ad = ad;
        this.soyad = soyad;
        this.tcNo = tcNo;
        this.sifre = tcNo;
        this.email = email;
        this.telefon = telefon;
        this.adres = adres;
        this.subeId = subeId;
    }

    public Musteri(int musteriId, String ad, String soyad, String tcNo, String sifre, String email, String telefon, String adres, int subeId) {
        this.musteriId = musteriId;
        this.ad = ad;
        this.soyad = soyad;
        this.tcNo = tcNo;
        this.sifre = sifre;
        this.email = email;
        this.telefon = telefon;
        this.adres = adres;
        this.subeId = subeId;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public void setMusteriId(int musteriId) {
        this.musteriId = musteriId;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getTcNo() {
        return tcNo;
    }

    public void setTcNo(String tcNo) {
        this.tcNo = tcNo;
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public int getSubeId() {
        return subeId;
    }

    public void setSubeId(int subeId) {
        this.subeId = subeId;
    }
}
