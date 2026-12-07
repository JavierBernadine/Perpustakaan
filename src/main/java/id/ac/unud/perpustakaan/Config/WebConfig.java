package id.ac.unud.perpustakaan.Config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Menyajikan folder upload di disk sebagai URL /uploads/**. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String dirUpload;

    public WebConfig(@Value("${app.upload-dir:uploads}") String dirUpload) {
        this.dirUpload = dirUpload;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path folder = Paths.get(dirUpload).toAbsolutePath().normalize();
        String lokasi = folder.toUri().toString();
        if (!lokasi.endsWith("/")) {
            lokasi += "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(lokasi);
    }
}
