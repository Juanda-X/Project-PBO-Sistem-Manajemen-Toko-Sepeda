import java.text.NumberFormat;
import java.util.Locale;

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
}