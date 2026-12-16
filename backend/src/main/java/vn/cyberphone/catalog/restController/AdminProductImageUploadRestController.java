package vn.cyberphone.catalog.restController;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import vn.cyberphone.catalog.service.impl.ProductImageUploadService;

@RestController
@RequestMapping("/api/admin/products/images")
public class AdminProductImageUploadRestController {
    private final ProductImageUploadService service;

    public AdminProductImageUploadRestController(ProductImageUploadService service) {
        this.service = service;
    }

    @PostMapping("/upload")
    @PreAuthorize("@permissionGuard.any(authentication, 'PRODUCT_CREATE', 'PRODUCT_UPDATE')")
    public Map<String, String> upload(@RequestParam("image") MultipartFile image) {
        return Map.of("url", service.upload(image));
    }
}