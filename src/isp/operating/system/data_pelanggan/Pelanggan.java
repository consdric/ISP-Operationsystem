package isp.operating.system.data_pelanggan;

public class Pelanggan {
    private int id;
    private String nama;
    private String email;
    private String noTelepon;
    private String alamat;
    private String status;

    public Pelanggan() {}

    public Pelanggan(int id, String nama, String email, String noTelepon, String alamat, String status) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.noTelepon = noTelepon;
        this.alamat = alamat;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
