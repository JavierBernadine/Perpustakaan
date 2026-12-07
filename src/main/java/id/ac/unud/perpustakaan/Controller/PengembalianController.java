package id.ac.unud.perpustakaan.Controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import id.ac.unud.perpustakaan.Service.DashboardService;

@Controller
public class PengembalianController {

    private final DashboardService dashboardService;

    public PengembalianController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/mahasiswa/pengembalian")
    public String pengembalian(Model model, Principal principal) {
        model.addAttribute("daftarPinjaman",
                dashboardService.ringkasanMahasiswa(principal.getName()).aktif());
        return "mahasiswa/pengembalian";
    }
}