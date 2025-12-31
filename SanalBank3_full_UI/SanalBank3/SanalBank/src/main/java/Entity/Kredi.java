package Entity;

public class Kredi {
    private int krediId;       // PK, zorunlu
    private double miktar;     // zorunlu
    private int musteriId;     // FK, zorunlu
    private double faiz;       // zorunlu

    private int vade;          // opsiyonel
    private boolean erkenOdeme; // opsiyonel
    private String aciklama;    // opsiyonel

    // private constructor, Builder üzerinden oluşturulacak
    private Kredi(Builder builder) {
        this.krediId = builder.krediId;
        this.miktar = builder.miktar;
        this.musteriId = builder.musteriId;
        this.faiz = builder.faiz;
        this.vade = builder.vade;
        this.erkenOdeme = builder.erkenOdeme;
        this.aciklama = builder.aciklama;
    }

    // Builder sınıfı
    public static class Builder {
        // zorunlu alanlar
        private int krediId;
        private double miktar;
        private int musteriId;
        private double faiz;

        // opsiyonel alanlar
        private int vade = 12;
        private boolean erkenOdeme = false;
        private String aciklama = "";

        // Builder constructor zorunlu alanlar için
        public Builder(int krediId, double miktar, int musteriId, double faiz) {
            this.krediId = krediId;
            this.miktar = miktar;
            this.musteriId = musteriId;
            this.faiz = faiz;
        }

        // opsiyonel setter’lar
        public Builder vade(int vade) {
            this.vade = vade;
            return this;
        }

        public Builder erkenOdeme(boolean erkenOdeme) {
            this.erkenOdeme = erkenOdeme;
            return this;
        }

        public Builder aciklama(String aciklama) {
            this.aciklama = aciklama;
            return this;
        }

        public Kredi build() {

            return new Kredi(this);
        }
    }


    public int getKrediId() {
        return krediId;
    }

    public double getMiktar() {
        return miktar;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public double getFaiz() {
        return faiz;
    }

    public int getVade() {
        return vade;
    }

    public boolean isErkenOdeme() {
        return erkenOdeme;
    }

    public String getAciklama() {
        return aciklama;
    }




}
