package vn.cyberphone.catalog.service.impl;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import vn.cyberphone.exception.SharedApiException;

@Service
public class ProductImageUploadService {
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final long MAX_IMAGE_PIXELS = 12_000_000L;
    private static final int MAX_IMAGE_DIMENSION = 6000;

    private final Path uploadDirectory;

    public ProductImageUploadService(
            @Value("${cyberphone.catalog.image-upload-dir:../frontend/public/demo}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public String upload(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw invalid("Vui lòng chọn ảnh");
        }
        if (image.getSize() > MAX_FILE_SIZE) {
            throw invalid("Ảnh không được vượt quá 5 MB");
        }

        byte[] content;
        try {
            content = image.getBytes();
        } catch (IOException exception) {
            throw invalid("Không thể đọc ảnh đã tải lên");
        }
        if (content.length == 0 || content.length > MAX_FILE_SIZE) {
            throw invalid("Ảnh không hợp lệ hoặc vượt quá 5 MB");
        }

        String extension = extension(content);
        validateImage(content);

        String filename = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(filename).normalize();
        if (!destination.startsWith(uploadDirectory)) {
            throw invalid("Đường dẫn ảnh không hợp lệ");
        }
        try {
            Files.createDirectories(uploadDirectory);
            Files.write(destination, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException exception) {
            throw new IllegalStateException("Không thể lưu ảnh sản phẩm", exception);
        }
        return "/demo/" + filename;
    }

    private static String extension(byte[] content) {
        if (content.length >= 8
                && (content[0] & 0xff) == 0x89
                && content[1] == 0x50 && content[2] == 0x4e && content[3] == 0x47
                && content[4] == 0x0d && content[5] == 0x0a && content[6] == 0x1a && content[7] == 0x0a) {
            return ".png";
        }
        if (content.length >= 3
                && (content[0] & 0xff) == 0xff && (content[1] & 0xff) == 0xd8
                && (content[2] & 0xff) == 0xff) {
            return ".jpg";
        }
        if (content.length >= 6
                && content[0] == 'G' && content[1] == 'I' && content[2] == 'F'
                && content[3] == '8' && (content[4] == '7' || content[4] == '9') && content[5] == 'a') {
            return ".gif";
        }
        throw invalid("Chỉ chấp nhận ảnh PNG, JPEG hoặc GIF hợp lệ");
    }

    private static void validateImage(byte[] content) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            if (input == null) {
                throw invalid("Tệp tải lên không phải ảnh hợp lệ");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw invalid("Tệp tải lên không phải ảnh hợp lệ");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION
                        || (long) width * height > MAX_IMAGE_PIXELS) {
                    throw invalid("Kích thước ảnh quá lớn");
                }
                BufferedImage decoded = reader.read(0);
                if (decoded == null) {
                    throw invalid("Tệp tải lên không phải ảnh hợp lệ");
                }
            } finally {
                reader.dispose();
            }
        } catch (SharedApiException exception) {
            throw exception;
        } catch (IOException | RuntimeException exception) {
            throw invalid("Tệp tải lên không phải ảnh hợp lệ");
        }
    }

    private static SharedApiException invalid(String message) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, message);
    }
}