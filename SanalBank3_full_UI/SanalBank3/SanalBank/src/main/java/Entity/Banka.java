package Entity;

public class Banka {
    private int bankaId; //PK
    private String isim;
    private String merkezAdres;
    private String telefon;

    public Banka(int bankaId, String isim, String merkezAdres, String telefon) {
        this.bankaId = bankaId;
        this.isim = isim;
        this.merkezAdres = merkezAdres;
        this.telefon = telefon;
    }

    public int getBankaId() {
        return bankaId;
    }

    public void setBankaId(int bankaId) {
        this.bankaId = bankaId;
    }

    public String getIsim() {
        return isim;
    }

    public void setIsim(String isim) {
        this.isim = isim;
    }

    public String getMerkezAdres() {
        return merkezAdres;
    }

    public void setMerkezAdres(String merkezAdres) {
        this.merkezAdres = merkezAdres;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }
}
