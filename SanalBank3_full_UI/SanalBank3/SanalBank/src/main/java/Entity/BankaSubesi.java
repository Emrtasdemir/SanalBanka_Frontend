package Entity;

public class BankaSubesi {
    private int subeId; //PK
    private String isim;
    private String adres;
    private String telefon;
    private int bankaId;  // FK Müşteri

    public BankaSubesi(int subeId, String isim, String adres, String telefon, int bankaId) {
        this.subeId = subeId;
        this.isim = isim;
        this.adres = adres;
        this.telefon = telefon;
        this.bankaId = bankaId;
    }

    public int getSubeId() {
        return subeId;
    }

    public void setSubeId(int subeId) {
        this.subeId = subeId;
    }

    public String getIsim() {
        return isim;
    }

    public void setIsim(String isim) {
        this.isim = isim;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public int getBankaId() {
        return bankaId;
    }

    public void setBankaId(int bankaId) {
        this.bankaId = bankaId;
    }
}
