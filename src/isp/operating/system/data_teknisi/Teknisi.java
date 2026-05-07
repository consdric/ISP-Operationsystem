package isp.operating.system.data_teknisi;

public class Teknisi {
    private int id;
    private String nama, nomorTelepon, alamat, email;

    public Teknisi() {}
    public Teknisi(int id, String nama, String nomorTelepon, String alamat, String email) {
        this.id = id; this.nama = nama; this.nomorTelepon = nomorTelepon;
        this.alamat = alamat; this.email = email;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getNomorTelepon() { return nomorTelepon; }
    public void setNomorTelepon(String nomorTelepon) { this.nomorTelepon = nomorTelepon; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
