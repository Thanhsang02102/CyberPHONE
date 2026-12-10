package cyberphone.com.warehouse.repository.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cyberphone.com.catalog.entity.ProductVariant;
import cyberphone.com.catalog.repository.ProductVariantRepository;
import cyberphone.com.warehouse.entity.InventoryBalance;
import cyberphone.com.warehouse.repository.DeviceUnitRepository;
import cyberphone.com.warehouse.repository.InventoryBalanceRepository;
import cyberphone.com.warehouse.repository.StockReceiptRepository;
import cyberphone.com.warehouse.repository.SupplierRepository;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

class JpaWarehouseReadOnlyCandidateSourceTest {
    @Test
    void mapsOneBasedPageAndCatalogSkuWithStockAccounting() {
        SupplierRepository suppliers = mock(SupplierRepository.class);
        StockReceiptRepository receipts = mock(StockReceiptRepository.class);
        DeviceUnitRepository devices = mock(DeviceUnitRepository.class);
        InventoryBalanceRepository inventory = mock(InventoryBalanceRepository.class);
        ProductVariantRepository variants = mock(ProductVariantRepository.class);
        InventoryBalance balance = balance(1L, 10, 2);
        ProductVariant variant = variant(1L, "IP15-128-BLK", "iPhone 15 128GB");
        when(inventory.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(
                List.of(balance), PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "variantId")), 3));
        when(variants.findAllById(Set.of(1L))).thenReturn(List.of(variant));

        var source = new JpaWarehouseReadOnlyCandidateSource(suppliers, receipts, devices, inventory, variants);
        var result = source.inventory(1, 2);

        assertEquals(2, result.page());
        assertEquals(2, result.size());
        assertEquals(3, result.total());
        assertEquals(1, result.rows().size());
        var row = result.rows().getFirst();
        assertEquals(1L, row.variantId());
        assertEquals(10, row.onHand());
        assertEquals(2, row.reserved());
        assertEquals(8, row.available());
        assertEquals("IP15-128-BLK", row.sku());
        assertEquals("iPhone 15 128GB", row.productName());
    }

    @Test
    void missingCatalogSkuFailsClosedInsteadOfInventingOne() {
        InventoryBalanceRepository inventory = mock(InventoryBalanceRepository.class);
        ProductVariantRepository variants = mock(ProductVariantRepository.class);
        when(inventory.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(balance(1L, 10, 2))));
        when(variants.findAllById(Set.of(1L))).thenReturn(List.of());
        var source = new JpaWarehouseReadOnlyCandidateSource(
                mock(SupplierRepository.class), mock(StockReceiptRepository.class),
                mock(DeviceUnitRepository.class), inventory, variants);

        assertThrows(IllegalStateException.class, () -> source.inventory(0, 20));
    }

    @Test
    void invalidStockArithmeticFailsClosed() {
        InventoryBalanceRepository inventory = mock(InventoryBalanceRepository.class);
        ProductVariantRepository variants = mock(ProductVariantRepository.class);
        when(inventory.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(balance(1L, 2, 3))));
        when(variants.findAllById(Set.of(1L))).thenReturn(List.of(variant(1L, "SKU-1", "Variant 1")));
        var source = new JpaWarehouseReadOnlyCandidateSource(
                mock(SupplierRepository.class), mock(StockReceiptRepository.class),
                mock(DeviceUnitRepository.class), inventory, variants);

        assertThrows(IllegalStateException.class, () -> source.inventory(0, 20));
    }

    private static InventoryBalance balance(long id, int onHand, int reserved) {
        InventoryBalance row = new InventoryBalance();
        row.setVariantId(id);
        row.setOnHand(onHand);
        row.setReserved(reserved);
        return row;
    }

    private static ProductVariant variant(long id, String sku, String name) {
        ProductVariant row = new ProductVariant();
        row.setId(id);
        row.setSkuCode(sku);
        row.setVariantName(name);
        return row;
    }
}
