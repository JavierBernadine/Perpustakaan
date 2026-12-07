package id.ac.unud.perpustakaan.Controller;
 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Buku;
import id.ac.unud.perpustakaan.Service.BukuService;
import id.ac.unud.perpustakaan.Service.PenyimpananGambarService;
import jakarta.validation.Valid;
 
@Controller
@RequestMapping("/admin/buku")
public class AdminBukuController {
 
    private final BukuService bukuService;
    private final PenyimpananGambarService gambarService;
 
    public AdminBukuController(BukuService bukuService, PenyimpananGambarService gambarService) {
        this.bukuService = bukuService;
        this.gambarService = gambarService;
    }

    /** "sampul" hanya boleh diisi lewat unggahan berkas, bukan lewat parameter teks buatan sendiri. */
    @InitBinder("buku")
    public void batasiBinding(WebDataBinder binder) {
        binder.setDisallowedFields("id", "sampul");
    }
 
    @GetMapping
    public String daftar(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("daftarBuku", bukuService.cari(q, ""));
        model.addAttribute("q", q);
        return "admin/buku/daftar";
    }
 
    @GetMapping("/baru")
    public String formBaru(Model model) {
        Buku buku = new Buku();
        buku.setStok(1);
        model.addAttribute("buku", buku);
        model.addAttribute("judulHalaman", "Tambah Buku");
        return "admin/buku/form";
    }
 
    @PostMapping("/baru")
    public String simpanBaru(@Valid @ModelAttribute("buku") Buku buku, BindingResult hasil,
                             @RequestParam(value = "berkasSampul", required = false) MultipartFile berkasSampul,
                             Model model, RedirectAttributes ra) {
        buku.setId(null);
        buku.setSampul(null);
        model.addAttribute("judulHalaman", "Tambah Buku");
        if (hasil.hasErrors()) {
            return "admin/buku/form";
        }

        String sampulBaru;
        try {
            sampulBaru = gambarService.simpan(berkasSampul);
        } catch (BisnisException e) {
            hasil.rejectValue("sampul", "gambar", e.getMessage());
            return "admin/buku/form";
        }
        buku.setSampul(sampulBaru);

        try {
            bukuService.simpan(buku);
        } catch (BisnisException e) {
            gambarService.hapus(sampulBaru); // jangan tinggalkan berkas yatim
            buku.setSampul(null);
            hasil.rejectValue("kodeBuku", "duplikat", e.getMessage());
            return "admin/buku/form";
        }
        ra.addFlashAttribute("sukses", "Data buku berhasil ditambahkan.");
        return "redirect:/admin/buku";
    }
 
    @GetMapping("/{id}/ubah")
    public String formUbah(@PathVariable Long id, Model model) {
        model.addAttribute("buku", bukuService.ambil(id));
        model.addAttribute("judulHalaman", "Ubah Buku");
        return "admin/buku/form";
    }
 
    @PostMapping("/{id}/ubah")
    public String simpanUbah(@PathVariable Long id, @Valid @ModelAttribute("buku") Buku buku,
                             BindingResult hasil,
                             @RequestParam(value = "berkasSampul", required = false) MultipartFile berkasSampul,
                             Model model, RedirectAttributes ra) {
        // Form tidak lagi mengirim "sampul", jadi nilai lama harus diambil dari database
        // agar sampul yang sudah ada tidak terhapus saat admin hanya mengubah data lain.
        String sampulLama = bukuService.ambil(id).getSampul();
        buku.setId(id);
        buku.setSampul(sampulLama);
        model.addAttribute("judulHalaman", "Ubah Buku");
        if (hasil.hasErrors()) {
            return "admin/buku/form";
        }

        String sampulBaru;
        try {
            sampulBaru = gambarService.simpan(berkasSampul);
        } catch (BisnisException e) {
            hasil.rejectValue("sampul", "gambar", e.getMessage());
            return "admin/buku/form";
        }
        if (sampulBaru != null) {
            buku.setSampul(sampulBaru);
        }

        try {
            bukuService.simpan(buku);
        } catch (BisnisException e) {
            gambarService.hapus(sampulBaru);
            buku.setSampul(sampulLama);
            hasil.rejectValue("kodeBuku", "duplikat", e.getMessage());
            return "admin/buku/form";
        }
        if (sampulBaru != null) {
            gambarService.hapus(sampulLama); // sampul lama diganti, hapus berkasnya
        }
        ra.addFlashAttribute("sukses", "Data buku berhasil diperbarui.");
        return "redirect:/admin/buku";
    }
 
    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable Long id, RedirectAttributes ra) {
        try {
            String sampul = bukuService.ambil(id).getSampul();
            bukuService.hapus(id);
            gambarService.hapus(sampul);
            ra.addFlashAttribute("sukses", "Data buku berhasil dihapus.");
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:/admin/buku";
    }
}
