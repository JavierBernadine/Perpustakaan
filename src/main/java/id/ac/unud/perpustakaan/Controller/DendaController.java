package id.ac.unud.perpustakaan.Controller;
 
import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Service.DendaService;
import id.ac.unud.perpustakaan.Service.PenggunaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
 
import java.security.Principal;
 
@Controller
public class DendaController {
 
    private final DendaService dendaService;
    private final PenggunaService penggunaService;
 
    public DendaController(DendaService dendaService, PenggunaService penggunaService) {
        this.dendaService = dendaService;
        this.penggunaService = penggunaService;
    }
 
    @GetMapping("/admin/denda")
    public String daftarAdmin(Model model) {
        model.addAttribute("daftarDenda", dendaService.semua());
        return "denda";
    }
 
    @PostMapping("/admin/denda/{id}/bayar")
    public String bayar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            dendaService.bayar(id);
            ra.addFlashAttribute("sukses", "Pembayaran denda dicatat. Status denda kini Lunas.");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/admin/denda";
    }
 
    @GetMapping("/mahasiswa/denda")
    public String daftarMilik(Model model, Principal principal) {
        Long anggotaId = penggunaService.ambilByUsername(principal.getName()).getId();
        model.addAttribute("daftarDenda", dendaService.milik(anggotaId));
        return "denda";
    }
}

