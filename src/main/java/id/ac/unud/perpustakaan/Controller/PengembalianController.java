package id.ac.unud.perpustakaan.Controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import id.ac.unud.perpustakaan.Model.StatusPeminjaman;
import id.ac.unud.perpustakaan.Service.PeminjamanService;
import id.ac.unud.perpustakaan.Service.PenggunaService;

@Controller
public class PengembalianController {

    private final PeminjamanService peminjamanService;
    private final PenggunaService penggunaService;

    public PengembalianController(PeminjamanService peminjamanService, PenggunaService penggunaService) {
        this.peminjamanService = peminjamanService;
        this.penggunaService = penggunaService;
    }

    @GetMapping("/mahasiswa/pengembalian")
    public String pengembalian(Model model, Principal principal) {
        Long id = penggunaService.ambilByUsername(principal.getName()).getId();
        model.addAttribute("harusKembali",
                peminjamanService.riwayat(id, StatusPeminjaman.DIPINJAM, null, null));
        model.addAttribute("sudahKembali",
                peminjamanService.riwayat(id, StatusPeminjaman.DIKEMBALIKAN, null, null));
        return "mahasiswa/pengembalian";
    }
}