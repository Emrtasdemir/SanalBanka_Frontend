package Service;

import Entity.Hesap;

public interface IHesapService {

    void paraYatir(Hesap hesap, double miktar);

    void paraCek(Hesap hesap, double miktar);

    double bakiyeGoster(Hesap hesap);
}

