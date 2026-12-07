package id.ac.unud.perpustakaan.Controller;
 
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import id.ac.unud.perpustakaan.Service.DashboardService;
 
@Controller
public class DashboardController {
 
    private final DashboardService dashboardService;
 
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }
 
    @GetMapping("/admin/dashboard")
    public String dashboardAdmin(Model model) {
        model.addAttribute("ringkasan", dashboardService.ringkasanAdmin());
        return "admin/dashboard";
    }
 
    @GetMapping("/mahasiswa/dashboard")
    public String dashboardMahasiswa(Model model, Principal principal) {
        model.addAttribute("ringkasan", dashboardService.ringkasanMahasiswa(principal.getName()));
        return "mahasiswa/dashboard";
    }
}
