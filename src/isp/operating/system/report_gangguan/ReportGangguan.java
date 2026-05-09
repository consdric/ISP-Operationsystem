package isp.operating.system.report_gangguan;

public class ReportGangguan {
    private int no;
    private String namaTeknisi;
    private int totalLaporan;
    private int selesai;
    private int pending;

    public ReportGangguan() {}

    public ReportGangguan(int no, String namaTeknisi, int totalLaporan, int selesai, int pending) {
        this.no = no;
        this.namaTeknisi = namaTeknisi;
        this.totalLaporan = totalLaporan;
        this.selesai = selesai;
        this.pending = pending;
    }

    public int getNo() { return no; }
    public void setNo(int no) { this.no = no; }
    public String getNamaTeknisi() { return namaTeknisi; }
    public void setNamaTeknisi(String namaTeknisi) { this.namaTeknisi = namaTeknisi; }
    public int getTotalLaporan() { return totalLaporan; }
    public void setTotalLaporan(int totalLaporan) { this.totalLaporan = totalLaporan; }
    public int getSelesai() { return selesai; }
    public void setSelesai(int selesai) { this.selesai = selesai; }
    public int getPending() { return pending; }
    public void setPending(int pending) { this.pending = pending; }
}
