package vn.cyberphone.catalog;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

import vn.cyberphone.catalog.service.impl.ProductImageUploadService;
import vn.cyberphone.exception.SharedApiException;

class ProductImageUploadServiceTest {
    @TempDir
    Path uploadDirectory;

    private ProductImageUploadService service;

    @BeforeEach
    void setUp() {
        service = new ProductImageUploadService(uploadDirectory.toString());
    }

    @Test
    void savesValidImageInConfiguredDirectoryAndReturnsPublicUrl() throws IOException {
        byte[] png = pngImage();
        String url = service.upload(new MockMultipartFile("image", "phone.svg", "image/svg+xml", png));

        assertTrue(url.matches("/demo/[a-f0-9-]{36}\\.png"));
        assertArrayEquals(png, Files.readAllBytes(uploadDirectory.resolve(url.substring("/demo/".length()))));
    }

    @Test
    void rejectsNonImageContentEvenWhenFilenameLooksLikePng() {
        MockMultipartFile invalidImage = new MockMultipartFile(
                "image", "phone.png", "image/png", "<svg></svg>".getBytes());

        SharedApiException exception = assertThrows(SharedApiException.class, () -> service.upload(invalidImage));

        assertEquals(HttpStatus.BAD_REQUEST, exception.status());
        assertTrue(isDirectoryEmpty());
    }

    @Test
    void rejectsImagesLargerThanFiveMegabytes() {
        MockMultipartFile oversized = new MockMultipartFile(
                "image", "large.png", "image/png", new byte[5 * 1024 * 1024 + 1]);

        SharedApiException exception = assertThrows(SharedApiException.class, () -> service.upload(oversized));

        assertEquals(HttpStatus.BAD_REQUEST, exception.status());
        assertTrue(isDirectoryEmpty());
    }

    private boolean isDirectoryEmpty() {
        if (!Files.exists(uploadDirectory)) {
            return true;
        }
        try (var files = Files.list(uploadDirectory)) {
            return files.findAny().isEmpty();
        } catch (IOException exception) {
            throw new AssertionError(exception);
        }
    }

    private static byte[] pngImage() throws IOException {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }
}