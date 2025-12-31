package Factory;

import Entity.BankaKarti;
import Entity.Kart;
import Entity.KrediKarti;

import java.time.LocalDate;

public class KartFactory {  // Kredi ve Banka kartı nesnesi oluşumu Factory ile sağlandı
    public static BankaKarti bankaKartiOlustur(int kartNo, LocalDate sonKullanma, int cvv, int musteriId, int hesapNo, int paraLimiti) {
        return new BankaKarti(kartNo,sonKullanma,cvv,musteriId,hesapNo,paraLimiti);
    }

    public static KrediKarti krediKartiOlustur(int kartNo, LocalDate sonKullanma, int cvv, int musteriId, double limit, double borc, int hesapNo) {
        return new KrediKarti(kartNo,sonKullanma,cvv,musteriId,limit,borc,hesapNo);
    }
}
