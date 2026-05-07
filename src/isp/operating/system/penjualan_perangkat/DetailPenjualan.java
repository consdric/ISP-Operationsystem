package isp.operating.system.penjualan_perangkat;

public class DetailPenjualan {
    private int id;
    private int idTransaksi;
    private int idBarang;
    private String namaBarang;
    private String jenis;
    private String merk;
    private int jumlah;
    private String hargaSatuan;
    private String subtotal;

    public DetailPenjualan() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    public int getIdBarang() { return idBarang; }
    public void setIdBarang(int idBarang) { this.idBarang = idBarang; }
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }
    public String getMerk() { return merk; }
    public void setMerk(String merk) { this.merk = merk; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public String getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(String hargaSatuan) { this.hargaSatuan = hargaSatuan; }
    public String getSubtotal() { return subtotal; }
    public void setSubtotal(String subtotal) { this.subtotal = subtotal; }
}
