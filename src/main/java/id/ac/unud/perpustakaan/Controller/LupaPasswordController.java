package id.ac.unud.perpustakaan.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Service.PenggunaService;

@Controller
public class LupaPasswordController {

    private final PenggunaService penggunaService;

    public LupaPasswordController(PenggunaService penggunaService) {
        this.penggunaService = penggunaService;
    }

    @GetMapping("/lupa-password")
    public String form() {
        return "forgot-password";
    }

    @PostMapping("/lupa-password")
    public String proses(@RequestParam String username,
                         @RequestParam String noTelepon,
                         @RequestParam String passwordBaru,
                         @RequestParam String konfirmasi,
                         RedirectAttributes ra) {
        try {
            penggunaService.resetPassword(username, noTelepon, passwordBaru, konfirmasi);
            ra.addFlashAttribute("sukses", "Kata sandi berhasil diganti. Silakan login.");
            return "redirect:/login";
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
            return "redirect:/lupa-password";
        }
    }
}