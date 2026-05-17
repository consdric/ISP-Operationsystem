package isp.operating.system.report_instalasi;

public class ReportInstalasi {
    private int no;
    private String namaPaket;
    private int jumlahInstalasi;
    private long totalPendapatan;

    public ReportInstalasi() {}

    public ReportInstalasi(int no, String namaPaket, int jumlahInstalasi, long totalPendapatan) {
        this.no = no;
        this.namaPaket = namaPaket;
        this.jumlahInstalasi = jumlahInstalasi;
        this.totalPendapatan = totalPendapatan;
    }

    public int getNo() { return no; }
    public void setNo(int no) { this.no = no; }
    public String getNamaPaket() { return namaPaket; }
    public void setNamaPaket(String namaPaket) { this.namaPaket = namaPaket; }
    public int getJumlahInstalasi() { return jumlahInstalasi; }
    public void setJumlahInstalasi(int jumlahInstalasi) { this.jumlahInstalasi = jumlahInstalasi; }
    public long getTotalPendapatan() { return totalPendapatan; }
    public void setTotalPendapatan(long totalPendapatan) { this.totalPendapatan = totalPendapatan; }
}
