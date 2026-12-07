import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private toko manajemenToko;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    // --- TOP & BOTTOM ---
    @FXML private Label lblJudulToko;
    @FXML private Label lblKasirAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- TAB 1: SEPEDA ---
    @FXML private ToggleGroup tgJenisSepeda;
    @FXML private RadioButton rbSepedaBalap;
    @FXML private RadioButton rbSepedaGunung;
    @FXML private RadioButton rbSepedaLipat;

    @FXML private TextField tfNama;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfMerk;
    @FXML private Label lblErrorMerk;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblErrorStok;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus1;
    @FXML private TextField tfKhusus1;
    @FXML private Label lblErrorKhusus1;
    @FXML private Label lblKhusus2;
    @FXML private TextField tfKhusus2;
    @FXML private Label lblErrorKhusus2;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariSepeda;
    @FXML private ListView<String> lvSepeda;

    // --- TAB 2: PELANGGAN ---
    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPelanggan;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private TextField tfNoHp;
    @FXML private Label lblErrorNoHp;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPelanggan;

    // --- TAB 3: TRANSAKSI & LOG ---
    @FXML private TextField tfIdPembeli;
    @FXML private ComboBox<String> cbPilihSepeda;
    @FXML private TextField tfJumlahBeli;
    @FXML private TextField tfAlamat;
    @FXML private DatePicker dpTanggalBeli;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Road & Racing", "Mountain & Trail", "Urban & Folding", "Komuter", "Umum");
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalBeli.setValue(LocalDate.now());
    }

    public void initData(toko manajemenToko, String namaKasir, Runnable onLogout) {
        this.manajemenToko = manajemenToko;
        this.onLogoutCallback = onLogout;

        lblJudulToko.setText(manajemenToko.getNamaToko().toUpperCase());
        lblKasirAktif.setText("Kasir: " + namaKasir);
        refreshSemuaTampilan();
    }

    // =========================================================
    // TAB 1: EVENT HANDLING, VALIDASI, ERROR HANDLING & DIALOG
    // =========================================================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbSepedaBalap.isSelected()) {
            lblKhusus1.setText("Ukuran Frame:");
            tfKhusus1.setPromptText("Contoh: L / 52 cm");
            lblKhusus2.setText("Jumlah Gear:");
            tfKhusus2.setPromptText("Contoh: 22");
        } else if (rbSepedaGunung.isSelected()) {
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
        bersihkanErrorKhusus();
    }

    // 1. ActionEvent (event.getSource) untuk 2 tombol berbeda
    @FXML
    private void handleAksiSepeda(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahSepeda".equals(sumber.getId())) {
            prosesTambahSepeda();
        } else if ("btnResetSepeda".equals(sumber.getId())) {
            resetFormSepeda();
            lblStatusBar.setText("Form sepeda dibersihkan.");
        }
    }

    // 2. KeyEvent (KeyCode.ENTER) pada TextField
    @FXML
    private void handleKeyFormSepeda(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahSepeda();
        }
    }

    private void prosesTambahSepeda() {
        bersihkanErrorSepeda();
        boolean isValid = true;

        String nama = tfNama.getText().trim();
        String merk = tfMerk.getText().trim();
        String kategori = cbKategori.getValue();
        String teksHarga = tfHarga.getText().trim();
        String teksStok = tfStok.getText().trim();
        LocalDate tanggalMasuk = dpTanggalMasuk.getValue();
        String teksKhusus1 = tfKhusus1.getText().trim();
        String teksKhusus2 = tfKhusus2.getText().trim();

        // VALIDASI 1: Presence & Length Check
        if (nama.isEmpty()) {
            setErrorField(tfNama, lblErrorNama, "Nama sepeda wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNama, lblErrorNama, "Nama sepeda minimal 3 karakter.");
            isValid = false;
        }

        if (merk.isEmpty()) {
            setErrorField(tfMerk, lblErrorMerk, "Merk sepeda wajib diisi.");
            isValid = false;
        }

        // VALIDASI 2: Null Check ComboBox & DatePicker + Boundary Date
        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Silakan pilih kategori sepeda.");
            isValid = false;
        }

        if (tanggalMasuk == null) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tanggalMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            isValid = false;
        }
        if (teksStok.isEmpty()) {
            setErrorField(tfStok, lblErrorStok, "Stok wajib diisi.");
            isValid = false;
        }
        if (teksKhusus1.isEmpty()) {
            setErrorField(tfKhusus1, lblErrorKhusus1, "Kolom ini wajib diisi.");
            isValid = false;
        }
        if (teksKhusus2.isEmpty()) {
            setErrorField(tfKhusus2, lblErrorKhusus2, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Sepeda Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        // ERROR HANDLING BERLAPIS: NumberFormatException, IllegalArgumentException, Exception
        try {
            double harga = Double.parseDouble(teksHarga);
            int stok = Integer.parseInt(teksStok);

            if (harga <= 0) {
                setErrorField(tfHarga, lblErrorHarga, "Harga harus lebih dari 0.");
                throw new IllegalArgumentException("Harga sepeda harus lebih besar dari Rp 0.");
            }
            if (stok < 0) {
                setErrorField(tfStok, lblErrorStok, "Stok tidak boleh negatif.");
                throw new IllegalArgumentException("Stok sepeda minimal 0.");
            }

            Sepeda sepedaBaru;
            if (rbSepedaBalap.isSelected()) {
                int jumlahGear = Integer.parseInt(teksKhusus2);
                if (jumlahGear <= 0) throw new IllegalArgumentException("Jumlah gear harus lebih dari 0.");
                sepedaBaru = new sepedaBalap(nama, merk, harga, stok, teksKhusus1, jumlahGear);
            } else if (rbSepedaGunung.isSelected()) {
                int ukuranRoda = Integer.parseInt(teksKhusus1);
                if (ukuranRoda <= 0) throw new IllegalArgumentException("Ukuran roda harus lebih dari 0.");
                sepedaBaru = new sepedaGunung(nama, merk, harga, stok, ukuranRoda, teksKhusus2);
            } else {
                int ukuranRoda = Integer.parseInt(teksKhusus1);
                if (ukuranRoda <= 0) throw new IllegalArgumentException("Ukuran roda harus lebih dari 0.");
                sepedaBaru = new sepedaLipat(nama, merk, harga, stok, ukuranRoda, teksKhusus2);
            }

            sepedaBaru.setKategori(kategori);
            sepedaBaru.setTanggalMasuk(tanggalMasuk);
            sepedaBaru.setCatatan(taCatatan.getText().trim());
            sepedaBaru.setTersedia(chkTersedia.isSelected());

            manajemenToko.tambahSepeda(sepedaBaru);
            resetFormSepeda();
            refreshSemuaTampilan();

            lblStatusBar.setText("Sepeda \"" + merk + " " + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Sepeda baru berhasil ditambahkan ke " + manajemenToko.getNamaToko() + ".");

        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Pastikan kolom Harga, Stok, serta Ukuran Roda/Jumlah Gear diisi dengan angka yang valid.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Nilai Di Luar Rentang", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Sepeda", e.getMessage());
            e.printStackTrace();
        }
    }

    // 3. KeyEvent Live Search
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListSepeda(tfCariSepeda.getText());
        lblStatusBar.setText("Filter pencarian aktif: \"" + tfCariSepeda.getText() + "\"");
    }

    // 4. MouseEvent: Klik Ganda (Detail) & Klik Kanan (Koordinat)
    @FXML
    private void handleKlikDaftarSepeda(MouseEvent event) {
        int idxList = lvSepeda.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        Sepeda terpilih = manajemenToko.getSepedaInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Sepeda",
                    terpilih.getMerk() + " " + terpilih.getNama(),
                    terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol aksi di bawah.",
                    terpilih.getNama(), event.getX(), event.getY()));
        }
    }

    // 5. TextInputDialog + Custom Exception (tokoSepedaException)
    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Sepeda (Exact)", "Pencarian Nama Tepat",
                "Masukkan nama lengkap sepeda:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Nama pencarian tidak boleh kosong.");
                return;
            }
            try {
                Sepeda ditemukan = manajemenToko.cariSepedaObjek(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Sepeda Ditemukan",
                        ditemukan.getMerk() + " " + ditemukan.getNama(),
                        ditemukan.getDetailLengkap());
            } catch (tokoSepedaException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    // 6. ChoiceDialog + Pengecekan Interface servis / ujiCoba
    @FXML
    private void handleCekLayanan(ActionEvent event) {
        try {
            int idxList = lvSepeda.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu sepeda pada daftar.");
            }
            Sepeda terpilih = manajemenToko.getSepedaInt(indeksTampil.get(idxList));

            List<String> opsi = List.of("Panduan Perawatan", "Servis Rutin", "Uji Coba Lintasan");
            Optional<String> pilihan = DialogHelper.tampilkanPilihan(
                    "Layanan Sepeda", "Pilih layanan untuk: " + terpilih.getNama(),
                    "Jenis layanan:", "Panduan Perawatan", opsi);

            pilihan.ifPresent(layanan -> {
                if ("Servis Rutin".equals(layanan)) {
                    if (terpilih instanceof servis) {
                        ((servis) terpilih).servisRutin();
                        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Servis Rutin",
                                "Sepeda " + terpilih.getNama() + " mendukung Servis Rutin (cek konsol untuk detail).");
                    } else {
                        DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                                terpilih.getNama() + " tidak mengimplementasikan interface servis.");
                    }
                } else if ("Uji Coba Lintasan".equals(layanan)) {
                    if (terpilih instanceof ujiCoba) {
                        ((ujiCoba) terpilih).ujiCobaLintasan();
                        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Uji Coba Lintasan",
                                "Sepeda " + terpilih.getNama() + " mendukung Uji Coba Lintasan (cek konsol untuk detail).");
                    } else {
                        DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                                terpilih.getNama() + " tidak mengimplementasikan interface ujiCoba.");
                    }
                } else {
                    terpilih.panduanPerawatan();
                    DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Panduan Perawatan",
                            "Panduan perawatan untuk " + terpilih.getNama() + " telah dicetak di konsol.");
                }
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    // 7. AlertType.CONFIRMATION untuk Hapus Sepeda
    @FXML
    private void handleHapusSepeda(ActionEvent event) {
        int idxList = lvSepeda.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih sepeda yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Sepeda target = manajemenToko.getSepedaInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Sepeda: " + target.getMerk() + " " + target.getNama(),
                "Apakah Anda yakin ingin menghapus sepeda ini secara permanen?");

        if (setuju) {
            manajemenToko.hapusSepeda(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Sepeda \"" + target.getNama() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data sepeda berhasil dihapus.");
        }
    }

    // =========================================================
    // TAB 2: REGISTRASI PELANGGAN (REGEX & UNIQUENESS)
    // =========================================================

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            return;
        }

        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmail.getText().trim();
        String noHp = tfNoHp.getText().trim();

        // Validasi ID: Presence, Length, Uniqueness
        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (id.length() < 4) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan minimal 4 karakter.");
            isValid = false;
        } else if (manajemenToko.isIdPelangganTerdaftar(id)) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        // Validasi Nama
        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama minimal 3 karakter.");
            isValid = false;
        }

        // Validasi Email dengan Regex
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (contoh: budi@gmail.com).");
            isValid = false;
        }

        // Validasi No HP dengan Regex
        if (!noHp.matches("^08\\d{8,11}$")) {
            setErrorField(tfNoHp, lblErrorNoHp, "No. HP harus diawali 08 dan terdiri dari 10-13 digit angka.");
            isValid = false;
        }

        // Validasi CheckBox
        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui syarat & ketentuan toko.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID, Nama, Email, No. HP, dan persetujuan.");
            return;
        }

        manajemenToko.tambahPelanggan(new Pelanggan(id, nama, email, noHp));
        resetFormPelanggan();
        refreshSemuaTampilan();
        lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Pelanggan " + nama + " berhasil didaftarkan ke HashMap toko.");
    }

    // =========================================================
    // TAB 3: TRANSAKSI PEMBELIAN & LOG
    // =========================================================

    @FXML
    private void handleProsesBeli(ActionEvent event) {
        String idPembeli = tfIdPembeli.getText().trim();
        int idxSepeda = cbPilihSepeda.getSelectionModel().getSelectedIndex();
        String teksJumlah = tfJumlahBeli.getText().trim();
        String alamat = tfAlamat.getText().trim();
        LocalDate tglBeli = dpTanggalBeli.getValue();

        if (idPembeli.isEmpty() || idxSepeda < 0 || teksJumlah.isEmpty() || tglBeli == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID Pelanggan, pilihan sepeda, jumlah beli, dan tanggal transaksi.");
            return;
        }

        Pelanggan pembeli = manajemenToko.getPelanggan(idPembeli);
        if (pembeli == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pelanggan Tidak Ditemukan",
                    "ID \"" + idPembeli + "\" belum terdaftar. Daftarkan di tab Manajemen Pelanggan terlebih dahulu.");
            return;
        }

        try {
            int jumlah = Integer.parseInt(teksJumlah);
            Sepeda item = manajemenToko.getSepedaInt(idxSepeda);

            String struk = transaksi.prosesBeliGUI(pembeli, item, jumlah, alamat, tglBeli);
            if (item.getStok() == 0) {
                manajemenToko.hapusSepeda(idxSepeda);
            }

            tfJumlahBeli.clear();
            tfAlamat.clear();
            refreshSemuaTampilan();

            lblStatusBar.setText("Transaksi berhasil dicatat untuk " + pembeli.getNama() + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Transaksi",
                    "Pembelian Berhasil", struk);

        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Input",
                    "Jumlah beli harus berupa angka bulat.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Stok / Jumlah Tidak Valid", e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(manajemenToko.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    // =========================================================
    // AKSI TOOLBAR TOP
    // =========================================================

    @FXML
    private void handleUbahNamaToko(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko", "Pembaruan Identitas Toko",
                "Masukkan nama toko baru:", manajemenToko.getNamaToko());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama toko minimal 3 karakter.");
            } else {
                manajemenToko.setNamaToko(namaBaru.trim());
                lblJudulToko.setText(manajemenToko.getNamaToko().toUpperCase());
                lblStatusBar.setText("Nama toko diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        tokoSepeda.simpanDataKeFile();
        lblStatusBar.setText("Data toko berhasil disimpan ke data_toko.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data sepeda dan pelanggan telah disimpan ke data_toko.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            tokoSepeda.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    // =========================================================
    // HELPER INTERNAL
    // =========================================================

    private void refreshSemuaTampilan() {
        muatListSepeda(tfCariSepeda.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : manajemenToko.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " - " + p.getNama()
                    + " (" + p.getEmail() + " | " + p.getNoHp() + ")");
        }

        cbPilihSepeda.getItems().clear();
        for (Sepeda s : manajemenToko.getDaftarSepeda()) {
            cbPilihSepeda.getItems().add(s.getMerk() + " " + s.getNama() + " (Stok: " + s.getStok() + ")");
        }

        taLogTransaksi.setText(manajemenToko.bacaLogTransaksiTeks());
        lblStatistik.setText("Sepeda: " + manajemenToko.getJumlahSepeda()
                + " | Pelanggan: " + manajemenToko.getDaftarPelanggan().size());
    }

    private void muatListSepeda(String filter) {
        lvSepeda.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<Sepeda> semua = manajemenToko.getDaftarSepeda();

        for (int i = 0; i < semua.size(); i++) {
            Sepeda s = semua.get(i);
            if (kunci.isEmpty()
                    || s.getNama().toLowerCase().contains(kunci)
                    || s.getMerk().toLowerCase().contains(kunci)) {
                lvSepeda.getItems().add((indeksTampil.size() + 1) + ". " + s.getInfoTeks()
                        + " [" + s.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorKhusus() {
        tfKhusus1.setStyle(""); lblErrorKhusus1.setText("");
        tfKhusus2.setStyle(""); lblErrorKhusus2.setText("");
    }

    private void bersihkanErrorSepeda() {
        tfNama.setStyle("");           lblErrorNama.setText("");
        tfMerk.setStyle("");           lblErrorMerk.setText("");
        cbKategori.setStyle("");       lblErrorKategori.setText("");
        tfHarga.setStyle("");          lblErrorHarga.setText("");
        tfStok.setStyle("");           lblErrorStok.setText("");
        dpTanggalMasuk.setStyle("");   lblErrorTanggal.setText("");
        bersihkanErrorKhusus();
    }

    private void resetFormSepeda() {
        bersihkanErrorSepeda();
        tfNama.clear();
        tfMerk.clear();
        cbKategori.setValue(null);
        tfHarga.clear();
        tfStok.clear();
        dpTanggalMasuk.setValue(LocalDate.now());
        tfKhusus1.clear();
        tfKhusus2.clear();
        taCatatan.clear();
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle("");   lblErrorIdPelanggan.setText("");
        tfNamaPelanggan.setStyle(""); lblErrorNamaPelanggan.setText("");
        tfEmail.setStyle("");         lblErrorEmail.setText("");
        tfNoHp.setStyle("");          lblErrorNoHp.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        tfEmail.clear();
        tfNoHp.clear();
        chkSetujuAturan.setSelected(false);
    }
}