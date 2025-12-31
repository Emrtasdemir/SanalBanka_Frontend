package Service;

import Entity.IslemKanali;

public class IslemKanaliService {


    public String getKanalBilgisi(IslemKanali kanal) {
        if (kanal == null) {
            return "Kanal bulunamadı";
        }

        return kanal.getKanalKodu() + " - " + kanal.getKanalAdi();
    }


    public boolean kanalKoduGecerliMi(int kod) {
        return kod == 1 || kod == 2 || kod == 3;
    }
}
