import java.io.Serializable;

public class ruangPameran implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaRuangan;
    private int kapasitas;

    public ruangPameran(String namaRuangan, int kapasitas) {
        this.namaRuangan = namaRuangan;
        this.kapasitas = kapasitas;
    }

    public void bukaRuagan() {
        System.out.println("Ruangan " + namaRuangan + " dibuka dengan kapasitas " + kapasitas + " sepeda.");
    }

}
