package id.ac.unud.perpustakaan.Service;
 
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Buku;
import id.ac.unud.perpustakaan.Model.StatusPeminjaman;
import id.ac.unud.perpustakaan.Repository.BukuRepository;
import id.ac.unud.perpustakaan.Repository.FavoritRepository;
import id.ac.unud.perpustakaan.Repository.PeminjamanRepository;
 
@Service
public class BukuService {
 
    private static final List<StatusPeminjaman> STATUS_AKTIF =
            List.of(StatusPeminjaman.DIAJUKAN, StatusPeminjaman.DIPINJAM);
 
    private final BukuRepository bukuRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final FavoritRepository favoritRepository;
 
    public BukuService(BukuRepository bukuRepository,
                       PeminjamanRepository peminjamanRepository,
                       FavoritRepository favoritRepository) {
        this.bukuRepository = bukuRepository;
        this.peminjamanRepository = peminjamanRepository;
        this.favoritRepository = favoritRepository;
    }
 
    public List<Buku> cari(String q, String kategori) {
        String kataKunci = (q == null) ? "" : q.trim();
        String filterKategori = (kategori == null) ? "" : kategori.trim();
        return bukuRepository.cari(kataKunci, filterKategori);
    }
 
    public List<String> daftarKategori() {
        return bukuRepository.daftarKategori();
    }
 
    public Buku ambil(Long id) {
        return bukuRepository.findById(id)
                .orElseThrow(() -> new BisnisException("Buku tidak ditemukan."));
    }
 
    @Transactional
    public Buku simpan(Buku buku) {
        buku.setKodeBuku(buku.getKodeBuku().trim().toUpperCase());
        boolean kembar = (buku.getId() == null)
                ? bukuRepository.existsByKodeBuku(buku.getKodeBuku())
                : bukuRepository.existsByKodeBukuAndIdNot(buku.getKodeBuku(), buku.getId());
        if (kembar) {
            throw new BisnisException("Kode buku sudah digunakan.");
        }
        return bukuRepository.save(buku);
    }
 
    @Transactional
    public void hapus(Long id) {
        Buku buku = ambil(id);
        if (peminjamanRepository.existsByBukuIdAndStatusIn(id, STATUS_AKTIF)) {
            throw new BisnisException("Buku sedang diajukan atau dipinjam sehingga tidak dapat dihapus.");
        }
        if (peminjamanRepository.existsByBukuId(id)) {
            throw new BisnisException("Buku memiliki riwayat peminjaman sehingga tidak dapat dihapus. "
                    + "Ubah stoknya menjadi 0 bila buku tidak lagi dipakai.");
        }
        favoritRepository.deleteByBukuId(id);
        bukuRepository.delete(buku);
    }
}
