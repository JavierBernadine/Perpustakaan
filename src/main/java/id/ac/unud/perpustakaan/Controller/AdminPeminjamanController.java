package id.ac.unud.perpustakaan.Controller;
 
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Denda;
import id.ac.unud.perpustakaan.Service.BukuService;
import id.ac.unud.perpustakaan.Service.PeminjamanService;
import id.ac.unud.perpustakaan.Service.PenggunaService;
 
@Controller
@RequestMapping("/admin")
public class AdminPeminjamanController {
 
    private final PeminjamanService peminjamanService;
private final PenggunaService penggunaService;
private final BukuService bukuService;

public AdminPeminjamanController(PeminjamanService peminjamanService,
                                 PenggunaService penggunaService,
                                 BukuService bukuService) {
    this.peminjamanService = peminjamanService;
    this.penggunaService = penggunaService;
    this.bukuService = bukuService;
}

@GetMapping("/peminjaman")
public String sirkulasi(Model model) {
    model.addAttribute("daftarPengajuan", peminjamanService.daftarPengajuan());
    model.addAttribute("daftarDipinjam", peminjamanService.daftarDipinjam());
    model.addAttribute("hariIni", LocalDate.now());
    model.addAttribute("daftarAnggota", penggunaService.cariAnggota(""));
    model.addAttribute("daftarBuku", bukuService.cari("", ""));
    return "admin/peminjaman/daftar";
}

@PostMapping("/peminjaman/baru")
public String baru(@RequestParam String username,
                   @RequestParam Long bukuId,
                   @RequestParam(required = false)
                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jatuhTempo,
                   RedirectAttributes ra) {
    try {
        peminjamanService.catatLangsung(username, bukuId, jatuhTempo);
        ra.addFlashAttribute("sukses", "Peminjaman dicatat. Stok buku berkurang satu.");
    } catch (BisnisException e) {
        ra.addFlashAttribute("galat", e.getMessage());
    }
    return "redirect:/admin/peminjaman";
}
    @PostMapping("/peminjaman/{id}/setujui")
    public String setujui(@PathVariable Long id, RedirectAttributes ra) {
        try {
            peminjamanService.setujui(id);
            ra.addFlashAttribute("sukses", "Pengajuan disetujui. Stok buku berkurang satu.");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/admin/peminjaman";
    }
 
    @PostMapping("/peminjaman/{id}/tolak")
    public String tolak(@PathVariable Long id, RedirectAttributes ra) {
        try {
            peminjamanService.tolak(id);
            ra.addFlashAttribute("sukses", "Pengajuan ditolak.");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/admin/peminjaman";
    }

        @PostMapping("/peminjaman/{id}/kembalikan")
    public String kembalikan(@PathVariable Long id,
                             @RequestParam(required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggalKembali,
                             RedirectAttributes ra) {
        try {
            Denda denda = peminjamanService.kembalikan(id, tanggalKembali);
            if (denda == null) {
                ra.addFlashAttribute("sukses", "Pengembalian dicatat. Stok buku telah bertambah.");
            } else {
                String nominal = String.format("%,d", denda.getNominal()).replace(',', '.');
                ra.addFlashAttribute("sukses", "Pengembalian dicatat. Terlambat "
                        + denda.getHariTerlambat() + " hari, denda Rp" + nominal + " (belum lunas).");
            }
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/admin/peminjaman";
    }


}
