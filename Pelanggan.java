import java.io.Serializable;

public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idPelanggan;
    private String nama;
    private String email;
    private String noHp;

    public Pelanggan(String nama) {
        this("PLG-" + System.currentTimeMillis() % 10000, nama, "-", "-");
    }

    public Pelanggan(String idPelanggan, String nama) {
        this(idPelanggan, nama, "-", "-");
    }

    public Pelanggan(String idPelanggan, String nama, String email, String noHp) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
        this.email = email;
        this.noHp = noHp;
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getEmail() { return (email == null || email.isBlank()) ? "-" : email; }
    public String getNoHp() { return (noHp == null || noHp.isBlank()) ? "-" : noHp; }
}