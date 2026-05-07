package isp.operating.system.gangguan;

public class Gangguan {
    private int id;
    private int idPelanggan;
    private String namaPelanggan;
    private int idTeknisi;
    private String namaTeknisi;
    private String tanggalLaporan;
    private String keterangan;
    private String statusGangguan;

    public Gangguan() {}

    public Gangguan(int id, int idPelanggan, String namaPelanggan, int idTeknisi, String namaTeknisi, String tanggalLaporan, String keterangan, String statusGangguan) {
        this.id = id;
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.idTeknisi = idTeknisi;
        this.namaTeknisi = namaTeknisi;
        this.tanggalLaporan = tanggalLaporan;
        this.keterangan = keterangan;
        this.statusGangguan = statusGangguan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public int getIdTeknisi() { return idTeknisi; }
    public void setIdTeknisi(int idTeknisi) { this.idTeknisi = idTeknisi; }
    public String getNamaTeknisi() { return namaTeknisi; }
    public void setNamaTeknisi(String namaTeknisi) { this.namaTeknisi = namaTeknisi; }
    public String getTanggalLaporan() { return tanggalLaporan; }
    public void setTanggalLaporan(String tanggalLaporan) { this.tanggalLaporan = tanggalLaporan; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
    public String getStatusGangguan() { return statusGangguan; }
    public void setStatusGangguan(String statusGangguan) { this.statusGangguan = statusGangguan; }
}
