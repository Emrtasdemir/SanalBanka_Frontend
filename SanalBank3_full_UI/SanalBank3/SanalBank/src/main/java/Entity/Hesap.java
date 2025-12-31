package Entity;

public class Hesap {
    private int hesapNo;         // zorunlu
    private double bakiye;       // zorunlu
    private String hesapTipi;    // zorunlu
    private int musteriId;       // zorunlu FK

    private String aciklama;     // opsiyonel
    private boolean aktif;       // opsiyonel

    // private constructor, Builder üzerinden oluşturulacak
    private Hesap(Builder builder) {
        this.hesapNo = builder.hesapNo;
        this.bakiye = builder.bakiye;
        this.hesapTipi = builder.hesapTipi;
        this.musteriId = builder.musteriId;
        this.aciklama = builder.aciklama;
        this.aktif = builder.aktif;
    }

    // Builder sınıfı
    public static class Builder {
        // zorunlu alanlar
        private int hesapNo;
        private double bakiye;
        private String hesapTipi;
        private int musteriId;

        // opsiyonel alanlar
        private String aciklama = "";
        private boolean aktif = true;

        // Builder constructor zorunlu alanlar için
        public Builder(int hesapNo, double bakiye, String hesapTipi, int musteriId) {
            this.hesapNo = hesapNo;
            this.bakiye = bakiye;
            this.hesapTipi = hesapTipi;
            this.musteriId = musteriId;
        }

        // opsiyonel setter methodları
        public Builder aciklama(String aciklama) {
            this.aciklama = aciklama;
            return this;
        }

        public Builder aktif(boolean aktif) {
            this.aktif = aktif;
            return this;
        }

        public Hesap build() {

            return new Hesap(this);
        }
    }


    public int getHesapNo() {
        return hesapNo;
    }

    public double getBakiye() {
        return bakiye;
    }

    public String getHesapTipi() {
        return hesapTipi;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public String getAciklama() {
        return aciklama;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setBakiye(double bakiye) {
        this.bakiye = bakiye;
    }





}
