import java.util.Scanner;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.io.FileWriter;
import java.io.FileNotFoundException;


public class tokoSepeda {
    private static ArrayList<Sepeda> daftarSepeda = new ArrayList<>();
    private static HashMap<String, String> dataPelanggan = new HashMap<>();
    private static toko tokoFIXFIX;

    // Method pembelian sepeda dengan parameter Superclass Sepeda
    public static boolean prosesPembelianOffline(Sepeda sepeda, int jumlahSepedaDibeli) {
        if (!sepeda.kurangiStok(jumlahSepedaDibeli)) {
            System.out.println("Proses Pembelian sepeda gagal! Jumlah pembelian tidak valid atau stok tidak mencukupi.");
            return false;
        }

        System.out.println(" === Proses Pembelian Sepeda === ");
        sepeda.tampilkanInfo();

        System.out.println("\nPembelian Sepeda " + sepeda.getNama() 
        + " sebanyak "+ jumlahSepedaDibeli + " unit" 
        + ", berhasil dilakukan dan akan segera diposes. Terimakasih sudah berbelanja di toko Sepeda FIXFIX.");

        catatLogTransaksi("[OFFLINE] Sepeda: " + sepeda.getNama() + " | Jumlah: " + jumlahSepedaDibeli + " Unit");
        return true;
    }

    public static boolean prosesPembelianOnline(Sepeda sepeda, String alamatPengiriman, int jumlahSepedaDibeli) {
        if (alamatPengiriman == null || alamatPengiriman.trim().isEmpty()) {
            System.out.println("Proses pembelian gagal! Alamat pengiriman harus diisi.");
            return false;
        }

        if (!sepeda.kurangiStok(jumlahSepedaDibeli)) {
            System.out.println("Proses Pembelian sepeda gagal! Jumlah pembelian tidak valid atau stok tidak mencukupi.");
            return false;
        }

        System.out.println(" === Proses Pembelian Sepeda Online === ");
        sepeda.tampilkanInfo();

        System.out.println("\nPembelian Sepeda " + sepeda.getNama()
         + " sebanyak " + jumlahSepedaDibeli +" unit" + ", berhasil dilakukan dan akan segera dikirim ke alamat: " 
         + alamatPengiriman + ". Terimakasih sudah berbelanja di toko Sepeda FIXFIX.");

         catatLogTransaksi("[OFFLINE] Sepeda: " + sepeda.getNama() + " | Jumlah: " + jumlahSepedaDibeli + " Unit | Alamat: " + alamatPengiriman);
         return true;
    }

    // Jika stok habis, item dihapus dari system
    public static int hapusSepeda(Sepeda[] sepeda, int jumlahSepeda, int indeks) {
        if (sepeda[indeks].getStok() == 0) {
            System.out.println("Stok sepeda habis. " + sepeda[indeks].getNama() + " dihapus dari system.");

            // geser data ke posisi sebelumnya
            for (int i = indeks; i < jumlahSepeda - 1; i++) {
                sepeda[i] = sepeda[i + 1];
            }
            sepeda[jumlahSepeda - 1] = null;
            jumlahSepeda--;
        }

        return jumlahSepeda;
    }

