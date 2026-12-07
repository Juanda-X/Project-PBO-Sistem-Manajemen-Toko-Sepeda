import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class tokoSepedaGUI extends Application {

    private toko manajemenToko;
    private Stage primaryStage;
    private Scene sceneLogin;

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

        // 2. Bangun Scene Login
        sceneLogin = buatSceneLogin();

        // 3. Pengaturan Stage
        primaryStage.setTitle("Toko Sepeda - Login Kasir");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Auto-save & konfirmasi WindowEvent saat jendela ditutup
        primaryStage.setOnCloseRequest(event -> {
            boolean yakin = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar",
                    "Menutup Aplikasi Toko Sepeda",
                    "Simpan data terbaru dan keluar dari aplikasi?");
            if (yakin) {
                tokoSepeda.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data toko tersimpan.");
            } else {
                event.consume(); // Mencegah jendela tertutup jika user memilih Cancel
            }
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
                bukaDashboardFXML(user);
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
    // SCENE 2: DASHBOARD UTAMA (FXML + Controller)
    // =========================================================
    private void bukaDashboardFXML(String namaKasir) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DashboardView.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(manajemenToko, namaKasir, () -> {
                primaryStage.setTitle("Toko Sepeda - Login Kasir");
                primaryStage.setScene(sceneLogin);
                primaryStage.setResizable(false);
                primaryStage.setMinWidth(420);
                primaryStage.setMinHeight(320);
                primaryStage.setWidth(420);
                primaryStage.setHeight(330);
                primaryStage.centerOnScreen();
            });

            primaryStage.setTitle("Toko Sepeda - Dashboard FXML");
            primaryStage.setScene(new Scene(root, 980, 660));
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            primaryStage.centerOnScreen();
        } catch (IOException | NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat FXML",
                    "DashboardView.fxml tidak ditemukan atau bermasalah.",
                    e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
