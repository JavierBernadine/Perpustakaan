package id.ac.unud.perpustakaan.Service;
 
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import id.ac.unud.perpustakaan.Config.AturanPerpustakaan;
import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Buku;
import id.ac.unud.perpustakaan.Model.Denda;
import id.ac.unud.perpustakaan.Model.Peminjaman;
import id.ac.unud.perpustakaan.Model.Pengguna;
import id.ac.unud.perpustakaan.Model.Peran;
import id.ac.unud.perpustakaan.Model.StatusAnggota;
import id.ac.unud.perpustakaan.Model.StatusDenda;
import id.ac.unud.perpustakaan.Model.StatusPeminjaman;
import id.ac.unud.perpustakaan.Repository.BukuRepository;
import id.ac.unud.perpustakaan.Repository.DendaRepository;
import id.ac.unud.perpustakaan.Repository.PeminjamanRepository;
import id.ac.unud.perpustakaan.Repository.PenggunaRepository;
 
@Service
public class PeminjamanService {
 
    private static final List<StatusPeminjaman> STATUS_AKTIF =
            List.of(StatusPeminjaman.DIAJUKAN, StatusPeminjaman.DIPINJAM);
 
    private final PeminjamanRepository peminjamanRepository;
    private final PenggunaRepository penggunaRepository;
    private final BukuRepository bukuRepository;
    private final DendaRepository dendaRepository;
    private final AturanPerpustakaan aturan;
 
    public PeminjamanService(PeminjamanRepository peminjamanRepository,
                             PenggunaRepository penggunaRepository,
                             BukuRepository bukuRepository,
                             DendaRepository dendaRepository,
                             AturanPerpustakaan aturan) {
        this.peminjamanRepository = peminjamanRepository;
        this.penggunaRepository = penggunaRepository;
        this.bukuRepository = bukuRepository;
        this.dendaRepository = dendaRepository;
        this.aturan = aturan;
    }
 
    // ---------- Pengajuan oleh Mahasiswa (KF-09.1) ----------
 
    @Transactional
    public Peminjaman ajukan(String username, Long bukuId) {
        Pengguna anggota = penggunaRepository.findByUsername(username)
                .orElseThrow(() -> new BisnisException("Pengguna tidak ditemukan."));
        if (anggota.getPeran() != Peran.MAHASISWA || anggota.getStatus() != StatusAnggota.AKTIF) {
            throw new BisnisException("Akun Anda tidak dapat mengajukan peminjaman.");
        }
        Buku buku = bukuRepository.findById(bukuId)
                .orElseThrow(() -> new BisnisException("Buku tidak ditemukan."));
        if (buku.getStok() <= 0) {
            throw new BisnisException("Stok buku sedang habis.");
        }
        if (dendaRepository.existsByPeminjamanAnggotaIdAndStatus(anggota.getId(), StatusDenda.BELUM)) {
            throw new BisnisException("Anda masih memiliki denda yang belum lunas. "
                    + "Lunasi denda di perpustakaan terlebih dahulu.");
        }
        if (peminjamanRepository.countByAnggotaIdAndStatusIn(anggota.getId(), STATUS_AKTIF)
                >= aturan.getMaksPinjamanAktif()) {
            throw new BisnisException("Batas peminjaman aktif (" + aturan.getMaksPinjamanAktif()
                    + " buku) telah tercapai.");
        }
        if (peminjamanRepository.existsByAnggotaIdAndBukuIdAndStatusIn(anggota.getId(), bukuId, STATUS_AKTIF)) {
            throw new BisnisException("Anda sudah mengajukan atau meminjam buku ini.");
        }
 
        Peminjaman p = new Peminjaman();
        p.setAnggota(anggota);
        p.setBuku(buku);
        p.setTanggalPengajuan(LocalDate.now());
        p.setStatus(StatusPeminjaman.DIAJUKAN);
        return peminjamanRepository.save(p);
    }
 
