package id.ac.unud.perpustakaan.Exceptions;

 
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
 
@ControllerAdvice
public class GlobalExceptionHandler {
 
    @ExceptionHandler(BisnisException.class)
    public String tanganiBisnis(BisnisException e, RedirectAttributes ra) {
        ra.addFlashAttribute("galat", e.getMessage());
        return "redirect:/dashboard";
    }

    /** Berkas melebihi batas spring.servlet.multipart.max-file-size (terjadi sebelum controller dipanggil). */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tanganiUkuranUnggahan(RedirectAttributes ra) {
        ra.addFlashAttribute("galat", "Ukuran gambar terlalu besar. Maksimal 2 MB.");
        return "redirect:/admin/buku";
    }
}
