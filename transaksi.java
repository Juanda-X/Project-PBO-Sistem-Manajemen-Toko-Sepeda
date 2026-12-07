import java.text.NumberFormat;
import java.util.Locale;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class transaksi {
    // Association: Method menerima objek Pelanggan dan Sepeda sebagai parameter
    public static boolean prosesBeli(Pelanggan pelanggan, Sepeda sepeda, int jumlah, String alamat) {
        NumberFormat formatRupiah = NumberFormat.getNumberInstance(new Locale("id", "ID"));

        System.out.println("\n================= STRUK TRANSAKSI =================");
        System.out.println("Pelanggan : " + pelanggan.getNama() + " (ID: " + pelanggan.getIdPelanggan() + ")");
        System.out.println("Item      : " + sepeda.getNama());
        System.out.println("Harga     : " + formatRupiah.format(sepeda.getHarga()));
        
        if (sepeda.kurangiStok(jumlah)) {
            System.out.println("Status    : Berhasil memproses pembelian " + jumlah + " unit.");
            if (alamat != null && !alamat.isEmpty()) {
                System.out.println("Pengiriman: Akan dikirim ke alamat " + alamat);
            } else {
                System.out.println("Pengiriman: Pembelian Offline (Bawa Pulang)");
            }
            System.out.println("===================================================");
            return true;
        } else {
            System.out.println("Status    : Gagal! Stok tidak mencukupi atau tidak valid.");
            System.out.println("===================================================");
            return false;
        }
    }

    public static String prosesBeliGUI(Pelanggan pelanggan, Sepeda sepeda, int jumlah, String alamat, LocalDate tanggalBeli) {
    NumberFormat formatRupiah = NumberFormat.getNumberInstance(new Locale("id", "ID"));
    if (!sepeda.kurangiStok(jumlah)) {
        throw new IllegalArgumentException("Stok tidak mencukupi atau jumlah beli tidak valid.");
    }

    double totalHarga = sepeda.getHarga() * jumlah;
    String jenisBeli = (alamat == null || alamat.trim().isEmpty())
            ? "Offline (Ambil di Toko)"
            : "Online (Kirim ke: " + alamat.trim() + ")";

    StringBuilder struk = new StringBuilder();
    struk.append("Pelanggan : ").append(pelanggan.getNama()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
    struk.append("Sepeda    : ").append(sepeda.getMerk()).append(" ").append(sepeda.getNama()).append("\n");
    struk.append("Jumlah    : ").append(jumlah).append(" unit\n");
    struk.append("Total     : Rp ").append(formatRupiah.format(totalHarga)).append("\n");
    struk.append("Tanggal   : ").append(tanggalBeli).append("\n");
    struk.append("Pengiriman: ").append(jenisBeli);

    try (FileWriter tulis = new FileWriter("log_transaksi.txt", true)) {
        String log = "[" + tanggalBeli + "] Pelanggan: " + pelanggan.getNama()
                + " (" + pelanggan.getIdPelanggan() + ") | Sepeda: " + sepeda.getNama()
                + " | Jumlah: " + jumlah + " | " + jenisBeli + "\n";
        tulis.write(log);
    } catch (IOException e) {
        struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
    }

    return struk.toString();
}

}