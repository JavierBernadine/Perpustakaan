package id.ac.unud.perpustakaan.Service;
 
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Buku;
import id.ac.unud.perpustakaan.Model.Favorit;
import id.ac.unud.perpustakaan.Model.Pengguna;
import id.ac.unud.perpustakaan.Repository.BukuRepository;
import id.ac.unud.perpustakaan.Repository.FavoritRepository;
import id.ac.unud.perpustakaan.Repository.PenggunaRepository;
 
@Service
public class FavoritService {
 
    private final FavoritRepository favoritRepository;
    private final PenggunaRepository penggunaRepository;
    private final BukuRepository bukuRepository;
 
    public FavoritService(FavoritRepository favoritRepository,
                          PenggunaRepository penggunaRepository,
                          BukuRepository bukuRepository) {
        this.favoritRepository = favoritRepository;
        this.penggunaRepository = penggunaRepository;
        this.bukuRepository = bukuRepository;
    }
 
    public List<Favorit> daftar(String username) {
        return favoritRepository.findByAnggotaIdOrderByIdDesc(ambilPengguna(username).getId());
    }
 
    public Set<Long> idBuku(String username) {
        return favoritRepository.idBukuFavorit(ambilPengguna(username).getId());
    }
 
    @Transactional
    public void tambah(String username, Long bukuId) {
        Pengguna anggota = ambilPengguna(username);
        Buku buku = bukuRepository.findById(bukuId)
                .orElseThrow(() -> new BisnisException("Buku tidak ditemukan."));
        if (favoritRepository.existsByAnggotaIdAndBukuId(anggota.getId(), bukuId)) {
            throw new BisnisException("Buku sudah ada di daftar favorit Anda.");
        }
        Favorit f = new Favorit();
        f.setAnggota(anggota);
        f.setBuku(buku);
        favoritRepository.save(f);
    }
 
    @Transactional
    public void hapus(String username, Long bukuId) {
        Pengguna anggota = ambilPengguna(username);
        Favorit f = favoritRepository.findByAnggotaIdAndBukuId(anggota.getId(), bukuId)
                .orElseThrow(() -> new BisnisException("Buku tidak ada di daftar favorit Anda."));
        favoritRepository.delete(f);
    }
 
    private Pengguna ambilPengguna(String username) {
        return penggunaRepository.findByUsername(username)
                .orElseThrow(() -> new BisnisException("Pengguna tidak ditemukan."));
    }
}
