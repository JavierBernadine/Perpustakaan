# Website Manajemen Perpustakaan Universitas

Java 25, Spring Boot 4.2.0, Thymeleaf, MySQL.

## Prasyarat
- JDK 25 (cek dengan `java -version`; pastikan `JAVA_HOME` mengarah ke JDK ini)
- MySQL 8.4, dalam keadaan berjalan
- Git
- Internet saat pertama kali dijalankan (Maven Wrapper mengunduh Maven dan dependensi)

## Langkah menjalankan

### 1. Clone repositori
```bash
git clone https://github.com/JavierBernadine/Perpustakaan.git
cd Perpustakaan
```

### 2. Buat database
```sql
CREATE DATABASE perpustakaan;
```

### 3. Buat konfigurasi lokal
Buat `src/main/resources/application-local.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/perpustakaan
spring.datasource.username=root
spring.datasource.password=GANTI_DENGAN_PASSWORD_MYSQL_ANDA
```

### 4. Jalankan
Windows (PowerShell atau CMD):
```powershell
.\mvnw.cmd spring-boot:run
```
Linux/macOS:
```bash
chmod +x mvnw
./mvnw spring-boot:run
```

### 5. Buka aplikasi
http://localhost:8080

## Akun bawaan
Dibuat otomatis hanya jika tabel pengguna masih kosong.

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin#12345` |
| Mahasiswa | `2508561001` | `mahasiswa123` |
| Mahasiswa | `2508561002` | `mahasiswa123` |

Akun ini hanya untuk uji lokal. Ganti passwordnya sebelum dipakai sungguhan.
