package id.ac.unud.perpustakaan.Controller;
 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Dto.AnggotaForm;
import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.StatusAnggota;
import id.ac.unud.perpustakaan.Service.PenggunaService;
import id.ac.unud.perpustakaan.Service.PenyimpananGambarService;
import jakarta.validation.Valid;
 
@Controller
@RequestMapping("/admin/anggota")
public class AdminAnggotaController {
 
    private final PenggunaService penggunaService;
    private final PenyimpananGambarService gambarService;
 
    public AdminAnggotaController(PenggunaService penggunaService, PenyimpananGambarService gambarService) {
        this.penggunaService = penggunaService;
        this.gambarService = gambarService;
    }
 
    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("daftarAnggota", penggunaService.cariAnggota(q));
        model.addAttribute("q", q);
        return "admin/anggota/daftar";
    }
 
    @GetMapping("/baru")
    public String formBaru(Model model) {
        model.addAttribute("form", new AnggotaForm());
        siapkanForm(model, "Tambah Anggota");
        return "admin/anggota/form";
    }
 
    @PostMapping("/baru")
    public String simpanBaru(@Valid @ModelAttribute("form") AnggotaForm form, BindingResult hasil,
                             Model model, RedirectAttributes ra) {
        form.setId(null);
        validasiPassword(form, hasil, true);
        siapkanForm(model, "Tambah Anggota");
        if (hasil.hasErrors()) {
            return "admin/anggota/form";
        }
        try {
            penggunaService.tambah(form);
        } catch (BisnisException e) {
            hasil.rejectValue("nim", "duplikat", e.getMessage());
            return "admin/anggota/form";
        }
        ra.addFlashAttribute("sukses", "Anggota baru berhasil ditambahkan.");
        return "redirect:/admin/anggota";
    }
 
    @GetMapping("/{id}/ubah")
    public String formUbah(@PathVariable Long id, Model model) {
        model.addAttribute("form", AnggotaForm.dari(penggunaService.ambilAnggota(id)));
        siapkanForm(model, "Ubah Anggota");
        return "admin/anggota/form";
    }
 
    @PostMapping("/{id}/ubah")
    public String simpanUbah(@PathVariable Long id, @Valid @ModelAttribute("form") AnggotaForm form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setId(id);
        validasiPassword(form, hasil, false);
        siapkanForm(model, "Ubah Anggota");
        if (hasil.hasErrors()) {
            return "admin/anggota/form";
        }
        penggunaService.ubah(id, form);
        ra.addFlashAttribute("sukses", "Data anggota berhasil diperbarui.");
        return "redirect:/admin/anggota";
    }
 
    @PostMapping("/{id}/status")
    public String ubahStatus(@PathVariable Long id, RedirectAttributes ra) {
        try {
            StatusAnggota baru = penggunaService.ubahStatus(id);
            ra.addFlashAttribute("sukses", "Status anggota sekarang: " + baru.getLabel() + ".");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/admin/anggota";
    }
 
    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable Long id, RedirectAttributes ra) {
        try {
            String foto = penggunaService.ambilAnggota(id).getFotoProfil();
            penggunaService.hapus(id);
            gambarService.hapus(foto);
            ra.addFlashAttribute("sukses", "Data anggota berhasil dihapus.");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/admin/anggota";
    }
 
    private void siapkanForm(Model model, String judulHalaman) {
        model.addAttribute("judulHalaman", judulHalaman);
        model.addAttribute("daftarStatus", StatusAnggota.values());
    }
 
    private void validasiPassword(AnggotaForm form, BindingResult hasil, boolean wajib) {
        String pw = form.getPassword();
        boolean kosong = (pw == null || pw.isBlank());
        if (kosong && wajib) {
            hasil.rejectValue("password", "wajib", "Password awal wajib diisi.");
        } else if (!kosong && (pw.length() < 8 || pw.length() > 72)) {
            hasil.rejectValue("password", "panjang", "Password minimal 8 dan maksimal 72 karakter.");
        }
    }
}
