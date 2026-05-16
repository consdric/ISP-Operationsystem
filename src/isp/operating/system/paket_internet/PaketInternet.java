package isp.operating.system.paket_internet;

public class PaketInternet {
    private int id;
    private String nama;
    private String kecepatan;
    private String harga;
    private String deskripsi;

    public PaketInternet() {}

    public PaketInternet(int id, String nama, String kecepatan, String harga, String deskripsi) {
        this.id = id;
        this.nama = nama;
        this.kecepatan = kecepatan;
        this.harga = harga;
        this.deskripsi = deskripsi;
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

    public String getBadgeText() {
        return getKecepatan() + " Mbps";
    }

    public String getHargaDisplay() {
        try {
            double nilai = Double.parseDouble(harga);
            return "Rp" + String.format("%,.0f", nilai).replace(",", ".");
        } catch (NumberFormatException e) {
            return harga;
        }
    }
}
