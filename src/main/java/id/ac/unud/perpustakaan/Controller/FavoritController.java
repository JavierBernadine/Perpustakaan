package id.ac.unud.perpustakaan.Controller;
 
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Service.FavoritService;
 
@Controller
@RequestMapping("/mahasiswa/favorit")
public class FavoritController {
 
    private final FavoritService favoritService;
 
    public FavoritController(FavoritService favoritService) {
        this.favoritService = favoritService;
    }
 
    @GetMapping
    public String daftar(Model model, Principal principal) {
        model.addAttribute("daftarFavorit", favoritService.daftar(principal.getName()));
        return "mahasiswa/favorit";
    }
 
    @PostMapping("/{bukuId}/tambah")
    public String tambah(@PathVariable Long bukuId, @RequestParam(required = false) String kembali,
                         Principal principal, RedirectAttributes ra) {
        try {
            favoritService.tambah(principal.getName(), bukuId);
            ra.addFlashAttribute("sukses", "Buku berhasil ditambahkan ke favorit.");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:" + tujuanAman(kembali);
    }
 
    @PostMapping("/{bukuId}/hapus")
    public String hapus(@PathVariable Long bukuId, @RequestParam(required = false) String kembali,
                        Principal principal, RedirectAttributes ra) {
        try {
            favoritService.hapus(principal.getName(), bukuId);
            ra.addFlashAttribute("sukses", "Buku berhasil dihapus dari favorit.");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:" + tujuanAman(kembali);
    }
 
    /** Hanya menerima path internal sederhana agar tidak menjadi celah open redirect. */
    private String tujuanAman(String kembali) {
        if (kembali != null && kembali.matches("^/[A-Za-z0-9/_-]*$")) {
            return kembali;
        }
        return "/mahasiswa/favorit";
    }
}
