package isp.operating.system.dashboard;

public class DashboardModel {
    private int pelangganAktif;
    private int totalTeknisi;
    private int gangguanOpen;
    private long pendapatanBulanIni;

    public int getPelangganAktif() { return pelangganAktif; }
    public void setPelangganAktif(int v) { this.pelangganAktif = v; }
    public int getTotalTeknisi() { return totalTeknisi; }
    public void setTotalTeknisi(int v) { this.totalTeknisi = v; }
    public int getGangguanOpen() { return gangguanOpen; }
    public void setGangguanOpen(int v) { this.gangguanOpen = v; }
    public long getPendapatanBulanIni() { return pendapatanBulanIni; }
    public void setPendapatanBulanIni(long v) { this.pendapatanBulanIni = v; }
}
