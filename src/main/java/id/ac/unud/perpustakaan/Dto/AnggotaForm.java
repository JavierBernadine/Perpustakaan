package id.ac.unud.perpustakaan.Dto;
 
import id.ac.unud.perpustakaan.Model.Pengguna;
import id.ac.unud.perpustakaan.Model.StatusAnggota;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
 
public class AnggotaForm {
 
    private Long id;
 
    @NotBlank(message = "NIM wajib diisi")
    @Pattern(regexp = "\\d{5,20}", message = "NIM harus berupa angka (5-20 digit)")
    private String nim;
 
    @NotBlank(message = "Nama lengkap wajib diisi")
    @Size(max = 100, message = "Nama maksimal 100 karakter")
    private String namaLengkap;
 
    @NotBlank(message = "Program studi wajib diisi")
    @Size(max = 100, message = "Program studi maksimal 100 karakter")
    private String programStudi;
 
    @NotNull(message = "Angkatan wajib diisi")
    @Min(value = 2000, message = "Angkatan tidak valid")
    @Max(value = 2100, message = "Angkatan tidak valid")
    private Integer angkatan;
 
    @Pattern(regexp = "^[0-9+\\-\\s]{0,20}$",
             message = "Nomor telepon hanya boleh berisi angka, +, -, dan spasi (maks. 20 karakter)")
    private String noTelepon;
 
    @Size(max = 255, message = "Alamat maksimal 255 karakter")
    private String alamat;
 
    @NotNull(message = "Status keanggotaan wajib dipilih")
    private StatusAnggota status = StatusAnggota.AKTIF;
 
    /** Wajib saat menambah anggota; opsional saat mengubah (kosong = password tidak diubah). */
    private String password;
 
    public static AnggotaForm dari(Pengguna p) {
        AnggotaForm f = new AnggotaForm();
        f.id = p.getId();
        f.nim = p.getUsername();
        f.namaLengkap = p.getNamaLengkap();
        f.programStudi = p.getProgramStudi();
        f.angkatan = p.getAngkatan();
        f.noTelepon = p.getNoTelepon();
        f.alamat = p.getAlamat();
        f.status = p.getStatus();
        return f;
    }
 
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public String getProgramStudi() { return programStudi; }
    public void setProgramStudi(String programStudi) { this.programStudi = programStudi; }
    public Integer getAngkatan() { return angkatan; }
    public void setAngkatan(Integer angkatan) { this.angkatan = angkatan; }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public StatusAnggota getStatus() { return status; }
    public void setStatus(StatusAnggota status) { this.status = status; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
