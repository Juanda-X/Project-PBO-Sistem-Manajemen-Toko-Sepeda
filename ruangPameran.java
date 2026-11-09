public class ruangPameran {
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
