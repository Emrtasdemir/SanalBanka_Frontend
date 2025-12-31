package Service;

import Entity.Dekont;

import java.time.format.DateTimeFormatter;

public class DekontService {

    // Konsola dekont çıktısı yazar
    public void dekontYazdir(Dekont dekont) {
        System.out.println(formatDekont(dekont));
    }

    // Ekranda dekont göster
    public void dekontGoster(Dekont dekont) {
        System.out.println(formatDekont(dekont));
    }

    // PDF oluşturma
    public void pdfOlustur(Dekont dekont) {
        System.out.println("PDF oluşturma işlemi (simülasyon):");
        System.out.println(formatDekont(dekont));
    }

    // Ortak formatlama metodu
    private String formatDekont(Dekont dekont) {
        if (dekont == null) {
            return "Dekont bulunamadı";
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        return "Dekont No : " + dekont.getDekontNO()
                + "\nIslem Id : " + dekont.getIslemID()
                + "\nTarih    : " + dekont.getTarih().format(formatter)
                + "\nDetay    : " + dekont.getDetay();
    }
}

