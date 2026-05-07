package isp.operating.system.penjualan_perangkat;

import java.util.ArrayList;
import java.util.List;

public class PenjualanPerangkat {
    private int id;
    private int idPelanggan;
    private String namaPelanggan;
    private String tanggalTransaksi;
    private String totalBayar;
    private List<DetailPenjualan> details = new ArrayList<>();

    public PenjualanPerangkat() {}

    public PenjualanPerangkat(int id, int idPelanggan, String namaPelanggan, String tanggalTransaksi, String totalBayar) {
        this.id = id;
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.tanggalTransaksi = tanggalTransaksi;
        this.totalBayar = totalBayar;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public String getTanggalTransaksi() { return tanggalTransaksi; }
    public void setTanggalTransaksi(String tanggalTransaksi) { this.tanggalTransaksi = tanggalTransaksi; }
    public String getTotalBayar() { return totalBayar; }
    public void setTotalBayar(String totalBayar) { this.totalBayar = totalBayar; }
    public List<DetailPenjualan> getDetails() { return details; }
    public void setDetails(List<DetailPenjualan> details) { this.details = details; }
}