    public static Sepeda cariSepeda(String nama) throws tokoSepedaException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new tokoSepedaException("Nama sepeda tidak boleh kosong.");
        }

        for (int i = 0; i < tokoFIXFIX.getJumlahSepeda(); i++) {
            Sepeda item = tokoFIXFIX.getSepedaInt(i);

            if (item.cariSepeda(nama)) {
                return item;
            }
        }

        throw new tokoSepedaException("Sepeda Tidak Ditemukan.");
    }

    public static void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_toko.dat");
            ObjectOutputStream objekKeluar = new ObjectOutputStream(fileKeluar);

            objekKeluar.writeObject(tokoFIXFIX); //Menyimpan objek toko
            objekKeluar.writeObject(daftarSepeda); //Menimpan daftar sepeda
            objekKeluar.writeObject(dataPelanggan); //Menyimapan data pelanggan
            objekKeluar.close();

            System.out.println("Data Toko Berhasil Disimpan.");
            System.out.println("File: data_toko.dat");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings ("unchecked")
    public static boolean muatDataDariFile() {
        File file = new File("data_toko.dat");

        if (!file.exists()) {
            System.out.println("File data tidak tersedia.");
            return false;
        }

        try {
            FileInputStream fileMasuk = new FileInputStream(file);
            ObjectInputStream objekMasuk = new ObjectInputStream(fileMasuk);

            tokoFIXFIX = (toko) objekMasuk.readObject(); //Muat kembali objek toko
            daftarSepeda = (ArrayList<Sepeda>) objekMasuk.readObject(); //Muat kembali daftar sepeda
            dataPelanggan = (HashMap<String, String>) objekMasuk.readObject(); //Muat kembali data pelanggan
            objekMasuk.close();

            System.out.println("Data Toko Berhasil Dimuat.");
            System.out.println("Jumlah sepeda pada daftar utama: " + tokoFIXFIX.getJumlahSepeda());
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Gagal memuat data: " + e.getMessage());
            return false;
        }
    }

    public static void catatLogTransaksi(String keterangan) {
        try {
            // Paramater true agar log lama tidak diitimpa data baru
            FileWriter tulis = new FileWriter("log_transaksi.txt", true);
            tulis.write(keterangan + "\n");
            tulis.close();
        } catch (IOException e) {
            System.out.println("Gagal memuat log transaksi: " + e.getMessage());
        }
    }

    public static void bacaLogTransaksi() {
        System.out.println("=== Riwayat Log Transaksi Toko Sepeda FIXFIX ===");
        File fileLog = new File("log_transaksi.txt");

        if (!fileLog.exists()) {
            System.out.println("Belum ada riwayat transaksi yang tercatat.");
            return;
        }

        try {
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                String baris = mesinBaca.nextLine();
                System.out.println(baris);
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membaca file log: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        
        boolean running = true;

        System.out.println("======================================");
        System.out.println("Selamat Datang di Toko Sepeda FIXFIX");
        System.out.println("======================================");


    if (!muatDataDariFile()) {
        System.out.println("Membuat data awal toko...");
        tokoFIXFIX = new toko("Toko Sepeda FIXFIX");
        
        tokoFIXFIX.tambahSepeda(new sepedaLipat("Pasific Noris", "Pasific", 25650000, 3, 700, "MID"));
        tokoFIXFIX.tambahSepeda(new sepedaGunung("Polygon Xtrada", "Polygon", 65000000, 5, 700, "Air Suspension"));
        tokoFIXFIX.tambahSepeda(new sepedaBalap("BXT Full Carbon 700", "BXT", 123550000, 3, "L", 1));

        // Data Awal Pelanggan
        tokoFIXFIX.tambahPelanggan(new Pelanggan("KIW01", "Jo Jahyun"));
        tokoFIXFIX.tambahPelanggan(new Pelanggan("KIW02", "Vinny Hong"));
        tokoFIXFIX.tambahPelanggan(new Pelanggan("KIW03", "Kwon Hyuk"));

    } else {
        System.out.println("Data sebelumnya berhasil dipulihkan.");
    }

    tokoFIXFIX.bukaToko();
    simpanDataKeFile();

        while (running) {
            System.out.println("\n  === Menu Utama Toko Sepeda FIXFIX ===  ");
            System.out.println("1. Tambah Sepeda");
            System.out.println("2. Tampilkan Semua Sepeda yang Tersedia");
            System.out.println("3. Cari Sepeda");
            System.out.println("4. Proses Pembelian");
            System.out.println("5. Proses Pembelian (Asosiasi)");
            System.out.println("6. Manajemen Data Pelanggan");
            System.out.println("7. Lihat Riwayat Log Transaksi");
            System.out.println("8. Simpan & Keluar");
            System.out.print("Pilih menu (1-8): ");

            int pilihan = input.nextInt();
            input.nextLine();

            System.out.println("\n");

            switch (pilihan) {
                case 1:
                        System.out.print("Masukkan Nama Sepeda: ");
                        String namaSepeda = input.nextLine();

                        System.out.print("Masukkan Merk Sepeda: ");
                        String merk = input.nextLine();

                        System.out.print("Masukkan harga Sepeda (Rp.): ");
                        double harga = input.nextDouble();

                        System.out.print("Masukkan Stok Sepeda: ");
                        int stok = input.nextInt();

                        System.out.println("\nPilih Jenis Sepeda: ");
                        System.out.println("1. Sepeda Gunung (MTB)");
                        System.out.println("2. Sepeda balap (Road Bike / Fixie)");
                        System.out.println("3. Sepeda Lipat (Folding Bike)");
                        System.out.print("masukkan Pilihan: ");

                        int jenis = input.nextInt();
                        input.nextLine();

                        if (jenis == 1) {
                            System.out.print("Masukkan ukuran roda: ");
                            int ukuranRoda = input.nextInt();
                            input.nextLine();

                            System.out.print("Masukkan jenis suspensi : ");
                            String suspensi = input.nextLine();

                            tokoFIXFIX.tambahSepeda(new sepedaGunung(namaSepeda, merk, harga, stok, ukuranRoda, suspensi));

                            System.out.println("Sepeda Gunung Berhasil Ditambahkan!");

                        } else if (jenis == 2) {
                            System.out.print("Masukkan ukuran frame (S - XXL): ");
                            String ukuranFrame = input.nextLine();

                            System.out.print("Masukkan jumlah gear: ");
                            int jumlahGear = input.nextInt();
                            input.nextLine();

                            tokoFIXFIX.tambahSepeda(new sepedaBalap(namaSepeda, merk, harga, stok, ukuranFrame, jumlahGear));

                            System.out.println("Sepeda Balap Berhasil Ditambahkan!");

                        } else if (jenis == 3) {
                            System.out.print("Masukkan ukuran roda: ");
                            int ukuranRoda = input.nextInt();
                            input.nextLine();

                            System.out.print("Masukkan mekanisme lipat (MID/TRIANGLE/VERTICAL): ");
                            String mekanismeLipat = input.nextLine();

                            tokoFIXFIX.tambahSepeda(new sepedaLipat(namaSepeda, merk, harga, stok, ukuranRoda, mekanismeLipat));

                            System.out.println("Sepeda Lipat Berhasil Ditambahkan!");

                        } else {
                            System.out.println("Maaf, jenis sepeda tidak valid.");
                        } 

                    break;

                case 2:
                    if (tokoFIXFIX.getJumlahSepeda() == 0) {
                        System.out.println("Belum ada sepeda yang tersedia.");
                    } else {
                        System.out.println("=== Daftar Sepeda yang Tersedia ===");

                        // Dinamic Binding Polymorphism
                        for (int i = 0; i < tokoFIXFIX.getJumlahSepeda(); i++) {
                            Sepeda s = tokoFIXFIX.getSepedaInt(i);
                            System.out.println("\nSepeda ke-" + (i + 1));
                            s.tampilkanInfo();

                            s.panduanPerawatan();

                            if (s instanceof servis) {
                                servis itemDiservis = (servis) s;
                                itemDiservis.servisRutin();
                            }

                            if (s instanceof ujiCoba) {
                                ujiCoba itemUjiCoba = (ujiCoba) s;
                                itemUjiCoba.ujiCobaLintasan();
                            }
                        }
                    }
                    break;

                case 3: 
                    System.out.print("Masukkan nama sepeda: ");
                    String nama = input.nextLine();

                    try {
                        Sepeda hasil = cariSepeda(nama);
                        System.out.println("Sepeda ditemukan: ");
                        hasil.tampilkanInfo();
                    } catch (tokoSepedaException e) {
                        System.out.println(e.getMessage());
                    } finally {
                        System.out.println("Pencarian Sepeda selesai.");
                    }
                    break;
                
                case 4:
                    if (tokoFIXFIX.getJumlahSepeda() == 0) {
                        System.out.println("Belum ada sepeda yang tersedia.");
                    } else {
                        System.out.println("=== Pilih Sepeda yang Ingin Dibeli ===");
                        
                        for (int i = 0; i < tokoFIXFIX.getJumlahSepeda(); i++) {
                            Sepeda s = tokoFIXFIX.getSepedaInt(i);
                            System.out.println((i + 1) + ". " + s.getNama() + " (Stok: " + s.getStok() + ")");
                        }

                        System.out.print("Pilih nomor sepeda yang ingin dibeli: ");
                        int nomorSepeda = input.nextInt();
                        input.nextLine();

                        if (nomorSepeda >= 1 && nomorSepeda <= tokoFIXFIX.getJumlahSepeda()) {
                            int indeks = nomorSepeda - 1;
                            Sepeda sepedaDipilih = tokoFIXFIX.getSepedaInt(indeks);

                            System.out.print("Masukkan jumlah sepeda yang ingin dibeli: ");
                            int jumlahSepedaDibeli = input.nextInt();
                            input.nextLine();

                            if (prosesPembelianOffline(sepedaDipilih, jumlahSepedaDibeli)) {
                                if (sepedaDipilih.getStok() == 0) {
                                    tokoFIXFIX.hapusSepeda(indeks);
                                    System.out.println("Stok habis, sepeda dihapus dari daftar");
                                }
                            } 

                        } else {
                            System.out.println("Nomor sepeda tidak valid.");
                        }
                    }
                    break;

                case 5: // Asosiasi
                    System.out.println("=== Sistem Pembelian (Asosiasi) ===");
                    System.out.print("Masukkan ID Pelanggan: ");
                    String idPelanggan = input.nextLine();

                    Pelanggan pembeli = tokoFIXFIX.getPelanggan(idPelanggan);

                    if (pembeli == null) {
                        System.out.println("Pelanggan dengan ID tersebut tidak terdaftar.");
                    } else if (tokoFIXFIX.getJumlahSepeda() == 0) {
                        System.out.println("Belum ada sepeda yang tersedia.");
                    } else {
                        System.out.println("Pilih nomor sepeda yang ingin dibeli (1 - " + tokoFIXFIX.getJumlahSepeda() + "): ");
                        int indexKoleksi = input.nextInt() - 1;
                        input.nextLine();
                        
                        if (indexKoleksi >= 0 && indexKoleksi < tokoFIXFIX.getJumlahSepeda()) {
                            Sepeda itemBeli = tokoFIXFIX.getSepedaInt(indexKoleksi);
                            
                            System.out.print("Masukkan jumlah yang dibeli: ");
                            int jumlahBeli = input.nextInt();
                            input.nextLine();
                            
                            System.out.print("Masukkan Alamat Pengiriman (Kosongkan jika beli offline): ");
                            String alamat = input.nextLine();
                            
                            // Eksekusi relasi Association
                            boolean sukses = transaksi.prosesBeli(pembeli, itemBeli, jumlahBeli, alamat);
                            
                            if (sukses) {
                                String jenisBeli = (alamat == null || alamat.trim().isEmpty()) ? "Offline" : "Online (" + alamat + ")";
                                catatLogTransaksi("[ASOSIASI - " + jenisBeli + "] Pelanggan: " + pembeli.getNama()
                                        + " (" + pembeli.getIdPelanggan() + ") | Sepeda: " + itemBeli.getNama()
                                        + " | Jumlah: " + jumlahBeli + " unit");

                                if (itemBeli.getStok() == 0) {
                                    tokoFIXFIX.hapusSepeda(indexKoleksi);
                                    System.out.println("Stok habis, item telah dihapus dari etalase toko.");
                                }
                            }
                        } else {
                            System.out.println("Nomor sepeda tidak valid!");
                        }
                    }
                    break;

                case 6:
                    System.out.println("\n=== Manajemen Data Pelanggan ===");
                    System.out.println("1. Tambah Data Pelanggan");
                    System.out.println("2. Cari berdasarkan ID Pelanggan");
                    System.out.println("3. Tampilkan Semua Data Pelanggan");

                    System.out.print("Pilih menu (1-3): ");
                    int pilihanPelanggan = input.nextInt();
                    input.nextLine();

                    if (pilihanPelanggan == 1) {
                        System.out.print("Masukkan ID Pelanggan (Sebagai Key): ");
                        String id = input.nextLine();
                        System.out.print("Masukkan Nama Pelanggan (Sebagai Value): ");
                        String namaPelanggan = input.nextLine();

                        tokoFIXFIX.tambahPelanggan(new Pelanggan(id, namaPelanggan));
                        System.out.println("Data pelanggan berhasil ditambahkan.");
                    } else if (pilihanPelanggan == 2) {
                        System.out.print("Masukkan ID Pelanggan yang dicari: ");
                        String searchId = input.nextLine();
                        
                        tokoFIXFIX.cariPelanggan(searchId);
                    } else if (pilihanPelanggan == 3) {
                        tokoFIXFIX.lihatSemuaPelanggan();
                    } else {
                        System.out.println("Pilihan menu tidak valid.");
                    }
                    break;

                case 7:
                    bacaLogTransaksi();
                    break;

                case 8:
                    simpanDataKeFile();
                    running = false;

                    System.out.println("=== Terimakasih Sudah Menggunakan Sistem Toko Sepeda FIXFIX ===");
                    break;

            }

        }

        input.close();
    }

}