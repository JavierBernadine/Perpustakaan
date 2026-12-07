package id.ac.unud.perpustakaan.Controller;
 
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Service.PeminjamanService;
 
@Controller
@RequestMapping("/mahasiswa/peminjaman")
public class MahasiswaPeminjamanController {
 
    private final PeminjamanService peminjamanService;
 
    public MahasiswaPeminjamanController(PeminjamanService peminjamanService) {
        this.peminjamanService = peminjamanService;
    }
 
    @PostMapping("/ajukan")
    public String ajukan(@RequestParam Long bukuId, Principal principal, RedirectAttributes ra) {
        try {
            peminjamanService.ajukan(principal.getName(), bukuId);
            ra.addFlashAttribute("sukses",
                    "Pengajuan terkirim. Tunggu persetujuan Admin, lalu ambil buku di perpustakaan.");
            return "redirect:/mahasiswa/riwayat";
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
            return "redirect:/katalog/" + bukuId;
        }
    }
    @PostMapping("/{id}/perpanjang")
    public String perpanjang(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
    try {
        peminjamanService.perpanjang(principal.getName(), id);
        ra.addFlashAttribute("sukses", "Peminjaman berhasil diperpanjang.");
    } catch (BisnisException e) {
        ra.addFlashAttribute("galat", e.getMessage());
    }
    return "redirect:/mahasiswa/dashboard";
    }
}
