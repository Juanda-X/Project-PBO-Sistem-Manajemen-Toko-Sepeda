import java.util.ArrayList;
import java.util.HashMap;
import java.io.Serializable;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class toko implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaToko;
    private ruangPameran ruangUtama; // COMPOSITION: Toko sepenuhnya memiliki objek RuangPameran
    // AGGREGATION: Toko memiliki daftar sepeda.
    private ArrayList<Sepeda> daftarSepeda; 
    private HashMap<String, Pelanggan> dataPelanggan;

    public toko(String namaToko) {
        this.namaToko = namaToko;
        // Instansiasi Composition internal dalam constructor
        this.ruangUtama = new ruangPameran("Showroom Utama FIXFIX", 50);
        this.daftarSepeda = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaToko() {
        System.out.println("Toko " + namaToko + " dibuka.");
        ruangUtama.bukaRuagan();
    }

    public void tambahSepeda(Sepeda sepeda) {
        daftarSepeda.add(sepeda);
        System.out.println("Sepeda " + sepeda.getNama() + " berhasil ditambahkan ke toko.");
    }

    public void lihatSemuaSepeda() {
        if (daftarSepeda.isEmpty()) {
            System.out.println("Belum ada sepeda yang tersedia.");
            return;
        }

        for (int i = 0; i < daftarSepeda.size(); i++) {
            System.out.println("\nSepeda ke-" + (i + 1));
            daftarSepeda.get(i).tampilkanInfo();
            daftarSepeda.get(i).panduanPerawatan();

            if (daftarSepeda.get(i) instanceof servis) {
                ((servis) daftarSepeda.get(i)).servisRutin();
            }
            if (daftarSepeda.get(i) instanceof ujiCoba) {
                ((ujiCoba) daftarSepeda.get(i)).ujiCobaLintasan();
            }
        }
    }

    public void cariSepeda(String nama) throws tokoSepedaException {
        System.out.println("Mencari Sepeda dengan Nama: " + nama);
        boolean ditemukan = false;
        for (Sepeda s : daftarSepeda) {
            if (s.cariSepeda(nama)) {
                System.out.println("Sepeda ditemukan:");
                s.tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new tokoSepedaException("Gagal: Sepeda dengan nama '" + nama + "' tidak terdaftar.");
        }
    }

    public void tambahPelanggan(Pelanggan p) {
        dataPelanggan.put(p.getIdPelanggan(), p);
        System.out.println("Berhasil menambahkan anggota!");
    }

    public void cariPelanggan(String id) {
        if (dataPelanggan.containsKey(id)) {
            System.out.println("Ditemukan! Nama: " + dataPelanggan.get(id).getNama());
        } else {
            System.out.println("Pelanggan dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaPelanggan() {
        System.out.println("Total Pelanggan Terdaftar: " + dataPelanggan.size());
        for (Pelanggan p : dataPelanggan.values()) {
            System.out.println("- ID: " + p.getIdPelanggan() + " | Nama: " + p.getNama());
        }
    }

    // Getter pendukung untuk Relasi Association
    public Pelanggan getPelanggan(String id) { return dataPelanggan.get(id); }
    public Sepeda getSepedaInt(int index) { return daftarSepeda.get(index); }
    public int getJumlahSepeda() { return daftarSepeda.size(); }
    public void hapusSepeda(int index) { daftarSepeda.remove(index); }


    public String getSemuaSepedaTeks() {
        if (daftarSepeda == null || daftarSepeda.isEmpty()) {
            return "Belum ada sepeda yang tersedia.";
        }

        StringBuilder info = new StringBuilder();
        for (int i = 0; i < daftarSepeda.size(); i++) {
            info.append(i + 1).append(". ").append(daftarSepeda.get(i).getInfoTeks()).append("\n");
        }
        return info.toString();
    }

    public String cariSepedaLiveTeks(String kataKunci) {
    if (kataKunci == null || kataKunci.trim().isEmpty()) {
        return getSemuaSepedaTeks();
    }
    StringBuilder sb = new StringBuilder();
    int nomor = 1;
    String key = kataKunci.trim().toLowerCase();
    for (Sepeda s : daftarSepeda) {
        if (s.getMerk().toLowerCase().contains(key) || s.getMerk().toLowerCase().contains(key)) {
            sb.append(nomor++).append(". ")
              .append(s.getInfoTeks())
              .append("\n");
        }
    }
    if (sb.length() == 0) {
        return "Tidak ada sepeda yang cocok dengan kata kunci: \"" + kataKunci + "\"";
    }
    return sb.toString();
}

public int getJumlahJenisSepeda() {
    return (daftarSepeda != null) ? daftarSepeda.size() : 0;
}

public String getNamaToko() { return namaToko; }
public void setNamaToko(String namaToko) { this.namaToko = namaToko; }

public boolean isIdPelangganTerdaftar(String id) {
    return dataPelanggan.containsKey(id);
}

public ArrayList<Sepeda> getDaftarSepeda() {
    return this.daftarSepeda;
}

public ArrayList<Pelanggan> getDaftarPelanggan() {
    return new ArrayList<>(this.dataPelanggan.values());
}

public Sepeda cariSepedaObjek(String nama) throws tokoSepedaException {
    if (nama == null || nama.trim().isEmpty()) {
        throw new tokoSepedaException("Nama sepeda tidak boleh kosong.");
    }
    for (Sepeda s : daftarSepeda) {
        if (s.cariSepeda(nama.trim())) {
            return s;
        }
    }
    throw new tokoSepedaException("Sepeda dengan nama '" + nama + "' tidak ditemukan.");
}

public String bacaLogTransaksiTeks() {
    File fileLog = new File("log_transaksi.txt");
    if (!fileLog.exists()) {
        return "Belum ada catatan transaksi pada log_transaksi.txt.";
    }
    StringBuilder sb = new StringBuilder();
    try (Scanner mesinBaca = new Scanner(fileLog)) {
        while (mesinBaca.hasNextLine()) {
            sb.append(mesinBaca.nextLine()).append("\n");
        }
    } catch (FileNotFoundException e) {
        return "Gagal membaca file log: " + e.getMessage();
    }
    return sb.toString();
}

}
