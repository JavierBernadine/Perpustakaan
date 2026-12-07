package id.ac.unud.perpustakaan.Exceptions;

 
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
 
@ControllerAdvice
public class GlobalExceptionHandler {
 
    @ExceptionHandler(BisnisException.class)
    public String tanganiBisnis(BisnisException e, RedirectAttributes ra) {
        ra.addFlashAttribute("galat", e.getMessage());
        return "redirect:/dashboard";
    }

    /**
     * Berkas melebihi batas spring.servlet.multipart.max-file-size (terjadi sebelum controller dipanggil).
     * Kembali ke halaman asal unggahan: profil untuk foto profil, daftar buku untuk sampul.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tanganiUkuranUnggahan(HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("galat", "Ukuran gambar terlalu besar. Maksimal 2 MB.");
        return request.getRequestURI().startsWith(request.getContextPath() + "/profil")
                ? "redirect:/profil"
                : "redirect:/admin/buku";
    }
}
