import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class tokoSepedaGUI extends Application {

    private toko manajemenToko;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // Komponen Dashboard yang diperbarui dinamis
    private Label lblKasirAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarSepeda;
    private TextField tfCari;   

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // 1. Inisialisasi model toko & muat data dari data_toko.dat
        if (tokoSepeda.muatDataDariFile() && tokoSepeda.tokoFIXFIX != null) {
            manajemenToko = tokoSepeda.tokoFIXFIX;
        } else {
            manajemenToko = new toko("Toko Sepeda FIXFIX");
            tokoSepeda.tokoFIXFIX = manajemenToko;
        }

        // Jika data masih kosong, tambahkan 3 objek sepeda
        if (manajemenToko.getJumlahJenisSepeda() == 0) {
            manajemenToko.tambahSepeda(new sepedaLipat("Pasific Noris", "Pasific", 25650000, 3, 700, "MID"));
            manajemenToko.tambahSepeda(new sepedaGunung("Polygon Xtrada", "Polygon", 65000000, 5, 700, "Air Suspension"));
            manajemenToko.tambahSepeda(new sepedaBalap("BXT Full Carbon 700", "BXT", 123550000, 3, "L", 1));
        }

        // 2. Bangun dua Scene
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // 3. Pengaturan Stage
        primaryStage.setTitle("Toko Sepeda - Login Kasir");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Auto-save saat jendela ditutup
        primaryStage.setOnCloseRequest(event -> {
            tokoSepeda.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data toko tersimpan.");
        });

        primaryStage.show();
    }

    // =========================================================
    // SCENE 1: HALAMAN LOGIN (VBox, GridPane, HBox)
    // =========================================================
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("SISTEM TOKO SEPEDA");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        Label lblSubjudul = new Label("Silakan login menggunakan akun kasir (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 310);

        // Logika Login
        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblKasirAktif.setText("Kasir: " + user);
                perbaruiTampilanSepeda();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Toko Sepeda - Dashboard Inventaris");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(880);
                primaryStage.setMinHeight(580);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // 1. ActionEvent
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        // 2. MouseEvent (Hover)
        btnLogin.setOnMouseEntered(event ->
            btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
            btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        // 3. KeyEvent (Shortcut ESC)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    // =========================================================
    // SCENE 2: DASHBOARD UTAMA (BorderPane, HBox, VBox, GridPane)
    // =========================================================
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // --- ZONA TOP: Navbar (HBox) ---
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("TOKO SEPEDA - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblKasirAktif = new Label("Kasir: -");
        lblKasirAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblKasirAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // --- ZONA LEFT: Sidebar (VBox) ---
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar sepeda untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // --- ZONA CENTER: Form Input + Pencarian + Daftar Sepeda (VBox & GridPane) ---
        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Stok Sepeda Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridSepeda = new GridPane();
        gridSepeda.setHgap(10);
        gridSepeda.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Sepeda Balap", "Sepeda Gunung", "Sepeda Lipat");
        cbJenis.setValue("Sepeda Balap");
        cbJenis.setPrefWidth(200);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Strattos S5");
        tfNama.setPrefWidth(200);

        TextField tfMerk = new TextField();
        tfMerk.setPromptText("Contoh: Polygon");

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 12500000");

        TextField tfStok = new TextField();
        tfStok.setPromptText("Contoh: 5");

        Label lblKhusus1 = new Label("Ukuran Frame:");
        TextField tfKhusus1 = new TextField();
        tfKhusus1.setPromptText("Contoh: 52 cm");

        Label lblKhusus2 = new Label("Jumlah Gear:");
        TextField tfKhusus2 = new TextField();
        tfKhusus2.setPromptText("Contoh: 22");

        Button btnTambah = new Button("Tambah Sepeda");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridSepeda.add(new Label("Jenis Sepeda:"), 0, 0);
        gridSepeda.add(cbJenis, 1, 0);
        gridSepeda.add(new Label("Nama Sepeda:"), 0, 1);
        gridSepeda.add(tfNama, 1, 1);
        gridSepeda.add(new Label("Merk:"), 0, 2);
        gridSepeda.add(tfMerk, 1, 2);
        gridSepeda.add(new Label("Harga (Rp):"), 0, 3);
        gridSepeda.add(tfHarga, 1, 3);

        gridSepeda.add(new Label("Stok:"), 2, 0);
        gridSepeda.add(tfStok, 3, 0);
        gridSepeda.add(lblKhusus1, 2, 1);
        gridSepeda.add(tfKhusus1, 3, 1);
        gridSepeda.add(lblKhusus2, 2, 2);
        gridSepeda.add(tfKhusus2, 3, 2);
        gridSepeda.add(btnTambah, 3, 3);

        // Bar Pencarian (HBox)
        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama atau merk sepeda untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Sepeda:"), tfCari);

        // TextArea Daftar Sepeda
        taDaftarSepeda = new TextArea();
        taDaftarSepeda.setEditable(false);
        taDaftarSepeda.setPrefRowCount(10);
        taDaftarSepeda.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarSepeda, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridSepeda, barCari, taDaftarSepeda);
        rootDashboard.setCenter(kontenUtama);

        // --- ZONA BOTTOM: Status Bar (HBox) ---
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");

        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // =========================================================
        // EVENT HANDLERS DASHBOARD
        // =========================================================

        // 1. ActionEvent ComboBox: Ubah 2 label atribut khusus sesuai jenis sepeda
        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Sepeda Balap".equals(jenis)) {
                lblKhusus1.setText("Ukuran Frame:");
                tfKhusus1.setPromptText("Contoh: 52 cm");
                lblKhusus2.setText("Jumlah Gear:");
                tfKhusus2.setPromptText("Contoh: 22");
            } else if ("Sepeda Gunung".equals(jenis)) {
                lblKhusus1.setText("Ukuran Roda:");
                tfKhusus1.setPromptText("Contoh: 27");
                lblKhusus2.setText("Jenis Suspensi:");
                tfKhusus2.setPromptText("Contoh: Air Suspension");
            } else {
                lblKhusus1.setText("Ukuran Roda:");
                tfKhusus1.setPromptText("Contoh: 16");
                lblKhusus2.setText("Mekanisme Lipat:");
                tfKhusus2.setPromptText("Contoh: 3-Part Fold");
            }
        });

        // 2. ActionEvent Tambah Sepeda
        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                String merk = tfMerk.getText().trim();

                if (nama.isEmpty() || merk.isEmpty() || tfHarga.getText().trim().isEmpty()
                        || tfStok.getText().trim().isEmpty()
                        || tfKhusus1.getText().trim().isEmpty() || tfKhusus2.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                double harga = Double.parseDouble(tfHarga.getText().trim());
                int stok = Integer.parseInt(tfStok.getText().trim());

                if ("Sepeda Balap".equals(jenis)) {
                    String ukuranFrame = tfKhusus1.getText().trim();
                    int jumlahGear = Integer.parseInt(tfKhusus2.getText().trim());
                    manajemenToko.tambahSepeda(new sepedaBalap(nama, merk, harga, stok, ukuranFrame, jumlahGear));
                } else if ("Sepeda Gunung".equals(jenis)) {
                    int ukuranRoda = Integer.parseInt(tfKhusus1.getText().trim());
                    String jenisSuspensi = tfKhusus2.getText().trim();
                    manajemenToko.tambahSepeda(new sepedaGunung(nama, merk, harga, stok, ukuranRoda, jenisSuspensi));
                } else {
                    int ukuranRoda = Integer.parseInt(tfKhusus1.getText().trim());
                    String mekanismeLipat = tfKhusus2.getText().trim();
                    manajemenToko.tambahSepeda(new sepedaLipat(nama, merk, harga, stok, ukuranRoda, mekanismeLipat));
                }

                tfNama.clear();
                tfMerk.clear();
                tfHarga.clear();
                tfStok.clear();
                tfKhusus1.clear();
                tfKhusus2.clear();

                perbaruiTampilanSepeda();
                lblStatusBar.setText("Sukses: Sepeda \"" + merk + " " + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga, Stok, Jumlah Gear, atau Ukuran Roda harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        // 3. ActionEvent Simpan & Refresh
        btnSimpanFile.setOnAction(event -> {
            tokoSepeda.simpanDataKeFile();
            lblStatusBar.setText("Data inventaris berhasil disimpan ke data_toko.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanSepeda();
            lblStatusBar.setText("Daftar sepeda berhasil dimuat ulang.");
        });

        // 4. ActionEvent Logout
        btnLogout.setOnAction(event -> {
            tokoSepeda.simpanDataKeFile();
            primaryStage.setTitle("Toko Sepeda - Login Kasir");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        // 5. KeyEvent: Live Search
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarSepeda.setText(manajemenToko.cariSepedaLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // 6. MouseEvent: Hover & Double-Click
        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan sepeda baru ke inventaris.");
        });
        btnTambah.setOnMouseExited(event ->
            btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarSepeda.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanSepeda();
                lblStatusBar.setText("Double-click terdeteksi: Daftar sepeda disegarkan.");
            }
        });

        return new Scene(rootDashboard, 920, 580);
    }

    private void perbaruiTampilanSepeda() {
        taDaftarSepeda.setText(manajemenToko.getSemuaSepedaTeks());
        lblStatistik.setText(
            "Toko : Toko Sepeda Maju Jaya\n"
            + "Total Model : " + manajemenToko.getJumlahJenisSepeda() + " jenis"
        );
}

    public static void main(String[] args) {
        launch(args);
    }
}