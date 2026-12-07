package id.ac.unud.perpustakaan.Controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import id.ac.unud.perpustakaan.Model.Peminjaman;
import id.ac.unud.perpustakaan.Model.StatusPeminjaman;
import id.ac.unud.perpustakaan.Repository.PeminjamanRepository;

@Controller
public class LaporanController {

    private final PeminjamanRepository peminjamanRepository;

    public LaporanController(PeminjamanRepository peminjamanRepository) {
        this.peminjamanRepository = peminjamanRepository;
    }

    // Sudah otomatis hanya ADMIN karena /admin/** dilindungi SecurityConfig
    @GetMapping("/admin/laporan")
    public String laporan(@RequestParam(required = false) StatusPeminjaman status,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai,
                          Model model) {
        List<Peminjaman> data = peminjamanRepository.cari(null, status, dari, sampai);
        model.addAttribute("data", data);
        model.addAttribute("daftarStatus", StatusPeminjaman.values());
        model.addAttribute("status", status);
        model.addAttribute("dari", dari);
        model.addAttribute("sampai", sampai);
        model.addAttribute("hariIni", LocalDate.now());
        return "admin/laporan";
    }
}