package id.ac.unud.perpustakaan.Controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Buku;
import id.ac.unud.perpustakaan.Service.BukuService;
import id.ac.unud.perpustakaan.Service.PeminjamanService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/mahasiswa/keranjang")
public class KeranjangController {

    private static final String KUNCI = "keranjangBukuIds";

    private final BukuService bukuService;
    private final PeminjamanService peminjamanService;

    public KeranjangController(BukuService bukuService, PeminjamanService peminjamanService) {
        this.bukuService = bukuService;
        this.peminjamanService = peminjamanService;
    }

    @SuppressWarnings("unchecked")
    private Set<Long> isi(HttpSession session) {
        Set<Long> ids = (Set<Long>) session.getAttribute(KUNCI);
        if (ids == null) {
            ids = new LinkedHashSet<>();
            session.setAttribute(KUNCI, ids);
        }
        return ids;
    }

    @GetMapping
    public String daftar(Model model, HttpSession session) {
        List<Buku> daftar = new ArrayList<>();
        for (Long id : new ArrayList<>(isi(session))) {
            try {
                daftar.add(bukuService.ambil(id));
            } catch (BisnisException e) {
                isi(session).remove(id); // buku sudah dihapus admin
            }
        }
        model.addAttribute("keranjang", daftar);
        return "mahasiswa/keranjang";
    }

    @PostMapping("/{bukuId}/tambah")
    public String tambah(@PathVariable Long bukuId, @RequestParam(required = false) String kembali,
                         HttpSession session, RedirectAttributes ra) {
        try {
            Buku b = bukuService.ambil(bukuId);
            if (isi(session).add(bukuId)) {
                ra.addFlashAttribute("sukses", "\"" + b.getJudul() + "\" ditambahkan ke keranjang.");
            } else {
                ra.addFlashAttribute("galat", "Buku sudah ada di keranjang.");
            }
        } catch (BisnisException e) {
            ra.addFlashAttribute("galat", e.getMessage());
        }
        return "redirect:" + tujuanAman(kembali);
    }

    @PostMapping("/{bukuId}/keluarkan")
    public String keluarkan(@PathVariable Long bukuId, HttpSession session, RedirectAttributes ra) {
        isi(session).remove(bukuId);
        ra.addFlashAttribute("sukses", "Buku dikeluarkan dari keranjang.");
        return "redirect:/mahasiswa/keranjang";
    }

    @PostMapping("/ajukan")
    public String ajukan(Principal principal, HttpSession session, RedirectAttributes ra) {
        Set<Long> ids = isi(session);
        if (ids.isEmpty()) {
            ra.addFlashAttribute("galat", "Keranjang masih kosong.");
            return "redirect:/mahasiswa/keranjang";
        }
        int berhasil = 0;
        List<String> gagal = new ArrayList<>();
        for (Long id : new ArrayList<>(ids)) {
            String judul = "Buku #" + id;
            try {
                judul = bukuService.ambil(id).getJudul();
                peminjamanService.ajukan(principal.getName(), id);
                ids.remove(id);
                berhasil++;
            } catch (BisnisException e) {
                gagal.add(judul + ": " + e.getMessage());
            }
        }
        if (berhasil > 0) {
            ra.addFlashAttribute("sukses", berhasil + " pengajuan terkirim. Tunggu persetujuan Admin.");
        }
        if (!gagal.isEmpty()) {
            ra.addFlashAttribute("galat", "Tidak berhasil diajukan, " + String.join("; ", gagal));
        }
        return berhasil > 0 ? "redirect:/mahasiswa/riwayat" : "redirect:/mahasiswa/keranjang";
    }

    private String tujuanAman(String kembali) {
        if (kembali != null && kembali.matches("^/[A-Za-z0-9/_-]*$")) {
            return kembali;
        }
        return "/mahasiswa/keranjang";
    }
}