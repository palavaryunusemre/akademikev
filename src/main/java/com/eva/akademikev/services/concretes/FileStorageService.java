package com.eva.akademikev.services.concretes;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@Service
public class FileStorageService {
    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${app.image.url-prefix}")
    private String imageUrlPrefix;

    @Value("${spring.application.base-url}")
    private String baseUrl;

    @PostConstruct
    public void init() {
        try {
            Path dirPath = Paths.get(uploadDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Yükleme dizini oluşturulamadı!", e);
        }
    }

    public String storeFile(MultipartFile file) throws IOException {
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = getFileExtension(originalFilename);
        String fileName = UUID.randomUUID().toString() + fileExtension;
        Path targetLocation = Paths.get(uploadDir).resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation);
        return generateFileUrl(fileName);
        /*
        * String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
    String fileExtension = getFileExtension(originalFilename);
    String fileName = UUID.randomUUID().toString() + fileExtension;

    // Görseli yeniden boyutlandırma işlemi
    BufferedImage originalImage = ImageIO.read(file.getInputStream());

    // Yeni boyutlandırılmış görsel oluşturma (240x240 piksel)
    BufferedImage resizedImage = new BufferedImage(240, 240, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = resizedImage.createGraphics();

    // Kalite ayarları (opsiyonel)
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    // Görseli çizme
    g.drawImage(originalImage, 0, 0, 240, 240, null);
    g.dispose();

    // Yeniden boyutlandırılmış görseli kaydetme
    Path targetLocation = Paths.get(uploadDir).resolve(fileName);
    ImageIO.write(resizedImage, fileExtension.replace(".", ""), Files.newOutputStream(targetLocation));

    return generateFileUrl(fileName);
    */
    }

    public String storeBase64Image(String base64Image) throws IOException {
        if (base64Image == null || base64Image.isEmpty()) {
            return null;
        }

        // Base64 verisinden "data:image/jpeg;base64," gibi prefix'i temizle
        String[] parts = base64Image.split(",");
        String imageData = parts.length > 1 ? parts[1] : parts[0];

        // Resim formatını belirle
        String fileExtension = ".jpg";  // Varsayılan
        if (parts.length > 1 && parts[0].contains("image/")) {
            String mimeType = parts[0].split(":")[1].split(";")[0];
            fileExtension = "." + mimeType.split("/")[1];
        }

        // Dosya adı oluştur
        String fileName = UUID.randomUUID().toString() + fileExtension;

        // Base64'ü dosyaya dönüştür ve kaydet
        byte[] imageBytes = Base64.getDecoder().decode(imageData);
        Path targetLocation = Paths.get(uploadDir).resolve(fileName);
        Files.write(targetLocation, imageBytes);

        // Dosya URL'ini oluştur
        return generateFileUrl(fileName);
    }

    public boolean deleteFile(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        String baseFileName = Paths.get(fileName).getFileName().toString();

        try {
            Path filePath = Paths.get(uploadDir).resolve(baseFileName);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            return false;
        }
    }

    private String getFileExtension(String filename) {
        if (filename.lastIndexOf(".") != -1 && filename.lastIndexOf(".") != 0) {
            return filename.substring(filename.lastIndexOf("."));
        } else {
            return "";
        }
    }

    private String generateFileUrl(String fileName) {
        return baseUrl + imageUrlPrefix + "/" + fileName;
    }
}
