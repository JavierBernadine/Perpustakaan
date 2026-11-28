package id.ac.unud.perpustakaan.Controller;
 
import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import id.ac.unud.perpustakaan.Service.BukuService;
import id.ac.unud.perpustakaan.Service.FavoritService;
import id.ac.unud.perpustakaan.Util.Keamanan;
 
@Controller
@RequestMapping("/katalog")
public class KatalogController {
 
    private final BukuService bukuService;
    private final FavoritService favoritService;
 
    public KatalogController(BukuService bukuService, FavoritService favoritService) {
        this.bukuService = bukuService;
        this.favoritService = favoritService;
    }
 
    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String q,
                         @RequestParam(defaultValue = "") String kategori,
                         Model model, Authentication authentication) {
        model.addAttribute("daftarBuku", bukuService.cari(q, kategori));
        model.addAttribute("daftarKategori", bukuService.daftarKategori());
        model.addAttribute("q", q);
        model.addAttribute("kategori", kategori);
        model.addAttribute("favoritIds", idFavorit(authentication));
        return "katalog/daftar";
    }
 
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, Authentication authentication) {
        model.addAttribute("buku", bukuService.ambil(id));
        model.addAttribute("favoritIds", idFavorit(authentication));
        return "katalog/detail";
    }
 
    private Set<Long> idFavorit(Authentication authentication) {
        return Keamanan.isMahasiswa(authentication)
                ? favoritService.idBuku(authentication.getName())
                : Set.of();
    }
}
