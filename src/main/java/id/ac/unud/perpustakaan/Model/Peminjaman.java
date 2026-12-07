package id.ac.unud.perpustakaan.Model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "peminjaman")
public class Peminjaman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pengguna_id", nullable = false)
    private Pengguna anggota;

    @ManyToOne(optional = false)
    @JoinColumn(name = "buku_id", nullable = false)
    private Buku buku;

    @Column(name = "tanggal_pengajuan", nullable = false)
    private LocalDate tanggalPengajuan;

    @Column(name = "tanggal_pinjam")
    private LocalDate tanggalPinjam;

    @Column(name = "tanggal_jatuh_tempo")
    private LocalDate tanggalJatuhTempo;

    @Column(name = "tanggal_kembali")
    private LocalDate tanggalKembali;

    @Column(name = "jumlah_perpanjangan")
    private Integer jumlahPerpanjangan = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusPeminjaman status = StatusPeminjaman.DIAJUKAN;

    public boolean isTerlambat() {
        return status == StatusPeminjaman.DIPINJAM
                && tanggalJatuhTempo != null
                && LocalDate.now().isAfter(tanggalJatuhTempo);
    }

        // ===== Dipakai kartu "Aktivitas Terbaru" di dashboard mahasiswa =====

    public String getJudulAktivitas() {
        if (status == StatusPeminjaman.DIAJUKAN) {
            return "Pengajuan dikirim";
        } else if (status == StatusPeminjaman.DIPINJAM) {
            return "Peminjaman berhasil";
        } else if (status == StatusPeminjaman.DIKEMBALIKAN) {
            return "Buku dikembalikan";
        } else if (status == StatusPeminjaman.DITOLAK) {
            return "Pengajuan ditolak";
        } else {
            return "Pengajuan disetujui";
        }
    }

    public String getKeteranganAktivitas() {
        String judul = buku.getJudul();
        if (status == StatusPeminjaman.DIAJUKAN) {
            return judul + " • Menunggu persetujuan";
        } else if (status == StatusPeminjaman.DIPINJAM) {
            return judul + " telah dipinjam";
        } else if (status == StatusPeminjaman.DIKEMBALIKAN) {
            if (tanggalKembali != null && tanggalJatuhTempo != null
                    && tanggalKembali.isAfter(tanggalJatuhTempo)) {
                return judul + " • Terlambat";
            } else {
                return judul + " • Tepat waktu";
            }
        } else if (status == StatusPeminjaman.DITOLAK) {
            return judul + " tidak disetujui";
        } else {
            return judul;
        }
    }

    public String getWarnaAktivitas() {
        if (status == StatusPeminjaman.DIAJUKAN) {
            return "biru";
        } else if (status == StatusPeminjaman.DIKEMBALIKAN) {
            return "ungu";
        } else if (status == StatusPeminjaman.DITOLAK) {
            return "merah";
        } else {
            return "hijau";
        }
    }

    public LocalDate getTanggalAktivitas() {
        if (status == StatusPeminjaman.DIKEMBALIKAN && tanggalKembali != null) {
            return tanggalKembali;
        } else if (status == StatusPeminjaman.DIPINJAM && tanggalPinjam != null) {
            return tanggalPinjam;
        } else {
            return tanggalPengajuan;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Pengguna getAnggota() { return anggota; }
    public void setAnggota(Pengguna anggota) { this.anggota = anggota; }

    public Buku getBuku() { return buku; }
    public void setBuku(Buku buku) { this.buku = buku; }

    public LocalDate getTanggalPengajuan() { return tanggalPengajuan; }
    public void setTanggalPengajuan(LocalDate tanggalPengajuan) { this.tanggalPengajuan = tanggalPengajuan; }

    public LocalDate getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(LocalDate tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }

    public LocalDate getTanggalJatuhTempo() { return tanggalJatuhTempo; }
    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) { this.tanggalJatuhTempo = tanggalJatuhTempo; }

    public LocalDate getTanggalKembali() { return tanggalKembali; }
    public void setTanggalKembali(LocalDate tanggalKembali) { this.tanggalKembali = tanggalKembali; }

    public StatusPeminjaman getStatus() { return status; }
    public void setStatus(StatusPeminjaman status) { this.status = status; }

    public int getJumlahPerpanjangan() { return jumlahPerpanjangan == null ? 0 : jumlahPerpanjangan; }
    public void setJumlahPerpanjangan(int j) { this.jumlahPerpanjangan = j; }
}