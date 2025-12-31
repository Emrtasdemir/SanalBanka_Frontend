package Service;

import Entity.Hesap;

public class GuvenliHesapServiceProxy implements IHesapService {

    private final IHesapService hedef;
    private final GirisService girisService;

    public GuvenliHesapServiceProxy(IHesapService hedef, GirisService girisService) {
        this.hedef = hedef;
        this.girisService = girisService;
    }

    private void yetkiKontrol(Hesap hesap) {
        int musteriId = hesap.getMusteriId();
        if (!girisService.oturumAktifMi(musteriId)) {
            throw new SecurityException("Önce sisteme giriş yapılmalı (aktif oturum yok).");
        }
    }

    @Override
    public void paraYatir(Hesap hesap, double miktar) {
        yetkiKontrol(hesap);
        hedef.paraYatir(hesap, miktar);
    }

    @Override
    public void paraCek(Hesap hesap, double miktar) {
        yetkiKontrol(hesap);
        hedef.paraCek(hesap, miktar);
    }

    @Override
    public double bakiyeGoster(Hesap hesap) {
        yetkiKontrol(hesap);
        return hedef.bakiyeGoster(hesap);
    }
}
