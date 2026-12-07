package id.ac.unud.perpustakaan.Controller;
 
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Dto.PasswordForm;
import id.ac.unud.perpustakaan.Dto.ProfilForm;
import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Service.PenggunaService;
import id.ac.unud.perpustakaan.Service.PenyimpananGambarService;
import jakarta.validation.Valid;
 
@Controller
@RequestMapping("/profil")
public class ProfilController {
 
    private final PenggunaService penggunaService;
    private final PenyimpananGambarService gambarService;
 
    public ProfilController(PenggunaService penggunaService, PenyimpananGambarService gambarService) {
        this.penggunaService = penggunaService;
        this.gambarService = gambarService;
    }
 
    @GetMapping
    public String tampil(Model model, Principal principal) {
        model.addAttribute("profilForm", ProfilForm.dari(penggunaService.ambilByUsername(principal.getName())));
        model.addAttribute("passwordForm", new PasswordForm());
        return "profil";
    }
 
    @PostMapping
    public String simpanProfil(@Valid @ModelAttribute("profilForm") ProfilForm form, BindingResult hasil,
                               Model model, Principal principal, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            model.addAttribute("passwordForm", new PasswordForm());
            return "profil";
        }
        penggunaService.ubahProfil(principal.getName(), form);
        ra.addFlashAttribute("sukses", "Profil berhasil diperbarui.");
        return "redirect:/profil";
    }
 
    /** Mengunggah foto profil baru (JPG/PNG, maks. 2 MB). Foto lama otomatis dihapus. */
    @PostMapping("/foto")
    public String ubahFoto(@RequestParam(value = "foto", required = false) MultipartFile foto,
                           Principal principal, RedirectAttributes ra) {
        String urlBaru = null;
        try {
            urlBaru = gambarService.simpanProfil(foto);
            if (urlBaru == null) {
                throw new BisnisException("Pilih gambar terlebih dahulu.");
            }
            String urlLama = penggunaService.ubahFotoProfil(principal.getName(), urlBaru);
            gambarService.hapus(urlLama);
            ra.addFlashAttribute("sukses", "Foto profil berhasil diperbarui.");
        } catch (BisnisException e) {
            gambarService.hapus(urlBaru); // jangan tinggalkan berkas yatim bila gagal tersimpan
            ra.addFlashAttribute("galat", e.getMessage());
        } catch (RuntimeException e) {
            gambarService.hapus(urlBaru);
            throw e;
        }
        return "redirect:/profil";
    }

    /** Menghapus foto profil sehingga kembali memakai gambar bawaan. */
    @PostMapping("/foto/hapus")
    public String hapusFoto(Principal principal, RedirectAttributes ra) {
        String urlLama = penggunaService.ubahFotoProfil(principal.getName(), null);
        gambarService.hapus(urlLama);
        ra.addFlashAttribute("sukses", "Foto profil dihapus.");
        return "redirect:/profil";
    }

    @PostMapping("/password")
    public String ubahPassword(@Valid @ModelAttribute("passwordForm") PasswordForm form, BindingResult hasil,
                               Model model, Principal principal, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            model.addAttribute("profilForm", ProfilForm.dari(penggunaService.ambilByUsername(principal.getName())));
            return "profil";
        }
        try {
            penggunaService.ubahPassword(principal.getName(), form);
            ra.addFlashAttribute("sukses", "Password berhasil diubah.");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/profil";
    }
}
