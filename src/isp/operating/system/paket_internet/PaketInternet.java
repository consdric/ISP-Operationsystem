package isp.operating.system.paket_internet;

public class PaketInternet {
    private int id;
    private String nama;
    private String kecepatan;
    private String harga;
    private String deskripsi;
    private String badge;

    public PaketInternet() {}

    public PaketInternet(int id, String nama, String kecepatan, String harga, String deskripsi, String badge) {
        this.id = id;
        this.nama = nama;
        this.kecepatan = kecepatan;
        this.harga = harga;
        this.deskripsi = deskripsi;
        this.badge = badge;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getKecepatan() { return kecepatan; }
    public void setKecepatan(String kecepatan) { this.kecepatan = kecepatan; }

    public String getHarga() { return harga; }
    public void setHarga(String harga) { this.harga = harga; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }
}
