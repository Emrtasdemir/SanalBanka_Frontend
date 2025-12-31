package ui;

import Entity.BankaSubesi;
import Entity.Musteri;
import Service.BankaService;

/**
 * UI katmanının ihtiyaç duyduğu minimum oturum bilgisini tutar.
 * (Proje yapısını bozmadan, servisleri UI'dan izole etmek için.)
 */
public class UiSession {

    private final BankaService bankaService;

    private BankaSubesi varsayilanSube;
    private BankaSubesi seciliSube;
    private Musteri aktifMusteri;

    public UiSession(BankaService bankaService) {
        this.bankaService = bankaService;
    }

    public BankaService getBankaService() {
        return bankaService;
    }

    public BankaSubesi getVarsayilanSube() {
        return varsayilanSube;
    }

    public void setVarsayilanSube(BankaSubesi varsayilanSube) {
        this.varsayilanSube = varsayilanSube;
        if (this.seciliSube == null) {
            this.seciliSube = varsayilanSube;
        }
    }

    public BankaSubesi getSeciliSube() {
        return seciliSube != null ? seciliSube : varsayilanSube;
    }

    public void setSeciliSube(BankaSubesi seciliSube) {
        this.seciliSube = seciliSube;
    }

    public Musteri getAktifMusteri() {
        return aktifMusteri;
    }

    public void setAktifMusteri(Musteri aktifMusteri) {
        this.aktifMusteri = aktifMusteri;
    }

    public void clearSession() {
        this.aktifMusteri = null;
    }
}
