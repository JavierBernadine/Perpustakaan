package id.ac.unud.perpustakaan.Service;
 
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Buku;
import id.ac.unud.perpustakaan.Model.Peminjaman;
import id.ac.unud.perpustakaan.Model.Pengguna;
import id.ac.unud.perpustakaan.Model.Peran;
import id.ac.unud.perpustakaan.Model.StatusDenda;
import id.ac.unud.perpustakaan.Model.StatusPeminjaman;
import id.ac.unud.perpustakaan.Repository.BukuRepository;
import id.ac.unud.perpustakaan.Repository.DendaRepository;
import id.ac.unud.perpustakaan.Repository.PeminjamanRepository;
import id.ac.unud.perpustakaan.Repository.PenggunaRepository;
 
@Service
public class DashboardService {
 
    public record RingkasanAdmin(long jumlahBuku, long jumlahAnggota, long peminjamanAktif,
                                 long dendaBelumLunas, long nominalDendaBelumLunas,
                                 List<Peminjaman> terbaru, List<Peminjaman> terlambat) {
    }
 
    public record RingkasanMahasiswa(List<Peminjaman> aktif, Peminjaman terdekat,
                                     long pengajuanMenunggu, long totalDenda,
                                     List<Buku> rekomendasi, List<Peminjaman> aktivitas) {
    }
 
    private final BukuRepository bukuRepository;
    private final PenggunaRepository penggunaRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final DendaRepository dendaRepository;
 
    public DashboardService(BukuRepository bukuRepository,
                            PenggunaRepository penggunaRepository,
                            PeminjamanRepository peminjamanRepository,
                            DendaRepository dendaRepository) {
        this.bukuRepository = bukuRepository;
        this.penggunaRepository = penggunaRepository;
        this.peminjamanRepository = peminjamanRepository;
        this.dendaRepository = dendaRepository;
    }
 
    public RingkasanAdmin ringkasanAdmin() {
        return new RingkasanAdmin(
                bukuRepository.count(),
                penggunaRepository.countByPeran(Peran.MAHASISWA),
                peminjamanRepository.countByStatus(StatusPeminjaman.DIPINJAM),
                dendaRepository.countByStatus(StatusDenda.BELUM),
                dendaRepository.totalNominal(StatusDenda.BELUM),
                peminjamanRepository.findTop5ByOrderByTanggalPengajuanDescIdDesc(),
                peminjamanRepository.findByStatusAndTanggalJatuhTempoBeforeOrderByTanggalJatuhTempoAsc(
                        StatusPeminjaman.DIPINJAM, LocalDate.now()));
    }
 
    public RingkasanMahasiswa ringkasanMahasiswa(String username) {
        Pengguna p = penggunaRepository.findByUsername(username)
                .orElseThrow(() -> new BisnisException("Pengguna tidak ditemukan."));
        List<Peminjaman> aktif = peminjamanRepository
                .findByAnggotaIdAndStatusOrderByTanggalJatuhTempoAsc(p.getId(), StatusPeminjaman.DIPINJAM);
        long menunggu = peminjamanRepository
                .countByAnggotaIdAndStatusIn(p.getId(), List.of(StatusPeminjaman.DIAJUKAN));
        long totalDenda = dendaRepository.totalNominalByAnggota(p.getId(), StatusDenda.BELUM);
        List<Buku> rekomendasi = bukuRepository.findTop5ByStokGreaterThanOrderByJudulAsc(0);
        List<Peminjaman> aktivitas = peminjamanRepository
                .findTop5ByAnggotaIdOrderByTanggalPengajuanDescIdDesc(p.getId());
        return new RingkasanMahasiswa(aktif, aktif.isEmpty() ? null : aktif.get(0),
                menunggu, totalDenda, rekomendasi, aktivitas);
    }
}

