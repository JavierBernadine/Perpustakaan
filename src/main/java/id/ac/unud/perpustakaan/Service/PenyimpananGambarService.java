package id.ac.unud.perpustakaan.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import id.ac.unud.perpustakaan.Exceptions.BisnisException;

/**
 * Menyimpan dan menghapus gambar di folder upload (di luar classpath/static):
 * sampul buku di /uploads/sampul/ dan foto profil pengguna di /uploads/profil/.
 */
@Service
public class PenyimpananGambarService {

    /** Awalan URL publik; harus berada di bawah resource handler /uploads/** di WebConfig. */
    public static final String PREFIX_URL = "/uploads/sampul/";
    public static final String PREFIX_URL_PROFIL = "/uploads/profil/";
    public static final long MAKS_BYTE = 2L * 1024 * 1024;

    private final Path folderSampul;
    private final Path folderProfil;

    public PenyimpananGambarService(@Value("${app.upload-dir:uploads}") String dirUpload) {
        this.folderSampul = siapkanFolder(Paths.get(dirUpload, "sampul"));
        this.folderProfil = siapkanFolder(Paths.get(dirUpload, "profil"));
    }

    private static Path siapkanFolder(Path folder) {
        Path mutlak = folder.toAbsolutePath().normalize();
        try {
            Files.createDirectories(mutlak);
        } catch (IOException e) {
            throw new IllegalStateException("Folder upload tidak dapat dibuat: " + mutlak, e);
        }
        return mutlak;
    }

    /**
     * Menyimpan gambar sampul buku dan mengembalikan URL-nya.
     * Mengembalikan null bila tidak ada berkas yang diunggah (sampul bersifat opsional).
     */
    public String simpan(MultipartFile berkas) {
        return simpanKe(folderSampul, PREFIX_URL, berkas);
    }

    /** Menyimpan foto profil dan mengembalikan URL-nya (null bila tidak ada berkas). */
    public String simpanProfil(MultipartFile berkas) {
        return simpanKe(folderProfil, PREFIX_URL_PROFIL, berkas);
    }

    private String simpanKe(Path folder, String prefix, MultipartFile berkas) {
        if (berkas == null || berkas.isEmpty()) {
            return null;
        }
        if (berkas.getSize() > MAKS_BYTE) {
            throw new BisnisException("Ukuran gambar maksimal 2 MB.");
        }
        try {
            // Jenis berkas ditentukan dari isi berkas (magic bytes), bukan dari nama/Content-Type kiriman klien.
            String ekstensi = deteksiEkstensi(berkas);
            if (ekstensi == null) {
                throw new BisnisException("Format gambar harus JPG atau PNG.");
            }
            String namaBerkas = UUID.randomUUID() + "." + ekstensi;
            Path tujuan = folder.resolve(namaBerkas).normalize();
            if (!tujuan.startsWith(folder)) {
                throw new BisnisException("Nama berkas tidak valid.");
            }
            try (InputStream in = berkas.getInputStream()) {
                Files.copy(in, tujuan);
            }
            return prefix + namaBerkas;
        } catch (IOException e) {
            throw new BisnisException("Gambar gagal disimpan. Silakan coba lagi.");
        }
    }

    /**
     * Menghapus berkas hasil unggahan (sampul atau foto profil).
     * Hanya menyentuh berkas di /uploads/sampul/ dan /uploads/profil/, tidak pernah /img/ bawaan.
     */
    public void hapus(String url) {
        if (url == null) {
            return;
        }
        if (url.startsWith(PREFIX_URL)) {
            hapusDi(folderSampul, url.substring(PREFIX_URL.length()));
        } else if (url.startsWith(PREFIX_URL_PROFIL)) {
            hapusDi(folderProfil, url.substring(PREFIX_URL_PROFIL.length()));
        }
    }

    private void hapusDi(Path folder, String nama) {
        if (nama.isBlank() || nama.contains("/") || nama.contains("\\") || nama.contains("..")) {
            return;
        }
        try {
            Path berkas = folder.resolve(nama).normalize();
            if (berkas.startsWith(folder)) {
                Files.deleteIfExists(berkas);
            }
        } catch (IOException e) {
            // Gagal menghapus berkas lama tidak boleh menggagalkan proses utama.
        }
    }

    private String deteksiEkstensi(MultipartFile berkas) throws IOException {
        byte[] kepala = new byte[8];
        int n;
        try (InputStream in = berkas.getInputStream()) {
            n = in.readNBytes(kepala, 0, kepala.length);
        }
        if (n >= 8 && (kepala[0] & 0xFF) == 0x89 && kepala[1] == 'P' && kepala[2] == 'N' && kepala[3] == 'G'
                && kepala[4] == 0x0D && kepala[5] == 0x0A && kepala[6] == 0x1A && kepala[7] == 0x0A) {
            return "png";
        }
        if (n >= 3 && (kepala[0] & 0xFF) == 0xFF && (kepala[1] & 0xFF) == 0xD8 && (kepala[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        return null;
    }
}
