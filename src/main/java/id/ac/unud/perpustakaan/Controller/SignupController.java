package id.ac.unud.perpustakaan.Controller;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Service.PenggunaService;

@Controller
@RequestMapping("/signup")
public class SignupController {

    private final PenggunaService penggunaService;

    public SignupController(PenggunaService penggunaService) {
        this.penggunaService = penggunaService;
    }

    // Tidak ada lagi pilihan peran: /signup langsung diarahkan ke form mahasiswa.
    @GetMapping
    public String pilihPeran() { return "redirect:/signup/mahasiswa"; }

    @GetMapping("/mahasiswa")
    public String formMahasiswa() { return "signup-mahasiswa"; }

    @PostMapping("/mahasiswa")
    public String daftarMahasiswa(@RequestParam Map<String, String> data,
                                  @RequestParam(required = false) Integer angkatan,
                                  Model model, RedirectAttributes ra) {
        try {
            penggunaService.daftarMahasiswa(data.get("nim"), data.get("namaLengkap"),
                    data.get("password"), data.get("programStudi"), angkatan, data.get("noTelepon"));
            ra.addFlashAttribute("sukses", "Pendaftaran berhasil. Silakan login dengan NIM Anda.");
            return "redirect:/login";
        } catch (BisnisException e) {
            model.addAttribute("galat", e.getMessage());
            model.addAttribute("f", data);
            return "signup-mahasiswa";
        }
    }
}