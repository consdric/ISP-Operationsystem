package isp.operating.system.data_inventory_perangkat;

public class InventoryPerangkat {
    private int id;
    private String nama;
    private String jenis;
    private String merk;
    private int stock;
    private String harga;

    public InventoryPerangkat() {}

    public InventoryPerangkat(int id, String nama, String jenis, String merk, int stock, String harga) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.merk = merk;
        this.stock = stock;
        this.harga = harga;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }
    public String getMerk() { return merk; }
    public void setMerk(String merk) { this.merk = merk; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getHarga() { return harga; }
    public void setHarga(String harga) { this.harga = harga; }
}
