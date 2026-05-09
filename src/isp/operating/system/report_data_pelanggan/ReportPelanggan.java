package isp.operating.system.report_data_pelanggan;

public class ReportPelanggan {
    private int no;
    private String namaPelanggan;
    private String status;
    private String paketInternet;
    private String tglPemasangan;

    public ReportPelanggan() {}

    public ReportPelanggan(int no, String namaPelanggan, String status, String paketInternet, String tglPemasangan) {
        this.no = no;
        this.namaPelanggan = namaPelanggan;
        this.status = status;
        this.paketInternet = paketInternet;
        this.tglPemasangan = tglPemasangan;
    }

    public int getNo() { return no; }
    public void setNo(int no) { this.no = no; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaketInternet() { return paketInternet; }
    public void setPaketInternet(String paketInternet) { this.paketInternet = paketInternet; }
    public String getTglPemasangan() { return tglPemasangan; }
    public void setTglPemasangan(String tglPemasangan) { this.tglPemasangan = tglPemasangan; }
}
