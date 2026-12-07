package id.ac.unud.perpustakaan.Service;
 
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import id.ac.unud.perpustakaan.Dto.AnggotaForm;
import id.ac.unud.perpustakaan.Dto.PasswordForm;
import id.ac.unud.perpustakaan.Dto.ProfilForm;
import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Pengguna;
import id.ac.unud.perpustakaan.Model.Peran;
import id.ac.unud.perpustakaan.Model.StatusAnggota;
import id.ac.unud.perpustakaan.Model.StatusDenda;
import id.ac.unud.perpustakaan.Model.StatusPeminjaman;
import id.ac.unud.perpustakaan.Repository.DendaRepository;
import id.ac.unud.perpustakaan.Repository.FavoritRepository;
import id.ac.unud.perpustakaan.Repository.PeminjamanRepository;
import id.ac.unud.perpustakaan.Repository.PenggunaRepository;
 
@Service
public class PenggunaService {
 
    private static final List<StatusPeminjaman> STATUS_AKTIF =
            List.of(StatusPeminjaman.DIAJUKAN, StatusPeminjaman.DIPINJAM);
 
    private final PenggunaRepository penggunaRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final DendaRepository dendaRepository;
    private final FavoritRepository favoritRepository;
    private final PasswordEncoder passwordEncoder;
 
    public PenggunaService(PenggunaRepository penggunaRepository,
                           PeminjamanRepository peminjamanRepository,
                           DendaRepository dendaRepository,
                           FavoritRepository favoritRepository,
                           PasswordEncoder passwordEncoder) {
        this.penggunaRepository = penggunaRepository;
        this.peminjamanRepository = peminjamanRepository;
        this.dendaRepository = dendaRepository;
        this.favoritRepository = favoritRepository;
        this.passwordEncoder = passwordEncoder;
    }
 
    // ---------- Data anggota (Admin) ----------
 
    public List<Pengguna> cariAnggota(String q) {
        return penggunaRepository.cariAnggota(Peran.MAHASISWA, q == null ? "" : q.trim());
    }
 
    public Pengguna ambilAnggota(Long id) {
        Pengguna p = penggunaRepository.findById(id)
                .orElseThrow(() -> new BisnisException("Anggota tidak ditemukan."));
        if (p.getPeran() != Peran.MAHASISWA) {
            throw new BisnisException("Anggota tidak ditemukan.");
        }
        return p;
    }
 
    public Pengguna ambilByUsername(String username) {
        return penggunaRepository.findByUsername(username)
                .orElseThrow(() -> new BisnisException("Pengguna tidak ditemukan."));
    }
 
    @Transactional
    public void tambah(AnggotaForm form) {
        String nim = form.getNim().trim();
        if (penggunaRepository.existsByUsername(nim)) {
            throw new BisnisException("NIM sudah terdaftar.");
        }
        Pengguna p = new Pengguna();
        p.setUsername(nim);
        p.setPeran(Peran.MAHASISWA);
        p.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        isiData(p, form);
        penggunaRepository.save(p);
    }
 
