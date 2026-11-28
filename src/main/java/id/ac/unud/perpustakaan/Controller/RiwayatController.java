package id.ac.unud.perpustakaan.Controller;
 
import java.security.Principal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import id.ac.unud.perpustakaan.Model.StatusPeminjaman;
import id.ac.unud.perpustakaan.Service.PeminjamanService;
import id.ac.unud.perpustakaan.Service.PenggunaService;
 
@Controller
public class RiwayatController {
 
    private final PeminjamanService peminjamanService;
    private final PenggunaService penggunaService;
 
    public RiwayatController(PeminjamanService peminjamanService, PenggunaService penggunaService) {
        this.peminjamanService = peminjamanService;
        this.penggunaService = penggunaService;
    }
 
    /** Admin melihat riwayat seluruh anggota (KF-12.2). */
    @GetMapping("/admin/riwayat")
    public String riwayatAdmin(@RequestParam(required = false) StatusPeminjaman status,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai,
                               Model model) {
        isiModel(model, null, status, dari, sampai);
        return "riwayat";
    }
 
    /** Mahasiswa hanya melihat riwayat miliknya sendiri (KF-12.1). */
    @GetMapping("/mahasiswa/riwayat")
    public String riwayatMahasiswa(@RequestParam(required = false) StatusPeminjaman status,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai,
                                   Model model, Principal principal) {
        Long anggotaId = penggunaService.ambilByUsername(principal.getName()).getId();
        isiModel(model, anggotaId, status, dari, sampai);
        return "riwayat";
    }
 
    private void isiModel(Model model, Long anggotaId, StatusPeminjaman status,
                          LocalDate dari, LocalDate sampai) {
        model.addAttribute("riwayat", peminjamanService.riwayat(anggotaId, status, dari, sampai));
        model.addAttribute("daftarStatus", StatusPeminjaman.values());
        model.addAttribute("status", status);
        model.addAttribute("dari", dari);
        model.addAttribute("sampai", sampai);
    }
}
