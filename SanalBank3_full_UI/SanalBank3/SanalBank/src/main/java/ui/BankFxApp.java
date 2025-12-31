package ui;

import Entity.BankaKarti;
import Entity.BankaSubesi;
import Entity.Dekont;
import Entity.Hesap;
import Entity.Islem;
import Entity.Kart;
import Entity.Kredi;
import Entity.KrediKarti;
import Entity.Musteri;
import Factory.KartFactory;
import Service.BankaService;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * JavaFX ile "internet bankacılığı" benzeri profesyonel masaüstü arayüz.
 * - Service/Entity katmanına dokunmadan (sadece BankaService'e küçük facade ekleri) çalışır.
 * - Menü, dashboard, hesaplar, para işlemleri, hareketler, kartlar, krediler, profil.
 */
public class BankFxApp extends Application {

    private final BankaService banka = BankaService.getInstance();
    private final UiSession session = new UiSession(banka);

    private Scene scene;

    @Override
    public void start(Stage stage) {
        session.setVarsayilanSube(Bootstrap.seedDemo(banka));

        scene = new Scene(new LoginView(stage), 1200, 760);
        scene.getStylesheets().add(getClass().getResource("/ui/styles.css").toExternalForm());

        stage.setTitle("Sanal Banka");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    private void showLogin(Stage stage) {
        session.clearSession();
        scene.setRoot(new LoginView(stage));
    }

    private void showMain(Stage stage) {
        scene.setRoot(new MainView(stage));
    }

    // ============================
    // Login View
    // ============================

    private class LoginView extends BorderPane {

        private final ObservableList<Musteri> musterilerObs = FXCollections.observableArrayList();
        private final ObservableList<BankaSubesi> subelerObs = FXCollections.observableArrayList();

        private ComboBox<BankaSubesi> cbSube;
        private ComboBox<Musteri> cbMusteri;

        private final Random rnd = new Random();

        LoginView(Stage stage) {
            getStyleClass().addAll("app-root", "login-root");
            setPadding(new Insets(20));
            setCenter(createLoginPanel(stage));

            refreshSubeler();
            refreshMusteriler();
        }

        private void refreshSubeler() {
            subelerObs.setAll(banka.subeleriListele());
            subelerObs.sort(Comparator.comparingInt(BankaSubesi::getSubeId));

            // İlk açılışta seçili şubeyi varsayılan yap
            if (session.getSeciliSube() == null && !subelerObs.isEmpty()) {
                session.setSeciliSube(subelerObs.get(0));
            }

            if (cbSube != null) {
                cbSube.getSelectionModel().select(session.getSeciliSube());
            }
        }

        private Node createLoginPanel(Stage stage) {
            VBox wrap = new VBox(16);
            wrap.getStyleClass().add("login-panel");
            wrap.setPadding(new Insets(32));
            wrap.setMaxWidth(480);

            Label header = new Label("İnternet Şubesi Giriş");
            header.getStyleClass().add("h1");

            Label desc = new Label("Şube ve müşteri seçin, şifreniz ile giriş yapın.");
            desc.getStyleClass().add("muted");

            cbSube = new ComboBox<>(subelerObs);
            cbSube.setPromptText("Şube seç");
            cbSube.setMaxWidth(Double.MAX_VALUE);
            cbSube.setConverter(new StringConverter<>() {
                @Override
                public String toString(BankaSubesi s) {
                    if (s == null) return "";
                    return s.getSubeId() + " • " + s.getIsim();
                }

                @Override
                public BankaSubesi fromString(String s) {
                    return null;
                }
            });
            cbSube.valueProperty().addListener((obs, o, n) -> {
                if (n != null) {
                    session.setSeciliSube(n);
                    refreshMusteriler();
                }
            });
            cbSube.getSelectionModel().select(session.getSeciliSube());

            cbMusteri = new ComboBox<>(musterilerObs);
            cbMusteri.setPromptText("Müşteri seç");
            cbMusteri.setMaxWidth(Double.MAX_VALUE);
            cbMusteri.setConverter(new StringConverter<>() {
                @Override
                public String toString(Musteri m) {
                    if (m == null) return "";
                    return m.getMusteriId() + " - " + m.getAd() + " " + m.getSoyad();
                }

                @Override
                public Musteri fromString(String s) {
                    return null;
                }
            });

            PasswordField pf = new PasswordField();
            pf.setPromptText("Şifre");
            pf.setMaxWidth(Double.MAX_VALUE);

            Button btnLogin = new Button("Giriş Yap");
            btnLogin.getStyleClass().add("primary");
            btnLogin.setMaxWidth(Double.MAX_VALUE);

            Button btnRefresh = new Button("Listeyi Yenile");
            btnRefresh.getStyleClass().add("secondary");
            btnRefresh.setMaxWidth(Double.MAX_VALUE);

            Separator sep = new Separator();

            Label regHeader = new Label("Yeni Müşteri Oluştur (Demo)");
            regHeader.getStyleClass().add("h2");

            GridPane form = new GridPane();
            form.setHgap(10);
            form.setVgap(10);

            // Kayıt için şube seçimi (5 şube arasından)
            ComboBox<BankaSubesi> cbRegSube = new ComboBox<>(subelerObs);
            cbRegSube.setPromptText("Şube seç");
            cbRegSube.setMaxWidth(Double.MAX_VALUE);
            cbRegSube.setConverter(new StringConverter<>() {
                @Override
                public String toString(BankaSubesi s) {
                    if (s == null) return "";
                    return s.getSubeId() + " • " + s.getIsim();
                }

                @Override
                public BankaSubesi fromString(String s) {
                    return null;
                }
            });
            // Kullanıcı isterse değiştirebilir; varsayılan olarak üstte seçili şubeyi getir
            cbRegSube.getSelectionModel().select(session.getSeciliSube());

            TextField tfAd = new TextField();
            tfAd.setPromptText("Ad");
            TextField tfSoyad = new TextField();
            tfSoyad.setPromptText("Soyad");
            TextField tfTc = new TextField();
            tfTc.setPromptText("TC No (11 hane)");
            TextField tfEmail = new TextField();
            tfEmail.setPromptText("E-mail");
            TextField tfTel = new TextField();
            tfTel.setPromptText("Telefon");
            TextField tfAdres = new TextField();
            tfAdres.setPromptText("Adres");

            PasswordField pfReg1 = new PasswordField();
            pfReg1.setPromptText("Şifre (örn: 1234)");
            PasswordField pfReg2 = new PasswordField();
            pfReg2.setPromptText("Şifre (tekrar)");

            form.add(new Label("Kayıt Şubesi"), 0, 0);
            form.add(cbRegSube, 1, 0);

            form.add(new Label("Ad"), 0, 1);
            form.add(tfAd, 1, 1);
            form.add(new Label("Soyad"), 0, 2);
            form.add(tfSoyad, 1, 2);
            form.add(new Label("TC No"), 0, 3);
            form.add(tfTc, 1, 3);
            form.add(new Label("E-mail"), 0, 4);
            form.add(tfEmail, 1, 4);
            form.add(new Label("Telefon"), 0, 5);
            form.add(tfTel, 1, 5);
            form.add(new Label("Adres"), 0, 6);
            form.add(tfAdres, 1, 6);

            form.add(new Label("Şifre"), 0, 7);
            form.add(pfReg1, 1, 7);
            form.add(new Label("Şifre Tekrar"), 0, 8);
            form.add(pfReg2, 1, 8);

            Button btnCreate = new Button("Müşteri Oluştur + Hesap Aç");
            btnCreate.getStyleClass().add("secondary");
            btnCreate.setMaxWidth(Double.MAX_VALUE);

            // Actions
            btnRefresh.setOnAction(e -> refreshMusteriler());

            btnLogin.setOnAction(e -> {
                Musteri secili = cbMusteri.getValue();
                String sifre = pf.getText();

                if (secili == null) {
                    showError("Müşteri seçmelisin.");
                    return;
                }
                if (sifre == null || sifre.isBlank()) {
                    showError("Şifre boş olamaz.");
                    return;
                }

                boolean ok = banka.girisYapKontrollu(secili, sifre.trim());
                if (!ok) {
                    showError("Giriş başarısız. Demo kullanıcılar için şifre: 1234");
                    return;
                }

                session.setAktifMusteri(secili);
                showMain(stage);
            });

            btnCreate.setOnAction(e -> {
                String ad = tfAd.getText().trim();
                String soyad = tfSoyad.getText().trim();
                String tc = tfTc.getText().trim();
                String email = tfEmail.getText().trim();
                String tel = tfTel.getText().trim();
                String adres = tfAdres.getText().trim();
                String sifre1 = pfReg1.getText() == null ? "" : pfReg1.getText().trim();
                String sifre2 = pfReg2.getText() == null ? "" : pfReg2.getText().trim();

                if (ad.isBlank() || soyad.isBlank() || tc.isBlank()) {
                    showError("Ad, soyad ve TC no zorunlu.");
                    return;
                }
                if (tc.length() != 11) {
                    showError("TC No 11 hane olmalı.");
                    return;
                }

                if (sifre1.isBlank()) {
                    showError("Şifre zorunlu.");
                    return;
                }
                if (sifre1.length() < 4) {
                    showError("Şifre en az 4 karakter olmalı.");
                    return;
                }
                if (!sifre1.equals(sifre2)) {
                    showError("Şifreler uyuşmuyor.");
                    return;
                }

                int yeniMusteriId = banka.musterileriListele().stream()
                        .mapToInt(Musteri::getMusteriId)
                        .max().orElse(1000) + 1;

                BankaSubesi seciliSube = cbRegSube.getValue();
                if (seciliSube == null) {
                    showError("Kayıt için şube seçmelisin.");
                    return;
                }

                Musteri yeni = new Musteri(
                        yeniMusteriId,
                        ad,
                        soyad,
                        tc,
                        sifre1,
                        email,
                        tel,
                        adres,
                        seciliSube.getSubeId()
                );

                banka.musteriSubeyeEkle(seciliSube, yeni);

                int yeniHesapNo = nextHesapNo();
                Hesap hesap = new Hesap.Builder(yeniHesapNo, 0, "Vadesiz", yeni.getMusteriId())
                        .aciklama("Otomatik açılan hesap")
                        .build();
                banka.hesapAc(seciliSube, yeni, hesap);

                // Yeni müşteri için otomatik banka kartı üret
                int kartNo = nextKartNo();
                int cvv = 100 + rnd.nextInt(900);
                Kart bankaKarti = KartFactory.bankaKartiOlustur(
                        kartNo,
                        LocalDate.now().plusYears(3),
                        cvv,
                        yeni.getMusteriId(),
                        hesap.getHesapNo(),
                        20000
                );
                banka.kartEkle(yeni, bankaKarti);

                // Kayıt hangi şubedeyse, listeleme de o şubeye geçsin (kullanıcı hemen görebilsin)
                session.setSeciliSube(seciliSube);
                cbSube.getSelectionModel().select(seciliSube);

                refreshMusteriler();
                showInfo("Müşteri oluşturuldu", "Müşteri Id: " + yeniMusteriId
                        + "\nŞube: " + seciliSube.getIsim()
                        + "\nHesap No: " + yeniHesapNo
                        + "\nKart No: " + kartNo
                        + "\nŞifre: " + sifre1);

                tfAd.clear();
                tfSoyad.clear();
                tfTc.clear();
                tfEmail.clear();
                tfTel.clear();
                tfAdres.clear();
                pfReg1.clear();
                pfReg2.clear();
            });

            wrap.getChildren().addAll(
                    header,
                    desc,
                    new Label("Şube"),
                    cbSube,
                    new Label("Müşteri"),
                    cbMusteri,
                    new Label("Şifre"),
                    pf,
                    btnLogin,
                    btnRefresh,
                    sep,
                    regHeader,
                    form,
                    btnCreate
            );

            // Form alanı uzadığında "Kayıt Ol" butonu görünmeyebiliyor.
            // Bu yüzden login panelini ScrollPane içine alıyoruz.
            ScrollPane sp = new ScrollPane(wrap);
            sp.setFitToWidth(true);
            sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            sp.getStyleClass().add("login-scroll");

            BorderPane container = new BorderPane();
            container.setCenter(sp);
            BorderPane.setAlignment(sp, Pos.CENTER);
            container.setPadding(new Insets(20));
            return container;
        }

        private int nextHesapNo() {
            // Mevcut müşteri hesaplarından max hesapNo bul
            return banka.musterileriListele().stream()
                    .flatMap(m -> banka.hesaplariListele(m).stream())
                    .mapToInt(Hesap::getHesapNo)
                    .max().orElse(5000) + 1;
        }

        private int nextKartNo() {
            // Tüm müşterilerin kartlarından max kartNo bul
            return banka.musterileriListele().stream()
                    .flatMap(m -> banka.kartlariListele(m).stream())
                    .mapToInt(Kart::getKartNo)
                    .max().orElse(90000000) + 1;
        }

        private void refreshMusteriler() {
            List<Musteri> all = banka.musterileriListele();
            BankaSubesi s = session.getSeciliSube();
            if (s != null) {
                all = all.stream().filter(m -> m.getSubeId() == s.getSubeId()).toList();
            }
            musterilerObs.setAll(all);
            musterilerObs.sort(Comparator.comparingInt(Musteri::getMusteriId));

            // Şube değiştiğinde seçili müşteri düşebilir
            if (cbMusteri != null) {
                cbMusteri.getSelectionModel().clearSelection();
            }
        }
    }

    // ============================
    // Main View
    // ============================

    private class MainView extends BorderPane {

        private final NumberFormat trMoney = NumberFormat.getCurrencyInstance(new Locale("tr", "TR"));
        private final AtomicInteger islemCounter = new AtomicInteger(1);

        private final ObservableList<Hesap> hesaplarObs = FXCollections.observableArrayList();
        private final ObservableList<Islem> hareketlerObs = FXCollections.observableArrayList();
        private final ObservableList<Kart> kartlarObs = FXCollections.observableArrayList();
        private final ObservableList<Kredi> kredilerObs = FXCollections.observableArrayList();

        private final Label lblWelcome = new Label();
        private final Label lblTopBalance = new Label();

        private class OdemeKaynak {
            enum Tip { HESAP, BANKA_KARTI, KREDI_KARTI }

            final Tip tip;
            final Hesap hesap;           // tip=HESAP ise kaynak
            final BankaKarti bankaKarti; // tip=BANKA_KARTI ise
            final KrediKarti krediKarti; // tip=KREDI_KARTI ise
            final Hesap bagliHesap;      // kartlarda bağlı hesap

            private OdemeKaynak(Tip tip, Hesap hesap, BankaKarti bankaKarti, KrediKarti krediKarti, Hesap bagliHesap) {
                this.tip = tip;
                this.hesap = hesap;
                this.bankaKarti = bankaKarti;
                this.krediKarti = krediKarti;
                this.bagliHesap = bagliHesap;
            }

            private OdemeKaynak(Hesap h) {
                this(Tip.HESAP, h, null, null, h);
            }

            private OdemeKaynak(BankaKarti bk, Hesap bagli) {
                this(Tip.BANKA_KARTI, null, bk, null, bagli);
            }

            private OdemeKaynak(KrediKarti kk, Hesap bagli) {
                this(Tip.KREDI_KARTI, null, null, kk, bagli);
            }

            String tipKisa() {
                return switch (tip) {
                    case HESAP -> "Hesap";
                    case BANKA_KARTI -> "Banka Kartı";
                    case KREDI_KARTI -> "Kredi Kartı";
                };
            }

            @Override
            public String toString() {
                return switch (tip) {
                    case HESAP -> "Hesap: " + hesap.getHesapNo() + " • " + hesap.getHesapTipi() + " • " + trMoney.format(hesap.getBakiye());
                    case BANKA_KARTI -> "Banka Kartı: " + bankaKarti.getKartNo()
                            + " • Bağlı Hesap: " + bagliHesap.getHesapNo()
                            + " • Bakiye: " + trMoney.format(bagliHesap.getBakiye());
                    case KREDI_KARTI -> "Kredi Kartı: " + krediKarti.getKartNo()
                            + " • Limit: " + trMoney.format(krediKarti.getLimit())
                            + " • Borç: " + trMoney.format(krediKarti.getBorc());
                };
            }
        }

        private final StackPane content = new StackPane();

        // Pages
        private Node pageDashboard;
        private Node pageAccounts;
        private Node pageMoney;
        private Node pageTransfer;
        private Node pagePayments;
        private Node pageMovements;
        private Node pageCards;
        private Node pageCredits;
        private Node pageProfile;

        MainView(Stage stage) {
            getStyleClass().add("app-root");

            setTop(createTopBar(stage));
            setLeft(createSidebar());
            setCenter(content);

            buildPages();
            refreshAll();
            showPage(pageDashboard);
        }

        private Node createTopBar(Stage stage) {
            HBox bar = new HBox(12);
            bar.getStyleClass().add("topbar");
            bar.setPadding(new Insets(12, 16, 12, 16));
            bar.setAlignment(Pos.CENTER_LEFT);

            Label logo = new Label("🏦");
            logo.getStyleClass().add("topbar-logo");

            Label bankName = new Label(banka.getBanka() != null ? banka.getBanka().getIsim() : "Banka");
            bankName.getStyleClass().add("topbar-title");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            TextField search = new TextField();
            search.setPromptText("Hızlı arama (demo)");
            search.setMaxWidth(260);

            VBox userBox = new VBox(2);
            userBox.setAlignment(Pos.CENTER_RIGHT);

            lblWelcome.getStyleClass().add("topbar-user");
            lblTopBalance.getStyleClass().add("topbar-balance");

            userBox.getChildren().addAll(lblWelcome, lblTopBalance);

            Button btnLogout = new Button("Çıkış");
            btnLogout.getStyleClass().add("secondary");
            btnLogout.setOnAction(e -> {
                if (session.getAktifMusteri() != null) {
                    banka.cikisYap(session.getAktifMusteri());
                }
                showLogin(stage);
            });

            bar.getChildren().addAll(logo, bankName, spacer, search, userBox, btnLogout);
            return bar;
        }

        private Node createSidebar() {
            VBox side = new VBox(8);
            side.getStyleClass().add("sidebar");
            side.setPadding(new Insets(14));
            side.setPrefWidth(240);

            Label menuTitle = new Label("MENÜ");
            menuTitle.getStyleClass().add("sidebar-title");

            Button b1 = navButton("Dashboard", () -> showPage(pageDashboard));
            Button b2 = navButton("Hesaplarım", () -> showPage(pageAccounts));
            Button b3 = navButton("Para İşlemleri", () -> showPage(pageMoney));
            Button b4 = navButton("Havale / EFT", () -> showPage(pageTransfer));
            Button b5 = navButton("Ödemeler", () -> showPage(pagePayments));
            Button b6 = navButton("Hareketler", () -> showPage(pageMovements));
            Button b7 = navButton("Kartlarım", () -> showPage(pageCards));
            Button b8 = navButton("Krediler", () -> showPage(pageCredits));
            Button b9 = navButton("Profil", () -> showPage(pageProfile));

            Region spacer = new Region();
            VBox.setVgrow(spacer, Priority.ALWAYS);

            Label info = new Label("Oturum: Proxy ile korunur\n(para çek/yatır/bakiye)\n\nDemo şifre: 1234");
            info.getStyleClass().add("sidebar-info");

            side.getChildren().addAll(menuTitle, b1, b2, b3, b4, b5, b6, b7, b8, b9, spacer, info);
            return side;
        }

        private Button navButton(String text, Runnable action) {
            Button b = new Button(text);
            b.getStyleClass().add("nav-button");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> action.run());
            return b;
        }

        private void buildPages() {
            pageDashboard = createDashboardPage();
            pageAccounts = createAccountsPage();
            pageMoney = createMoneyPage();
            pageTransfer = createTransferPage();
            pagePayments = createPaymentsPage();
            pageMovements = createMovementsPage();
            pageCards = createCardsPage();
            pageCredits = createCreditsPage();
            pageProfile = createProfilePage();
        }

        private void showPage(Node page) {
            content.getChildren().setAll(page);
        }

        private void refreshAll() {
            Musteri m = session.getAktifMusteri();
            if (m == null) return;

            lblWelcome.setText(m.getAd() + " " + m.getSoyad() + " • " + m.getMusteriId());

            hesaplarObs.setAll(banka.hesaplariListele(m));
            kartlarObs.setAll(banka.kartlariListele(m));
            kredilerObs.setAll(banka.kredileriListele(m));

            // Hareketler: tüm hesapların son hareketlerini birleştir
            hareketlerObs.clear();
            for (Hesap h : hesaplarObs) {
                try {
                    List<Islem> list = banka.islemGecmisiniGoster(h);
                    hareketlerObs.addAll(list);
                } catch (SecurityException ignored) {
                    // UI oturumda olsa da, ayrı kontrol var. Giriş yoksa boş geç.
                }
            }
            hareketlerObs.sort(Comparator.comparing(Islem::getTarih, Comparator.nullsLast(Comparator.naturalOrder())).reversed());

            double total = hesaplarObs.stream().mapToDouble(Hesap::getBakiye).sum();
            lblTopBalance.setText("Toplam: " + trMoney.format(total));
        }

        // ---------- Pages ----------

        private Node createDashboardPage() {
            VBox root = new VBox(16);
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            Label title = new Label("Dashboard");
            title.getStyleClass().add("h1");

            HBox cards = new HBox(12);
            cards.setFillHeight(true);

            VBox c1 = statCard("Toplam Bakiye", () -> {
                double total = hesaplarObs.stream().mapToDouble(Hesap::getBakiye).sum();
                return trMoney.format(total);
            });
            VBox c2 = statCard("Hesap Sayısı", () -> String.valueOf(hesaplarObs.size()));
            VBox c3 = statCard("Kart Sayısı", () -> String.valueOf(kartlarObs.size()));
            VBox c4 = statCard("Kredi Başvurusu", () -> String.valueOf(kredilerObs.size()));

            cards.getChildren().addAll(c1, c2, c3, c4);

            Label last = new Label("Son Hareketler");
            last.getStyleClass().add("h2");

            TableView<Islem> tv = new TableView<>(hareketlerObs);
            tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            tv.setPrefHeight(360);

            TableColumn<Islem, Integer> colId = new TableColumn<>("İşlem #");
            colId.setCellValueFactory(new PropertyValueFactory<>("islemId"));
            TableColumn<Islem, String> colTip = new TableColumn<>("Tip");
            colTip.setCellValueFactory(new PropertyValueFactory<>("islemTipi"));
            TableColumn<Islem, String> colMik = new TableColumn<>("Miktar");
            colMik.setCellValueFactory(v -> new SimpleStringProperty(trMoney.format(v.getValue().getMiktar())));
            TableColumn<Islem, LocalDateTime> colTarih = new TableColumn<>("Tarih");
            colTarih.setCellValueFactory(new PropertyValueFactory<>("tarih"));
            TableColumn<Islem, Integer> colHes = new TableColumn<>("Hesap");
            colHes.setCellValueFactory(new PropertyValueFactory<>("hesapNo"));

            tv.getColumns().addAll(colId, colTip, colMik, colTarih, colHes);

            Button btnRefresh = new Button("Yenile");
            btnRefresh.getStyleClass().add("secondary");
            btnRefresh.setOnAction(e -> refreshAll());

            root.getChildren().addAll(title, cards, last, tv, btnRefresh);
            return root;
        }

        private VBox statCard(String title, ValueSupplier supplier) {
            VBox box = new VBox(6);
            box.getStyleClass().add("stat-card");
            box.setPadding(new Insets(14));
            box.setPrefWidth(240);

            Label t = new Label(title);
            t.getStyleClass().add("muted");

            Label v = new Label();
            v.getStyleClass().add("stat-value");

            // value refresh on layout pass
            box.layoutBoundsProperty().addListener((obs, o, n) -> v.setText(supplier.get()));

            box.getChildren().addAll(t, v);
            return box;
        }

        private Node createAccountsPage() {
            VBox root = new VBox(14);
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER_LEFT);

            Label title = new Label("Hesaplarım");
            title.getStyleClass().add("h1");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btnNew = new Button("Yeni Hesap Aç");
            btnNew.getStyleClass().add("primary");

            Button btnRefresh = new Button("Yenile");
            btnRefresh.getStyleClass().add("secondary");

            header.getChildren().addAll(title, spacer, btnNew, btnRefresh);

            TableView<Hesap> tv = new TableView<>(hesaplarObs);
            tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            tv.setPrefHeight(520);

            TableColumn<Hesap, Integer> colNo = new TableColumn<>("Hesap No");
            colNo.setCellValueFactory(new PropertyValueFactory<>("hesapNo"));

            TableColumn<Hesap, String> colTip = new TableColumn<>("Tip");
            colTip.setCellValueFactory(new PropertyValueFactory<>("hesapTipi"));

            TableColumn<Hesap, String> colBak = new TableColumn<>("Bakiye");
            colBak.setCellValueFactory(v -> new SimpleStringProperty(trMoney.format(v.getValue().getBakiye())));

            TableColumn<Hesap, String> colAck = new TableColumn<>("Açıklama");
            colAck.setCellValueFactory(new PropertyValueFactory<>("aciklama"));

            tv.getColumns().addAll(colNo, colTip, colBak, colAck);

            btnRefresh.setOnAction(e -> refreshAll());

            btnNew.setOnAction(e -> {
                Dialog<Void> dlg = new Dialog<>();
                dlg.setTitle("Yeni Hesap Aç");
                dlg.initModality(Modality.APPLICATION_MODAL);

                ButtonType ok = new ButtonType("Oluştur", ButtonBar.ButtonData.OK_DONE);
                dlg.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

                ComboBox<String> cbTip = new ComboBox<>(FXCollections.observableArrayList("Vadesiz", "Birikim", "Vadeli"));
                cbTip.setValue("Vadesiz");
                TextField tfAciklama = new TextField();
                tfAciklama.setPromptText("Açıklama");

                GridPane gp = new GridPane();
                gp.setHgap(10);
                gp.setVgap(10);
                gp.setPadding(new Insets(10));
                gp.add(new Label("Hesap Tipi"), 0, 0);
                gp.add(cbTip, 1, 0);
                gp.add(new Label("Açıklama"), 0, 1);
                gp.add(tfAciklama, 1, 1);

                dlg.getDialogPane().setContent(gp);

                dlg.setResultConverter(bt -> {
                    if (bt == ok) {
                        try {
                            int yeniHesapNo = hesaplarObs.stream().mapToInt(Hesap::getHesapNo).max().orElse(5000) + 1;
                            Hesap yeni = new Hesap.Builder(yeniHesapNo, 0, cbTip.getValue(), session.getAktifMusteri().getMusteriId())
                                    .aciklama(tfAciklama.getText() == null ? "" : tfAciklama.getText().trim())
                                    .build();
                            BankaSubesi sube = banka.subeBul(session.getAktifMusteri().getSubeId());
                            if (sube == null) sube = session.getVarsayilanSube();
                            banka.hesapAc(sube, session.getAktifMusteri(), yeni);
                            refreshAll();
                        } catch (Exception ex) {
                            showError(ex.getMessage());
                        }
                    }
                    return null;
                });

                dlg.showAndWait();
            });

            root.getChildren().addAll(header, tv);
            return root;
        }

        private Node createMoneyPage() {
            VBox root = new VBox(14);
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            Label title = new Label("Para İşlemleri");
            title.getStyleClass().add("h1");

            ComboBox<Hesap> cb = new ComboBox<>(hesaplarObs);
            cb.setPromptText("Hesap seç");
            cb.setMaxWidth(420);
            cb.setConverter(new StringConverter<>() {
                @Override
                public String toString(Hesap h) {
                    if (h == null) return "";
                    return h.getHesapNo() + " • " + h.getHesapTipi() + " • " + trMoney.format(h.getBakiye());
                }

                @Override
                public Hesap fromString(String s) {
                    return null;
                }
            });

            TextField tfAmount = new TextField();
            tfAmount.setPromptText("Miktar");
            tfAmount.setMaxWidth(200);

            Button btnDeposit = new Button("Para Yatır");
            btnDeposit.getStyleClass().add("primary");

            Button btnWithdraw = new Button("Para Çek");
            btnWithdraw.getStyleClass().add("secondary");

            HBox row = new HBox(10, cb, tfAmount, btnDeposit, btnWithdraw);
            row.setAlignment(Pos.CENTER_LEFT);

            Label hint = new Label("Not: Proxy nedeniyle bu işlemler için aktif oturum gerekir.");
            hint.getStyleClass().add("muted");

            btnDeposit.setOnAction(e -> handleMoney(cb, tfAmount, true));
            btnWithdraw.setOnAction(e -> handleMoney(cb, tfAmount, false));

            root.getChildren().addAll(title, row, hint);
            return root;
        }

        private void handleMoney(ComboBox<Hesap> cb, TextField tfAmount, boolean deposit) {
            Hesap h = cb.getValue();
            if (h == null) {
                showError("Hesap seçmelisin.");
                return;
            }

            double miktar;
            try {
                miktar = Double.parseDouble(tfAmount.getText().trim().replace(',', '.'));
            } catch (Exception ex) {
                showError("Miktar sayısal olmalı.");
                return;
            }

            try {
                if (deposit) {
                    banka.paraYatir(h, miktar);
                } else {
                    banka.paraCek(h, miktar);
                }

                // İşlem kaydı + dekont
                Islem islem = new Islem(
                        islemCounter.getAndIncrement(),
                        deposit ? "Para Yatırma" : "Para Çekme",
                        miktar,
                        LocalDateTime.now(),
                        h.getHesapNo()
                );

                banka.islemEkle(h, islem);
                banka.islemGerceklestir(islem);

                String detay = "İşlem: " + (deposit ? "Para Yatırma" : "Para Çekme")
                        + "\nHesap: " + h.getHesapNo() + " (" + h.getHesapTipi() + ")"
                        + "\nTutar: " + trMoney.format(miktar)
                        + "\nYeni Bakiye: " + trMoney.format(h.getBakiye());

                Dekont dekont = banka.dekontOlustur(islem, detay);

                refreshAll();

                showDekontDialog(deposit ? "Para Yatırma Dekontu" : "Para Çekme Dekontu", dekont);
                tfAmount.clear();

            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        }


        private Node createTransferPage() {
            VBox root = new VBox(14);
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            Label title = new Label("Havale / EFT");
            title.getStyleClass().add("h1");

            Label desc = new Label("Kendi hesabınızdan başka bir hesaba para transferi yapabilirsiniz (banka içi demo).");
            desc.getStyleClass().add("muted");

            // Gönderen hesabı
            ComboBox<Hesap> cbGonderen = new ComboBox<>(hesaplarObs);
            cbGonderen.setPromptText("Gönderen hesabı seç");
            cbGonderen.setMaxWidth(420);
            cbGonderen.setConverter(new StringConverter<>() {
                @Override
                public String toString(Hesap h) {
                    if (h == null) return "";
                    return h.getHesapNo() + " • " + h.getHesapTipi() + " • " + trMoney.format(h.getBakiye());
                }

                @Override
                public Hesap fromString(String s) { return null; }
            });
            cbGonderen.getSelectionModel().selectFirst();

            // Alıcı hesabı (bankadaki diğer hesaplar)
            ObservableList<Hesap> alicilarObs = FXCollections.observableArrayList();
            ComboBox<Hesap> cbAlici = new ComboBox<>(alicilarObs);
            cbAlici.setPromptText("Alıcı hesabı seç (listeden)");
            cbAlici.setMaxWidth(420);
            cbAlici.setConverter(new StringConverter<>() {
                @Override
                public String toString(Hesap h) {
                    if (h == null) return "";
                    Musteri owner = banka.musterileriListele().stream()
                            .filter(m -> m.getMusteriId() == h.getMusteriId())
                            .findFirst().orElse(null);
                    String ad = owner == null ? ("Müşteri " + h.getMusteriId()) : (owner.getAd() + " " + owner.getSoyad());
                    return h.getHesapNo() + " • " + ad;
                }

                @Override
                public Hesap fromString(String s) { return null; }
            });

            Runnable reloadAlicilar = () -> {
                alicilarObs.clear();
                Musteri aktif = session.getAktifMusteri();
                for (Musteri m : banka.musterileriListele()) {
                    for (Hesap h : banka.hesaplariListele(m)) {
                        // aktif müşterinin hesaplarını listeye koymayalım (kendine havale olmasın)
                        if (aktif != null && h.getMusteriId() == aktif.getMusteriId()) continue;
                        alicilarObs.add(h);
                    }
                }
                alicilarObs.sort(Comparator.comparingInt(Hesap::getHesapNo));
                if (!alicilarObs.isEmpty() && cbAlici.getValue() == null) {
                    cbAlici.getSelectionModel().selectFirst();
                }
            };
            reloadAlicilar.run();

            TextField tfAliciNo = new TextField();
            tfAliciNo.setPromptText("Alıcı hesap no (opsiyonel)");
            tfAliciNo.setMaxWidth(220);

            TextField tfTutar = new TextField();
            tfTutar.setPromptText("Tutar");
            tfTutar.setMaxWidth(220);

            TextField tfAciklama = new TextField();
            tfAciklama.setPromptText("Açıklama (opsiyonel)");
            tfAciklama.setMaxWidth(600);

            Button btnSend = new Button("Havale Gönder");
            btnSend.getStyleClass().add("primary");

            Button btnRefresh = new Button("Yenile");
            btnRefresh.getStyleClass().add("secondary");
            btnRefresh.setOnAction(e -> {
                refreshAll();
                reloadAlicilar.run();
            });

            GridPane gp = new GridPane();
            gp.setHgap(12);
            gp.setVgap(12);
            gp.setPadding(new Insets(10));

            gp.add(new Label("Gönderen Hesap"), 0, 0);
            gp.add(cbGonderen, 1, 0);

            gp.add(new Label("Alıcı (Listeden)"), 0, 1);
            gp.add(cbAlici, 1, 1);

            gp.add(new Label("Alıcı Hesap No"), 0, 2);
            gp.add(tfAliciNo, 1, 2);

            gp.add(new Label("Tutar"), 0, 3);
            gp.add(tfTutar, 1, 3);

            gp.add(new Label("Açıklama"), 0, 4);
            gp.add(tfAciklama, 1, 4);

            HBox actions = new HBox(10, btnSend, btnRefresh);
            actions.setAlignment(Pos.CENTER_LEFT);

            btnSend.setOnAction(e -> {
                try {
                    Hesap gonderen = cbGonderen.getValue();
                    if (gonderen == null) throw new IllegalArgumentException("Gönderen hesabı seçmelisin");

                    int aliciNo;
                    String rawAliciNo = tfAliciNo.getText() == null ? "" : tfAliciNo.getText().trim();
                    if (!rawAliciNo.isBlank()) {
                        aliciNo = Integer.parseInt(rawAliciNo);
                    } else {
                        Hesap alici = cbAlici.getValue();
                        if (alici == null) throw new IllegalArgumentException("Alıcı seçmelisin");
                        aliciNo = alici.getHesapNo();
                    }

                    double tutar = Double.parseDouble(tfTutar.getText().trim().replace(',', '.'));
                    if (tutar <= 0) throw new IllegalArgumentException("Tutar 0'dan büyük olmalı");

                    String aciklama = tfAciklama.getText() == null ? "" : tfAciklama.getText().trim();

                    int idG = islemCounter.getAndIncrement();
                    int idA = islemCounter.getAndIncrement();

                    Dekont dekont = banka.havaleYap(gonderen, aliciNo, tutar, aciklama, idG, idA);

                    refreshAll();
                    reloadAlicilar.run();

                    showDekontDialog("Havale Dekontu", dekont);

                    tfTutar.clear();
                    tfAliciNo.clear();
                    tfAciklama.clear();
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            });

            root.getChildren().addAll(title, desc, gp, actions);
            return root;
        }

        private Node createPaymentsPage() {
            BorderPane root = new BorderPane();
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER_LEFT);

            Label title = new Label("Ödemeler");
            title.getStyleClass().add("h1");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btnRefresh = new Button("Yenile");
            btnRefresh.getStyleClass().add("secondary");

            header.getChildren().addAll(title, spacer, btnRefresh);

            SplitPane split = new SplitPane();
            split.setDividerPositions(0.35);

            TreeItem<String> rootItem = new TreeItem<>("ROOT");
            rootItem.setExpanded(true);

            // Faturalar
            TreeItem<String> faturalar = node("Faturalar",
                    node("Elektrik", leaf("Enerjisa"), leaf("AYEDAŞ"), leaf("TEDAŞ")),
                    node("Su", leaf("İSKİ"), leaf("ASKİ"), leaf("BUSKİ")),
                    node("Doğalgaz", leaf("İGDAŞ"), leaf("Başkentgaz"), leaf("BURSAGAZ")),
                    node("İnternet", leaf("TürkNet"), leaf("Turkcell Superonline"), leaf("Türk Telekom")),
                    node("Telefon", leaf("Turkcell"), leaf("Vodafone"), leaf("Türk Telekom"))
            );

            // Eğitim / sınav
            TreeItem<String> egitim = node("Eğitim & Sınav",
                    node("Üniversite", leaf("Harç Ödemesi"), leaf("Yurt Ücreti"), leaf("Ders Materyali")),
                    node("Sınav", leaf("YKS Başvuru"), leaf("KPSS Başvuru"), leaf("YDS Başvuru")),
                    node("Kurs", leaf("Dil Kursu"), leaf("Yazılım Kursu"), leaf("Sertifika Ücreti"))
            );

            // Vergi / devlet
            TreeItem<String> devlet = node("Vergi & Devlet",
                    node("Vergiler", leaf("Motorlu Taşıtlar Vergisi"), leaf("Gelir Vergisi"), leaf("Emlak Vergisi")),
                    node("SGK", leaf("4A Prim"), leaf("4B Prim"), leaf("GSS")),
                    node("Trafik", leaf("Trafik Cezası"), leaf("HGS/OGS"), leaf("OTOPARK"))
            );

            // Diğer
            TreeItem<String> diger = node("Diğer Ödemeler",
                    leaf("Kredi Kartı ile Ödeme"),
                    leaf("Sigorta Prim"),
                    leaf("Kira Ödeme"),
                    leaf("Bağış"),
                    leaf("Oyun / Dijital Servis")
            );

            rootItem.getChildren().addAll(faturalar, egitim, devlet, diger);

            TreeView<String> tree = new TreeView<>(rootItem);
            tree.setShowRoot(false);

            VBox form = new VBox(12);
            form.setPadding(new Insets(10));

            Label lblSel = new Label("Bir ödeme türü seçin");
            lblSel.getStyleClass().add("h2");

            ObservableList<OdemeKaynak> kaynakObs = FXCollections.observableArrayList();
            ComboBox<OdemeKaynak> cbKaynak = new ComboBox<>(kaynakObs);
            cbKaynak.setPromptText("Ödeme kaynağı seç (hesap / kart)");
            cbKaynak.setMaxWidth(Double.MAX_VALUE);

            Runnable reloadSources = () -> {
                kaynakObs.clear();

                // Hesaplar
                for (Hesap h : hesaplarObs) {
                    kaynakObs.add(new OdemeKaynak(h));
                }

                // Kartlar (banka kartı + kredi kartı)
                for (Kart k : kartlarObs) {
                    if (k instanceof BankaKarti bk) {
                        Hesap bagli = banka.hesapBul(bk.getHesapNo());
                        if (bagli != null) kaynakObs.add(new OdemeKaynak(bk, bagli));
                    } else if (k instanceof KrediKarti kk) {
                        Hesap bagli = banka.hesapBul(kk.getHesapNo());
                        if (bagli != null) kaynakObs.add(new OdemeKaynak(kk, bagli));
                    }
                }

                if (!kaynakObs.isEmpty() && cbKaynak.getValue() == null) {
                    cbKaynak.getSelectionModel().selectFirst();
                }
            };

            btnRefresh.setOnAction(e -> {
                refreshAll();
                reloadSources.run();
            });

            // İlk yükleme
            reloadSources.run();

            TextField tfRef = new TextField();
            tfRef.setPromptText("Abone / Referans No (opsiyonel)");

            TextField tfTutar = new TextField();
            tfTutar.setPromptText("Tutar");

            TextField tfAcik = new TextField();
            tfAcik.setPromptText("Açıklama (opsiyonel)");

            Button btnPay = new Button("Ödeme Yap");
            btnPay.getStyleClass().add("primary");
            btnPay.setDisable(true);

            final String[] seciliOdeme = {null};
            tree.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> {
                if (b == null) return;
                if (b.getChildren().isEmpty()) {
                    seciliOdeme[0] = b.getValue();
                    lblSel.setText("Seçilen: " + b.getValue());
                    btnPay.setDisable(false);
                } else {
                    seciliOdeme[0] = null;
                    lblSel.setText("Bir ödeme türü seçin");
                    btnPay.setDisable(true);
                }
            });

            btnPay.setOnAction(e -> {
                try {
                    if (seciliOdeme[0] == null) throw new IllegalArgumentException("Ödeme türü seçmelisin");
                    OdemeKaynak kaynak = cbKaynak.getValue();
                    if (kaynak == null) throw new IllegalArgumentException("Ödeme kaynağı seçmelisin");

                    double tutar = Double.parseDouble(tfTutar.getText().trim().replace(',', '.'));
                    if (tutar <= 0) throw new IllegalArgumentException("Tutar 0'dan büyük olmalı");

                    // Kaynağa göre düş / borçlandır
                    String kaynakBilgi;
                    Hesap islemHesap = kaynak.bagliHesap;

                    if (kaynak.tip == OdemeKaynak.Tip.HESAP) {
                        banka.paraCek(kaynak.hesap, tutar);
                        kaynakBilgi = "Kaynak: Hesap " + kaynak.hesap.getHesapNo();
                    } else if (kaynak.tip == OdemeKaynak.Tip.BANKA_KARTI) {
                        if (tutar > kaynak.bankaKarti.getParaLimiti()) {
                            throw new IllegalStateException("Banka kartı limiti aşıldı (Limit: " + trMoney.format(kaynak.bankaKarti.getParaLimiti()) + ")");
                        }
                        banka.paraCek(islemHesap, tutar);
                        kaynakBilgi = "Kaynak: Banka Kartı " + kaynak.bankaKarti.getKartNo() + " (Hesap " + islemHesap.getHesapNo() + ")";
                    } else {
                        double uygunLimit = kaynak.krediKarti.getLimit() - kaynak.krediKarti.getBorc();
                        if (uygunLimit < tutar) {
                            throw new IllegalStateException("Kredi kartı uygun limiti yetersiz (Uygun: " + trMoney.format(uygunLimit) + ")");
                        }
                        kaynak.krediKarti.setBorc(kaynak.krediKarti.getBorc() + tutar);
                        kaynakBilgi = "Kaynak: Kredi Kartı " + kaynak.krediKarti.getKartNo()
                                + " (Yeni Borç: " + trMoney.format(kaynak.krediKarti.getBorc()) + ")";
                    }

                    String detay = "Ödeme: " + seciliOdeme[0]
                            + "\\n" + kaynakBilgi
                            + (tfRef.getText() != null && !tfRef.getText().trim().isEmpty() ? "\\nRef: " + tfRef.getText().trim() : "")
                            + (tfAcik.getText() != null && !tfAcik.getText().trim().isEmpty() ? "\\nNot: " + tfAcik.getText().trim() : "");

                    Islem islem = new Islem(
                            islemCounter.getAndIncrement(),
                            "Ödeme (" + kaynak.tipKisa() + ")",
                            tutar,
                            LocalDateTime.now(),
                            islemHesap.getHesapNo()
                    );

                    banka.islemEkle(islemHesap, islem);
                    banka.islemGerceklestir(islem);

                    Dekont dekont = banka.dekontOlustur(islem, detay);

                    refreshAll();
                    reloadSources.run();

                    showDekontDialog("Ödeme Dekontu", dekont);

                    tfTutar.clear();
                    tfRef.clear();
                    tfAcik.clear();
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            });

            form.getChildren().addAll(
                    lblSel,
                    new Label("Ödeme Kaynağı (Hesap / Kart)"), cbKaynak,
                    new Label("Referans"), tfRef,
                    new Label("Tutar"), tfTutar,
                    new Label("Açıklama"), tfAcik,
                    btnPay
            );

            split.getItems().addAll(tree, form);

            root.setTop(header);
            root.setCenter(split);
            return root;
        }

        private TreeItem<String> node(String title, TreeItem<String>... children) {
            TreeItem<String> t = new TreeItem<>(title);
            t.setExpanded(true);
            t.getChildren().addAll(children);
            return t;
        }

        private TreeItem<String> leaf(String title) {
            return new TreeItem<>(title);
        }

        private Node createMovementsPage() {
            VBox root = new VBox(14);
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            Label title = new Label("Hesap Hareketleri");
            title.getStyleClass().add("h1");

            ComboBox<Hesap> cb = new ComboBox<>(hesaplarObs);
            cb.setPromptText("Hesap seç");
            cb.setMaxWidth(420);
            cb.setConverter(new StringConverter<>() {
                @Override
                public String toString(Hesap h) {
                    if (h == null) return "";
                    return h.getHesapNo() + " • " + h.getHesapTipi();
                }

                @Override
                public Hesap fromString(String s) {
                    return null;
                }
            });

            ObservableList<Islem> seciliHesapHareketObs = FXCollections.observableArrayList();

            TableView<Islem> tv = new TableView<>(seciliHesapHareketObs);
            tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            tv.setPrefHeight(520);

            TableColumn<Islem, Integer> colId = new TableColumn<>("İşlem #");
            colId.setCellValueFactory(new PropertyValueFactory<>("islemId"));
            TableColumn<Islem, String> colTip = new TableColumn<>("Tip");
            colTip.setCellValueFactory(new PropertyValueFactory<>("islemTipi"));
            TableColumn<Islem, String> colMik = new TableColumn<>("Miktar");
            colMik.setCellValueFactory(v -> new SimpleStringProperty(trMoney.format(v.getValue().getMiktar())));
            TableColumn<Islem, LocalDateTime> colTarih = new TableColumn<>("Tarih");
            colTarih.setCellValueFactory(new PropertyValueFactory<>("tarih"));

            tv.getColumns().addAll(colId, colTip, colMik, colTarih);

            Button btnLoad = new Button("Listele");
            btnLoad.getStyleClass().add("primary");

            Button btnRefresh = new Button("Yenile");
            btnRefresh.getStyleClass().add("secondary");

            Button btnDekont = new Button("Dekont Göster");
            btnDekont.getStyleClass().add("secondary");
            btnDekont.setDisable(true);

            tv.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> btnDekont.setDisable(b == null));

            Runnable showSelectedDekont = () -> {
                Islem islem = tv.getSelectionModel().getSelectedItem();
                if (islem == null) return;
                Dekont d = banka.dekontBul(islem.getIslemId());
                if (d == null) {
                    // Eski bir işlem olabilir; en azından standart bir dekont üretelim
                    d = banka.dekontOlustur(islem);
                }
                showDekontDialog("İşlem Dekontu", d);
            };

            btnDekont.setOnAction(e -> showSelectedDekont.run());

            tv.setRowFactory(t -> {
                TableRow<Islem> row = new TableRow<>();
                row.setOnMouseClicked(ev -> {
                    if (ev.getClickCount() == 2 && !row.isEmpty()) {
                        tv.getSelectionModel().select(row.getItem());
                        showSelectedDekont.run();
                    }
                });
                return row;
            });

            HBox row = new HBox(10, cb, btnLoad, btnRefresh, btnDekont);
            row.setAlignment(Pos.CENTER_LEFT);

            btnLoad.setOnAction(e -> {
                Hesap h = cb.getValue();
                if (h == null) {
                    showError("Hesap seçmelisin.");
                    return;
                }
                try {
                    seciliHesapHareketObs.setAll(banka.islemGecmisiniGoster(h));
                    seciliHesapHareketObs.sort(Comparator.comparing(Islem::getTarih, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            });

            btnRefresh.setOnAction(e -> {
                refreshAll();
                Hesap h = cb.getValue();
                if (h != null) {
                    try {
                        seciliHesapHareketObs.setAll(banka.islemGecmisiniGoster(h));
                        seciliHesapHareketObs.sort(Comparator.comparing(Islem::getTarih, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
                    } catch (Exception ignored) {
                    }
                }
            });

            root.getChildren().addAll(title, row, tv);
            return root;
        }

        private Node createCardsPage() {
            VBox root = new VBox(14);
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER_LEFT);

            Label title = new Label("Kartlarım");
            title.getStyleClass().add("h1");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btnRefresh = new Button("Yenile");
            btnRefresh.getStyleClass().add("secondary");
            btnRefresh.setOnAction(e -> refreshAll());

            Button btnAdd = new Button("Kart Ekle");
            btnAdd.getStyleClass().add("primary");
            btnAdd.setOnAction(e -> openCardDialog());

            header.getChildren().addAll(title, spacer, btnAdd, btnRefresh);

            TableView<Kart> tv = new TableView<>(kartlarObs);
            tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            tv.setPrefHeight(560);

            TableColumn<Kart, String> colTur = new TableColumn<>("Tür");
            colTur.setCellValueFactory(v -> new SimpleStringProperty(v.getValue() instanceof BankaKarti ? "Banka Kartı" : "Kredi Kartı"));

            TableColumn<Kart, Integer> colNo = new TableColumn<>("Kart No");
            colNo.setCellValueFactory(new PropertyValueFactory<>("kartNo"));

            TableColumn<Kart, String> colSKT = new TableColumn<>("Son Kullanma");
            colSKT.setCellValueFactory(v -> new SimpleStringProperty(String.valueOf(v.getValue().getSonKullanma())));

            TableColumn<Kart, String> colHes = new TableColumn<>("Bağlı Hesap");
            colHes.setCellValueFactory(v -> {
                if (v.getValue() instanceof BankaKarti bk) return new SimpleStringProperty(String.valueOf(bk.getHesapNo()));
                if (v.getValue() instanceof KrediKarti kk) return new SimpleStringProperty(String.valueOf(kk.getHesapNo()));
                return new SimpleStringProperty("-");
            });

            TableColumn<Kart, String> colLimit = new TableColumn<>("Limit / Borç");
            colLimit.setCellValueFactory(v -> {
                if (v.getValue() instanceof BankaKarti bk) {
                    return new SimpleStringProperty("Limit: " + trMoney.format(bk.getParaLimiti()));
                }
                if (v.getValue() instanceof KrediKarti kk) {
                    return new SimpleStringProperty("Limit: " + trMoney.format(kk.getLimit()) + " • Borç: " + trMoney.format(kk.getBorc()));
                }
                return new SimpleStringProperty("-");
            });

            tv.getColumns().addAll(colTur, colNo, colSKT, colHes, colLimit);

            root.getChildren().addAll(header, tv);
            return root;
        }

        private void openCardDialog() {
            if (session.getAktifMusteri() == null) {
                showError("Aktif müşteri bulunamadı.");
                return;
            }
            if (hesaplarObs.isEmpty()) {
                showError("Önce en az 1 hesap açmalısın.");
                return;
            }

            Dialog<Void> dlg = new Dialog<>();
            dlg.setTitle("Kart Ekle");
            dlg.initModality(Modality.APPLICATION_MODAL);

            ButtonType ok = new ButtonType("Ekle", ButtonBar.ButtonData.OK_DONE);
            dlg.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

            ComboBox<String> cbTur = new ComboBox<>(FXCollections.observableArrayList("Banka Kartı", "Kredi Kartı"));
            cbTur.getSelectionModel().select(0);

            ComboBox<Hesap> cbHesap = new ComboBox<>(hesaplarObs);
            cbHesap.setPromptText("Bağlanacak hesap");
            cbHesap.setMaxWidth(Double.MAX_VALUE);
            cbHesap.getSelectionModel().selectFirst();
            cbHesap.setConverter(new StringConverter<>() {
                @Override
                public String toString(Hesap h) {
                    if (h == null) return "";
                    return h.getHesapNo() + " • " + h.getHesapTipi() + " • " + trMoney.format(h.getBakiye());
                }

                @Override
                public Hesap fromString(String s) {
                    return null;
                }
            });

            TextField tfLimit = new TextField("20000");
            tfLimit.setPromptText("Limit");

            TextField tfAciklama = new TextField();
            tfAciklama.setPromptText("Açıklama (opsiyonel)");

            Label hint = new Label("Banka kartında: günlük para limiti\nKredi kartında: kart limiti (borç 0 başlar)");
            hint.getStyleClass().add("muted");

            cbTur.valueProperty().addListener((o, a, b) -> {
                if ("Kredi Kartı".equals(b)) {
                    if (tfLimit.getText() == null || tfLimit.getText().isBlank() || "20000".equals(tfLimit.getText().trim())) {
                        tfLimit.setText("50000");
                    }
                } else {
                    if (tfLimit.getText() == null || tfLimit.getText().isBlank() || "50000".equals(tfLimit.getText().trim())) {
                        tfLimit.setText("20000");
                    }
                }
            });

            GridPane gp = new GridPane();
            gp.setHgap(10);
            gp.setVgap(10);
            gp.setPadding(new Insets(10));

            gp.add(new Label("Kart Türü"), 0, 0);
            gp.add(cbTur, 1, 0);
            gp.add(new Label("Bağlı Hesap"), 0, 1);
            gp.add(cbHesap, 1, 1);
            gp.add(new Label("Limit"), 0, 2);
            gp.add(tfLimit, 1, 2);
            gp.add(new Label("Açıklama"), 0, 3);
            gp.add(tfAciklama, 1, 3);

            VBox content = new VBox(10, gp, hint);
            content.setPadding(new Insets(0, 0, 6, 0));
            dlg.getDialogPane().setContent(content);

            dlg.setResultConverter(bt -> {
                if (bt == ok) {
                    try {
                        Hesap h = cbHesap.getValue();
                        if (h == null) throw new IllegalArgumentException("Hesap seçmelisin");

                        String rawLimit = tfLimit.getText() == null ? "" : tfLimit.getText().trim();
                        if (rawLimit.isBlank()) throw new IllegalArgumentException("Limit boş olamaz");

                        double limitVal = Double.parseDouble(rawLimit.replace(',', '.'));
                        if (limitVal <= 0) throw new IllegalArgumentException("Limit 0'dan büyük olmalı");

                        int kartNo = nextKartNoGlobal();
                        int cvv = 100 + new java.util.Random().nextInt(900);

                        Kart kart;
                        if ("Kredi Kartı".equals(cbTur.getValue())) {
                            kart = KartFactory.krediKartiOlustur(
                                    kartNo,
                                    LocalDate.now().plusYears(4),
                                    cvv,
                                    session.getAktifMusteri().getMusteriId(),
                                    limitVal,
                                    0,
                                    h.getHesapNo()
                            );
                        } else {
                            kart = KartFactory.bankaKartiOlustur(
                                    kartNo,
                                    LocalDate.now().plusYears(3),
                                    cvv,
                                    session.getAktifMusteri().getMusteriId(),
                                    h.getHesapNo(),
                                    (int) Math.round(limitVal)
                            );
                        }

                        banka.kartEkle(session.getAktifMusteri(), kart);
                        refreshAll();

                        showInfo("Kart eklendi", "Kart No: " + kartNo + "\nBağlı Hesap: " + h.getHesapNo());
                    } catch (Exception ex) {
                        showError(ex.getMessage());
                    }
                }
                return null;
            });

            dlg.showAndWait();
        }

        private int nextKartNoGlobal() {
            return banka.musterileriListele().stream()
                    .flatMap(m -> banka.kartlariListele(m).stream())
                    .mapToInt(Kart::getKartNo)
                    .max().orElse(90000000) + 1;
        }

        private Node createCreditsPage() {
            VBox root = new VBox(14);
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER_LEFT);

            Label title = new Label("Krediler");
            title.getStyleClass().add("h1");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btnNew = new Button("Kredi Başvurusu");
            btnNew.getStyleClass().add("primary");

            Button btnRefresh = new Button("Yenile");
            btnRefresh.getStyleClass().add("secondary");
            btnRefresh.setOnAction(e -> refreshAll());

            header.getChildren().addAll(title, spacer, btnNew, btnRefresh);

            TableView<Kredi> tv = new TableView<>(kredilerObs);
            tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            tv.setPrefHeight(560);

            TableColumn<Kredi, Integer> colId = new TableColumn<>("Kredi #");
            colId.setCellValueFactory(new PropertyValueFactory<>("krediId"));
            TableColumn<Kredi, String> colMik = new TableColumn<>("Miktar");
            colMik.setCellValueFactory(v -> new SimpleStringProperty(trMoney.format(v.getValue().getMiktar())));
            TableColumn<Kredi, String> colFaiz = new TableColumn<>("Faiz (%)");
            colFaiz.setCellValueFactory(v -> new SimpleStringProperty(String.valueOf(v.getValue().getFaiz())));
            TableColumn<Kredi, Integer> colVade = new TableColumn<>("Vade");
            colVade.setCellValueFactory(new PropertyValueFactory<>("vade"));
            TableColumn<Kredi, String> colAcik = new TableColumn<>("Açıklama");
            colAcik.setCellValueFactory(new PropertyValueFactory<>("aciklama"));

            tv.getColumns().addAll(colId, colMik, colFaiz, colVade, colAcik);

            btnNew.setOnAction(e -> openCreditDialog());

            root.getChildren().addAll(header, tv);
            return root;
        }

        private void openCreditDialog() {
            Dialog<Void> dlg = new Dialog<>();
            dlg.setTitle("Kredi Başvurusu");
            dlg.initModality(Modality.APPLICATION_MODAL);

            ButtonType ok = new ButtonType("Başvur", ButtonBar.ButtonData.OK_DONE);
            dlg.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

            TextField tfMiktar = new TextField();
            tfMiktar.setPromptText("Miktar");

            ComboBox<Integer> cbVade = new ComboBox<>(FXCollections.observableArrayList(3, 6, 9, 12, 18, 24, 36, 48, 96));
            cbVade.setPromptText("Vade seç (ay)");
            cbVade.getSelectionModel().select(Integer.valueOf(12));

            TextField tfFaiz = new TextField();
            tfFaiz.setPromptText("Banka faizi");
            tfFaiz.setEditable(false);

            TextField tfAciklama = new TextField();
            tfAciklama.setPromptText("Açıklama");

            GridPane gp = new GridPane();
            gp.setHgap(10);
            gp.setVgap(10);
            gp.setPadding(new Insets(10));

            gp.add(new Label("Miktar"), 0, 0);
            gp.add(tfMiktar, 1, 0);
            gp.add(new Label("Vade"), 0, 1);
            gp.add(cbVade, 1, 1);
            gp.add(new Label("Faiz"), 0, 2);
            gp.add(tfFaiz, 1, 2);
            gp.add(new Label("Açıklama"), 0, 3);
            gp.add(tfAciklama, 1, 3);

            dlg.getDialogPane().setContent(gp);

            // Faizi banka belirlesin: miktar veya vade değişince otomatik hesapla
            Runnable recalc = () -> {
                try {
                    String raw = tfMiktar.getText() == null ? "" : tfMiktar.getText().trim();
                    if (raw.isBlank() || cbVade.getValue() == null) {
                        tfFaiz.clear();
                        return;
                    }
                    double miktar = Double.parseDouble(raw.replace(',', '.'));
                    int vadeAy = cbVade.getValue();
                    double faiz = banka.krediFaiziHesapla(miktar, vadeAy);
                    tfFaiz.setText(String.valueOf(faiz));
                } catch (Exception ex) {
                    tfFaiz.clear();
                }
            };
            tfMiktar.textProperty().addListener((o, a, b) -> recalc.run());
            cbVade.valueProperty().addListener((o, a, b) -> recalc.run());
            recalc.run();

            dlg.setResultConverter(bt -> {
                if (bt == ok) {
                    try {
                        double miktar = Double.parseDouble(tfMiktar.getText().trim().replace(',', '.'));
                        Integer vadeVal = cbVade.getValue();
                        if (vadeVal == null) throw new IllegalArgumentException("Vade seçmelisin");
                        int vade = vadeVal;
                        double faiz = banka.krediFaiziHesapla(miktar, vade);

                        int yeniKrediId = kredilerObs.stream().mapToInt(Kredi::getKrediId).max().orElse(7000) + 1;
                        Kredi kredi = new Kredi.Builder(yeniKrediId, miktar, session.getAktifMusteri().getMusteriId(), faiz)
                                .vade(vade)
                                .aciklama(tfAciklama.getText() == null ? "" : tfAciklama.getText().trim())
                                .build();

                        banka.krediBasvuruYap(session.getAktifMusteri(), kredi);
                        refreshAll();
                        showInfo("Başvuru alındı", "Kredi Id: " + yeniKrediId);

                    } catch (Exception ex) {
                        showError(ex.getMessage());
                    }
                }
                return null;
            });

            dlg.showAndWait();
        }

        private Node createProfilePage() {
            VBox root = new VBox(14);
            root.getStyleClass().add("page");
            root.setPadding(new Insets(18));

            Label title = new Label("Profil");
            title.getStyleClass().add("h1");

            GridPane gp = new GridPane();
            gp.setHgap(12);
            gp.setVgap(12);

            Label lblId = new Label();
            Label lblAd = new Label();
            TextField tfEmail = new TextField();
            tfEmail.setPromptText("E-mail");
            tfEmail.setPrefWidth(460);

            TextField tfTel = new TextField();
            tfTel.setPromptText("Telefon");
            tfTel.setPrefWidth(460);

            TextField tfAdres = new TextField();
            tfAdres.setPromptText("Adres");
            tfAdres.setPrefWidth(460);

            Button btnUpdate = new Button("Bilgileri Güncelle");
            btnUpdate.getStyleClass().add("primary");

            gp.add(new Label("Müşteri Id"), 0, 0);
            gp.add(lblId, 1, 0);
            gp.add(new Label("Ad Soyad"), 0, 1);
            gp.add(lblAd, 1, 1);
            gp.add(new Label("E-mail"), 0, 2);
            gp.add(tfEmail, 1, 2);
            gp.add(new Label("Telefon"), 0, 3);
            gp.add(tfTel, 1, 3);
            gp.add(new Label("Adres"), 0, 4);
            gp.add(tfAdres, 1, 4);
            gp.add(btnUpdate, 1, 5);

            // Set values when page becomes visible
            root.layoutBoundsProperty().addListener((obs, o, n) -> {
                Musteri m = session.getAktifMusteri();
                if (m == null) return;
                lblId.setText(String.valueOf(m.getMusteriId()));
                lblAd.setText(m.getAd() + " " + m.getSoyad());
                tfEmail.setText(m.getEmail() == null ? "" : m.getEmail());
                tfTel.setText(m.getTelefon() == null ? "" : m.getTelefon());
                tfAdres.setText(m.getAdres() == null ? "" : m.getAdres());
            });

            btnUpdate.setOnAction(e -> {
                try {
                    String yeniEmail = tfEmail.getText() == null ? "" : tfEmail.getText().trim();
                    String yeniTel = tfTel.getText() == null ? "" : tfTel.getText().trim();
                    String yeniAdres = tfAdres.getText() == null ? "" : tfAdres.getText().trim();

                    banka.musteriIletisimGuncelle(session.getAktifMusteri(), yeniEmail, yeniTel, yeniAdres);
                    showInfo("Güncellendi", "Profil bilgileri güncellendi.");
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            });

            root.getChildren().addAll(title, gp);
            return root;
        }
    }

    // ============================
    // Small helpers
    // ============================

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText("Hata");
        a.setContentText(msg == null ? "Beklenmeyen hata" : msg);
        a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showDekontDialog(String title, Dekont dekont) {
        if (dekont == null) {
            showError("Dekont bulunamadı.");
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

        String body = "Dekont No : " + dekont.getDekontNO()
                + "\nİşlem Id  : " + dekont.getIslemID()
                + "\nTarih     : " + (dekont.getTarih() == null ? "-" : dekont.getTarih().format(fmt))
                + "\n\n" + (dekont.getDetay() == null ? "" : dekont.getDetay());

        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title == null ? "Dekont" : title);
        a.setHeaderText(title == null ? "Dekont" : title);

        TextArea ta = new TextArea(body);
        ta.setEditable(false);
        ta.setWrapText(true);
        ta.setPrefWidth(560);
        ta.setPrefHeight(360);

        a.getDialogPane().setContent(ta);
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        a.setResizable(true);
        a.showAndWait();
    }

    @FunctionalInterface
    private interface ValueSupplier {
        String get();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
