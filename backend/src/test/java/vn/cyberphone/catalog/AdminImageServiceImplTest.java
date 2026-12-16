package vn.cyberphone.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.entity.ProductVariantImage;
import vn.cyberphone.catalog.repository.AdminProductRepository;
import vn.cyberphone.catalog.repository.AdminProductVariantImageRepository;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.catalog.service.impl.AdminImageServiceImpl;

@ExtendWith(MockitoExtension.class)
class AdminImageServiceImplTest {
    @Mock AdminProductRepository products;
    @Mock AdminProductVariantRepository variants;
    @Mock AdminProductVariantImageRepository images;
    @InjectMocks AdminImageServiceImpl service;

    @Test
    void allImagesAddsSkuImageToGalleryWhenNoGalleryImageExists() {
        ProductVariant variant = variant(12L, "CP-12", "/demo/phone.png");
        List<ProductVariantImage> gallery = new ArrayList<>();
        when(variants.findAll()).thenReturn(List.of(variant));
        when(images.findAll(any(Sort.class))).thenAnswer(invocation -> new ArrayList<>(gallery));
        when(images.saveAndFlush(any(ProductVariantImage.class))).thenAnswer(invocation -> {
            ProductVariantImage image = invocation.getArgument(0);
            image.id = 31L;
            gallery.add(image);
            return image;
        });

        List<Map<String, Object>> rows = service.allImages();

        assertEquals(1, rows.size());
        assertEquals(31L, rows.get(0).get("id"));
        assertEquals(12L, rows.get(0).get("variantId"));
        assertEquals("CP-12", rows.get(0).get("sku"));
        assertEquals("/demo/phone.png", rows.get(0).get("imageUrl"));
        assertEquals(true, rows.get(0).get("isPrimary"));
        assertEquals(0, rows.get(0).get("sortOrder"));
    }

    @Test
    void allImagesUpdatesPrimaryGalleryImageWhenSkuImageChanges() {
        ProductVariant variant = variant(12L, "CP-12", "/demo/new-phone.png");
        ProductVariantImage primary = new ProductVariantImage();
        primary.id = 31L;
        primary.productVariantId = 12L;
        primary.imageUrl = "/demo/old-phone.png";
        primary.primary = true;
        primary.sortOrder = 0;
        List<ProductVariantImage> gallery = new ArrayList<>(List.of(primary));
        when(variants.findAll()).thenReturn(List.of(variant));
        when(images.findAll(any(Sort.class))).thenAnswer(invocation -> new ArrayList<>(gallery));
        when(images.saveAndFlush(primary)).thenReturn(primary);

        List<Map<String, Object>> rows = service.allImages();

        assertEquals(1, rows.size());
        assertEquals("/demo/new-phone.png", rows.get(0).get("imageUrl"));
        verify(images).saveAndFlush(primary);
    }

    private static ProductVariant variant(long id, String sku, String imageUrl) {
        ProductVariant variant = new ProductVariant();
        variant.id = id;
        variant.sku = sku;
        variant.imageUrl = imageUrl;
        return variant;
    }
}