    // ---------- Persetujuan oleh Admin (KF-09.2) ----------
 
    @Transactional
    public void setujui(Long id) {
        Peminjaman p = ambil(id);
        if (p.getStatus() != StatusPeminjaman.DIAJUKAN) {
            throw new BisnisException("Hanya pengajuan berstatus Diajukan yang dapat disetujui.");
        }
        if (dendaRepository.existsByPeminjamanAnggotaIdAndStatus(p.getAnggota().getId(), StatusDenda.BELUM)) {
            throw new BisnisException("Anggota masih memiliki denda yang belum lunas.");
        }
        Buku buku = bukuRepository.findByIdUntukUpdate(p.getBuku().getId())
                .orElseThrow(() -> new BisnisException("Buku tidak ditemukan."));
        if (buku.getStok() <= 0) {
            throw new BisnisException("Stok buku habis, pengajuan tidak dapat disetujui.");
        }
 
        LocalDate hariIni = LocalDate.now();
        buku.setStok(buku.getStok() - 1);
        p.setTanggalPinjam(hariIni);
        p.setTanggalJatuhTempo(hariIni.plusDays(aturan.getMasaPinjamHari()));
        p.setStatus(StatusPeminjaman.DIPINJAM);
    }
 
    @Transactional
    public void tolak(Long id) {
        Peminjaman p = ambil(id);
        if (p.getStatus() != StatusPeminjaman.DIAJUKAN) {
            throw new BisnisException("Hanya pengajuan berstatus Diajukan yang dapat ditolak.");
        }
        p.setStatus(StatusPeminjaman.DITOLAK);
    }
 

    // ---------- Pengembalian oleh Admin (KF-10, KF-11.1) ----------
 
    /** Mencatat pengembalian. Mengembalikan objek Denda bila terlambat, atau null bila tepat waktu. */
    @Transactional
    public Denda kembalikan(Long id, LocalDate tanggalKembali) {
        Peminjaman p = ambil(id);
        if (p.getStatus() != StatusPeminjaman.DIPINJAM) {
            throw new BisnisException(
                    "Pengembalian hanya dapat dicatat untuk peminjaman yang berstatus Dipinjam.");
        }
        if (tanggalKembali == null
                || tanggalKembali.isBefore(p.getTanggalPinjam())
                || tanggalKembali.isAfter(LocalDate.now())) {
            throw new BisnisException("Tanggal pengembalian tidak valid.");
        }
 
        Buku buku = bukuRepository.findByIdUntukUpdate(p.getBuku().getId())
                .orElseThrow(() -> new BisnisException("Buku tidak ditemukan."));
        buku.setStok(buku.getStok() + 1);
 
        p.setTanggalKembali(tanggalKembali);
        p.setStatus(StatusPeminjaman.DIKEMBALIKAN);
 
        int hari = aturan.hariTerlambat(p.getTanggalJatuhTempo(), tanggalKembali);
        if (hari > 0) {
            Denda denda = new Denda();
            denda.setPeminjaman(p);
            denda.setHariTerlambat(hari);
            denda.setNominal(aturan.hitungDenda(hari));
            denda.setStatus(StatusDenda.BELUM);
            return dendaRepository.save(denda);
        }
        return null;
    }

    @Transactional
    public void perpanjang(String username, Long id) {
    Peminjaman p = ambil(id);
    if (!p.getAnggota().getUsername().equals(username)) {
        throw new BisnisException("Peminjaman ini bukan milik Anda.");
    }
    if (p.getStatus() != StatusPeminjaman.DIPINJAM) {
        throw new BisnisException("Hanya buku yang sedang dipinjam yang dapat diperpanjang.");
    }
    if (p.isTerlambat()) {
        throw new BisnisException("Peminjaman sudah terlambat dan tidak dapat diperpanjang.");
    }
    if (p.getJumlahPerpanjangan() >= 1) {
        throw new BisnisException("Peminjaman hanya dapat diperpanjang 1 kali.");
    }
    if (dendaRepository.existsByPeminjamanAnggotaIdAndStatus(p.getAnggota().getId(), StatusDenda.BELUM)) {
        throw new BisnisException("Lunasi denda Anda terlebih dahulu.");
    }
    p.setTanggalJatuhTempo(p.getTanggalJatuhTempo().plusDays(aturan.getMasaPinjamHari()));
    p.setJumlahPerpanjangan(p.getJumlahPerpanjangan() + 1);
    }

