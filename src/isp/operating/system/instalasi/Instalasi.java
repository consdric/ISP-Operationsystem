package isp.operating.system.instalasi;

public class Instalasi {
    private int id;
    private int idPelanggan;
    private String namaPelanggan;
    private int idPaket;
    private String namaPaket;
    private int idTeknisi;
    private String namaTeknisi;
    private String snModem;
    private String tanggalPemasangan;
    private String biayaPemasangan;
    private String keterangan;

    public Instalasi() {}

    public Instalasi(int id, int idPelanggan, String namaPelanggan, int idPaket, String namaPaket,
                     int idTeknisi, String namaTeknisi, String tanggalPemasangan,
                     String biayaPemasangan, String keterangan) {
        this.id = id;
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.idPaket = idPaket;
        this.namaPaket = namaPaket;
        this.idTeknisi = idTeknisi;
        this.namaTeknisi = namaTeknisi;
        this.tanggalPemasangan = tanggalPemasangan;
        this.biayaPemasangan = biayaPemasangan;
        this.keterangan = keterangan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public int getIdPaket() { return idPaket; }
    public void setIdPaket(int idPaket) { this.idPaket = idPaket; }
    public String getNamaPaket() { return namaPaket; }
    public void setNamaPaket(String namaPaket) { this.namaPaket = namaPaket; }
    public int getIdTeknisi() { return idTeknisi; }
    public void setIdTeknisi(int idTeknisi) { this.idTeknisi = idTeknisi; }
    public String getNamaTeknisi() { return namaTeknisi; }
    public void setNamaTeknisi(String namaTeknisi) { this.namaTeknisi = namaTeknisi; }
    public String getSnModem() { return snModem; }
    public void setSnModem(String snModem) { this.snModem = snModem; }
    public String getTanggalPemasangan() { return tanggalPemasangan; }
    public void setTanggalPemasangan(String tanggalPemasangan) { this.tanggalPemasangan = tanggalPemasangan; }
    public String getBiayaPemasangan() { return biayaPemasangan; }
    public void setBiayaPemasangan(String biayaPemasangan) { this.biayaPemasangan = biayaPemasangan; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}
