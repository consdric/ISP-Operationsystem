package isp.operating.system.report_inventory_perangkat;

public class ReportInventory {
    private int no;
    private String namaBarang;
    private String jenis;
    private String merk;
    private int sisaStok;
    private int totalTerjual;
    private String estimasiNilaiAset;

    public ReportInventory() {}

    public ReportInventory(int no, String namaBarang, String jenis, String merk, int sisaStok, int totalTerjual, String estimasiNilaiAset) {
        this.no = no;
        this.namaBarang = namaBarang;
        this.jenis = jenis;
        this.merk = merk;
        this.sisaStok = sisaStok;
        this.totalTerjual = totalTerjual;
        this.estimasiNilaiAset = estimasiNilaiAset;
    }

    public int getNo() { return no; }
    public void setNo(int no) { this.no = no; }
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }
    public String getMerk() { return merk; }
    public void setMerk(String merk) { this.merk = merk; }
    public int getSisaStok() { return sisaStok; }
    public void setSisaStok(int sisaStok) { this.sisaStok = sisaStok; }
    public int getTotalTerjual() { return totalTerjual; }
    public void setTotalTerjual(int totalTerjual) { this.totalTerjual = totalTerjual; }
    public String getEstimasiNilaiAset() { return estimasiNilaiAset; }
    public void setEstimasiNilaiAset(String estimasiNilaiAset) { this.estimasiNilaiAset = estimasiNilaiAset; }
}
