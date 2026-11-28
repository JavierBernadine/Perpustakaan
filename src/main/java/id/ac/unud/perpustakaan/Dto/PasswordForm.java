package id.ac.unud.perpustakaan.Dto;
 
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
 
public class PasswordForm {
 
    @NotBlank(message = "Password lama wajib diisi")
    private String passwordLama;
 
    @NotBlank(message = "Password baru wajib diisi")
    @Size(min = 8, max = 72, message = "Password baru minimal 8 dan maksimal 72 karakter")
    private String passwordBaru;
 
    @NotBlank(message = "Konfirmasi password wajib diisi")
    private String konfirmasi;
 
    public String getPasswordLama() { return passwordLama; }
    public void setPasswordLama(String passwordLama) { this.passwordLama = passwordLama; }
    public String getPasswordBaru() { return passwordBaru; }
    public void setPasswordBaru(String passwordBaru) { this.passwordBaru = passwordBaru; }
    public String getKonfirmasi() { return konfirmasi; }
    public void setKonfirmasi(String konfirmasi) { this.konfirmasi = konfirmasi; }
}
