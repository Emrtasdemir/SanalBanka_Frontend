package Entity;

import java.util.List;

public class Giris {
    private int loginId; // Pk
    private List<Musteri> kullanicilar;
    private List<Musteri> aktifOturumlar;
    private int musteriId; // FK
}
