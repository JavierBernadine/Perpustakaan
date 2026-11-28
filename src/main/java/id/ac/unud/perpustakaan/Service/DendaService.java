package id.ac.unud.perpustakaan.Service;
 
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;
import id.ac.unud.perpustakaan.Model.Denda;
import id.ac.unud.perpustakaan.Model.StatusDenda;
import id.ac.unud.perpustakaan.Repository.DendaRepository;
 
@Service
public class DendaService {
 
    private final DendaRepository dendaRepository;
 
    public DendaService(DendaRepository dendaRepository) {
        this.dendaRepository = dendaRepository;
    }
 
    public List<Denda> semua() {
        return dendaRepository.findAllByOrderByStatusAscIdDesc();
    }
 
    public List<Denda> milik(Long anggotaId) {
        return dendaRepository.findByPeminjamanAnggotaIdOrderByStatusAscIdDesc(anggotaId);
    }
 
    /** Mencatat pembayaran denda yang dilakukan langsung di perpustakaan (KF-11.2). */
    @Transactional
    public void bayar(Long id) {
        Denda denda = dendaRepository.findById(id)
                .orElseThrow(() -> new BisnisException("Data denda tidak ditemukan."));
        if (denda.getStatus() == StatusDenda.LUNAS) {
            throw new BisnisException("Denda ini sudah berstatus lunas.");
        }
        denda.setStatus(StatusDenda.LUNAS);
        denda.setTanggalBayar(LocalDate.now());
    }
}