        /** Admin mencatat peminjaman langsung (tanpa pengajuan), status langsung DIPINJAM. */
    @Transactional
    public Peminjaman catatLangsung(String username, Long bukuId, LocalDate jatuhTempo) {
        Pengguna anggota = penggunaRepository.findByUsername(username == null ? "" : username.trim())
                .orElseThrow(() -> new BisnisException("Anggota tidak ditemukan."));
        if (anggota.getPeran() != Peran.MAHASISWA || anggota.getStatus() != StatusAnggota.AKTIF) {
            throw new BisnisException("Akun anggota tidak aktif.");
        }
        if (dendaRepository.existsByPeminjamanAnggotaIdAndStatus(anggota.getId(), StatusDenda.BELUM)) {
            throw new BisnisException("Anggota masih memiliki denda yang belum lunas.");
        }
        if (peminjamanRepository.countByAnggotaIdAndStatusIn(anggota.getId(), STATUS_AKTIF)
                >= aturan.getMaksPinjamanAktif()) {
            throw new BisnisException("Batas peminjaman aktif (" + aturan.getMaksPinjamanAktif()
                    + " buku) telah tercapai.");
        }
        if (peminjamanRepository.existsByAnggotaIdAndBukuIdAndStatusIn(anggota.getId(), bukuId, STATUS_AKTIF)) {
            throw new BisnisException("Anggota sudah mengajukan atau meminjam buku ini.");
        }
        Buku buku = bukuRepository.findByIdUntukUpdate(bukuId)
                .orElseThrow(() -> new BisnisException("Buku tidak ditemukan."));
        if (buku.getStok() <= 0) {
            throw new BisnisException("Stok buku habis.");
        }
        LocalDate hariIni = LocalDate.now();
        if (jatuhTempo == null) {
            jatuhTempo = hariIni.plusDays(aturan.getMasaPinjamHari());
        }
        if (!jatuhTempo.isAfter(hariIni)) {
            throw new BisnisException("Tanggal jatuh tempo harus setelah hari ini.");
        }
        buku.setStok(buku.getStok() - 1);

        Peminjaman p = new Peminjaman();
        p.setAnggota(anggota);
        p.setBuku(buku);
        p.setTanggalPengajuan(hariIni);
        p.setTanggalPinjam(hariIni);
        p.setTanggalJatuhTempo(jatuhTempo);
        p.setStatus(StatusPeminjaman.DIPINJAM);
        return peminjamanRepository.save(p);
    }
    // ---------- Pencarian data ----------
 
    public Peminjaman ambil(Long id) {
        return peminjamanRepository.findById(id)
                .orElseThrow(() -> new BisnisException("Data peminjaman tidak ditemukan."));
    }
 
    public List<Peminjaman> daftarPengajuan() {
        return peminjamanRepository.findByStatusOrderByTanggalPengajuanAscIdAsc(StatusPeminjaman.DIAJUKAN);
    }
 
    public List<Peminjaman> daftarDipinjam() {
        return peminjamanRepository.findByStatusOrderByTanggalJatuhTempoAsc(StatusPeminjaman.DIPINJAM);
    }
 
    public List<Peminjaman> riwayat(Long anggotaId, StatusPeminjaman status, LocalDate dari, LocalDate sampai) {
        return peminjamanRepository.cari(anggotaId, status, dari, sampai);
    }
}