    @Transactional
    public void ubah(Long id, AnggotaForm form) {
        Pengguna p = ambilAnggota(id);
        isiData(p, form);
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            p.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        }
        penggunaRepository.save(p);
    }
 
    @Transactional
    public StatusAnggota ubahStatus(Long id) {
        Pengguna p = ambilAnggota(id);
        p.setStatus(p.getStatus() == StatusAnggota.AKTIF ? StatusAnggota.NONAKTIF : StatusAnggota.AKTIF);
        return penggunaRepository.save(p).getStatus();
    }
 
    @Transactional
    public void hapus(Long id) {
        Pengguna p = ambilAnggota(id);
        if (peminjamanRepository.countByAnggotaIdAndStatusIn(id, STATUS_AKTIF) > 0) {
            throw new BisnisException("Anggota masih memiliki peminjaman aktif sehingga tidak dapat dihapus.");
        }
        if (dendaRepository.existsByPeminjamanAnggotaIdAndStatus(id, StatusDenda.BELUM)) {
            throw new BisnisException("Anggota masih memiliki denda yang belum lunas sehingga tidak dapat dihapus.");
        }
        if (peminjamanRepository.existsByAnggotaId(id)) {
            throw new BisnisException("Anggota memiliki riwayat peminjaman sehingga tidak dapat dihapus. "
                    + "Gunakan fitur Nonaktifkan.");
        }
        favoritRepository.deleteByAnggotaId(id);
        penggunaRepository.delete(p);
    }
 
    private void isiData(Pengguna p, AnggotaForm f) {
        p.setNamaLengkap(f.getNamaLengkap().trim());
        p.setProgramStudi(f.getProgramStudi().trim());
        p.setAngkatan(f.getAngkatan());
        p.setNoTelepon(f.getNoTelepon());
        p.setAlamat(f.getAlamat());
        p.setStatus(f.getStatus());
    }
 
    // ---------- Profil (Admin & Mahasiswa) ----------
 
    @Transactional
    public void ubahProfil(String username, ProfilForm form) {
        Pengguna p = ambilByUsername(username);
        p.setNamaLengkap(form.getNamaLengkap().trim());
        p.setNoTelepon(form.getNoTelepon());
        p.setAlamat(form.getAlamat());
        penggunaRepository.save(p);
    }
 
    /** Menyimpan URL foto profil baru. Mengembalikan URL lama agar berkasnya dapat dihapus setelah commit. */
    @Transactional
    public String ubahFotoProfil(String username, String urlBaru) {
        Pengguna p = ambilByUsername(username);
        String lama = p.getFotoProfil();
        p.setFotoProfil(urlBaru);
        penggunaRepository.save(p);
        return lama;
    }

    @Transactional
    public void ubahPassword(String username, PasswordForm form) {
        Pengguna p = ambilByUsername(username);
        if (!passwordEncoder.matches(form.getPasswordLama(), p.getPasswordHash())) {
            throw new BisnisException("Password lama tidak sesuai.");
        }
        if (!form.getPasswordBaru().equals(form.getKonfirmasi())) {
            throw new BisnisException("Konfirmasi password tidak sama dengan password baru.");
        }
        p.setPasswordHash(passwordEncoder.encode(form.getPasswordBaru()));
        penggunaRepository.save(p);
    }

        @Transactional
    public void resetPassword(String username, String noTelepon, String passwordBaru, String konfirmasi) {
        String galatUmum = "Username atau nomor telepon tidak cocok dengan data kami.";
        if (username == null || noTelepon == null || username.isBlank() || noTelepon.isBlank()) {
            throw new BisnisException(galatUmum);
        }
        Pengguna p = penggunaRepository.findByUsername(username.trim()).orElse(null);
        // hanya anggota (mahasiswa); admin menghubungi pengelola sistem
        if (p == null || p.getPeran() != Peran.MAHASISWA || p.getNoTelepon() == null
                || !p.getNoTelepon().replaceAll("\\D", "").equals(noTelepon.replaceAll("\\D", ""))) {
            throw new BisnisException(galatUmum);
        }
        if (passwordBaru == null || passwordBaru.length() < 8 || passwordBaru.length() > 72) {
            throw new BisnisException("Password baru minimal 8 dan maksimal 72 karakter.");
        }
        if (!passwordBaru.equals(konfirmasi)) {
            throw new BisnisException("Konfirmasi password tidak sama dengan password baru.");
        }
        p.setPasswordHash(passwordEncoder.encode(passwordBaru));
        penggunaRepository.save(p);
    }

        @Transactional
    public void daftarMahasiswa(String nim, String nama, String password,
                                String prodi, Integer angkatan, String telp) {
        nim = nim == null ? "" : nim.trim();
        if (!nim.matches("\\d{5,20}")) {
            throw new BisnisException("NIM harus berupa angka (5-20 digit).");
        }
        if (prodi == null || prodi.isBlank()) {
            throw new BisnisException("Program studi wajib diisi.");
        }
        if (angkatan == null || angkatan < 2000 || angkatan > 2100) {
            throw new BisnisException("Angkatan tidak valid.");
        }
        if (nama == null || nama.isBlank() || nama.length() > 100) {
            throw new BisnisException("Nama lengkap wajib diisi (maks. 100 karakter).");
        }
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw new BisnisException("Password minimal 8 dan maksimal 72 karakter.");
        }
        if (telp != null && !telp.matches("^[0-9+\\-\\s]{0,20}$")) {
            throw new BisnisException("Nomor telepon hanya boleh angka, +, -, dan spasi (maks. 20 karakter).");
        }
        if (penggunaRepository.existsByUsername(nim)) {
            throw new BisnisException("NIM sudah terdaftar.");
        }
        Pengguna p = new Pengguna();
        p.setUsername(nim);
        p.setPeran(Peran.MAHASISWA);
        p.setPasswordHash(passwordEncoder.encode(password));
        p.setNamaLengkap(nama.trim());
        p.setNoTelepon(telp == null || telp.isBlank() ? null : telp.trim());
        p.setProgramStudi(prodi.trim());
        p.setAngkatan(angkatan);
        p.setStatus(StatusAnggota.AKTIF);
        penggunaRepository.save(p);
    }
}
