package id.ac.unud.perpustakaan.Controller;
 
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Dto.PasswordForm;
import id.ac.unud.perpustakaan.Dto.ProfilForm;
import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Service.PenggunaService;
import jakarta.validation.Valid;
 
@Controller
@RequestMapping("/profil")
public class ProfilController {
 
    private final PenggunaService penggunaService;
 
    public ProfilController(PenggunaService penggunaService) {
        this.penggunaService = penggunaService;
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
