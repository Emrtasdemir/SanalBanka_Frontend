package Entity;

public class IslemKanali {

    private int kanalKodu; // PK
    private String kanalAdi;

    public IslemKanali(int kanalKodu, String kanalAdi) {
        this.kanalKodu = kanalKodu;
        this.kanalAdi = kanalAdi;
    }

    public int getKanalKodu() {
        return kanalKodu;
    }

    public void setKanalKodu(int kanalKodu) {
        this.kanalKodu = kanalKodu;
    }

    public String getKanalAdi() {
        return kanalAdi;
    }

    public void setKanalAdi(String kanalAdi) {
        this.kanalAdi = kanalAdi;
    }
}
