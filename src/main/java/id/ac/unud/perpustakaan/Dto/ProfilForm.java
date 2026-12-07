package id.ac.unud.perpustakaan.Dto;
 
import id.ac.unud.perpustakaan.Model.Pengguna;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
 
public class ProfilForm {
 
    @NotBlank(message = "Nama lengkap wajib diisi")
    @Size(max = 100, message = "Nama maksimal 100 karakter")
    private String namaLengkap;
 
    @Pattern(regexp = "^[0-9+\\-\\s]{0,20}$",
             message = "Nomor telepon hanya boleh berisi angka, +, -, dan spasi (maks. 20 karakter)")
    private String noTelepon;
 
    @Size(max = 255, message = "Alamat maksimal 255 karakter")
    private String alamat;
 
    public static ProfilForm dari(Pengguna p) {
        ProfilForm f = new ProfilForm();
        f.namaLengkap = p.getNamaLengkap();
        f.noTelepon = p.getNoTelepon();
        f.alamat = p.getAlamat();
        return f;
    }
 
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
}
