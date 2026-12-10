package cyberphone.com.warehouse.repository.adapter;

import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import cyberphone.com.warehouse.entity.*;
import cyberphone.com.warehouse.repository.*;
import cyberphone.com.catalog.entity.ProductVariant;
import cyberphone.com.catalog.repository.ProductVariantRepository;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService;

/**
 * Read-only projections backing the warehouse GET endpoints. No write APIs are exposed.
 * The controller and service composition enforce current RBAC before repository reads.
 */
public final class JpaWarehouseReadOnlyCandidateSource implements WarehouseReadOnlyCandidateService.Source {
    private final SupplierRepository suppliers;
    private final StockReceiptRepository receipts;
    private final DeviceUnitRepository devices;
    private final InventoryBalanceRepository inventory;
    private final ProductVariantRepository variants;

    public JpaWarehouseReadOnlyCandidateSource(SupplierRepository suppliers,
            StockReceiptRepository receipts, DeviceUnitRepository devices,
            InventoryBalanceRepository inventory, ProductVariantRepository variants) {
        this.suppliers = Objects.requireNonNull(suppliers);
        this.receipts = Objects.requireNonNull(receipts);
        this.devices = Objects.requireNonNull(devices);
        this.inventory = Objects.requireNonNull(inventory);
        this.variants = Objects.requireNonNull(variants);
    }
    private static PageRequest request(int page, int size, String key) {
        if (page < 0 || page >= 10000 || size < 1 || size > 50)
            throw new IllegalArgumentException("invalid warehouse repository page");
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, key));
    }
    @Override public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.SupplierRow>
            suppliers(int page, int size) {
        var data = suppliers.findAll(request(page, size, "id"));
        List<WarehouseReadOnlyCandidateService.SupplierRow> rows = data.getContent().stream()
                .map(row -> new WarehouseReadOnlyCandidateService.SupplierRow(
                        requiredId(row.getId()), row.getSupplierCode(), row.getName(), row.getStatus()))
                .toList();
        return new WarehouseReadOnlyCandidateService.Page<>(rows, page + 1, size, data.getTotalElements());
    }
    @Override public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.ReceiptRow>
            receipts(int page, int size) {
        var data = receipts.findAll(request(page, size, "id"));
        List<WarehouseReadOnlyCandidateService.ReceiptRow> rows = data.getContent().stream()
                .map(row -> new WarehouseReadOnlyCandidateService.ReceiptRow(
                        requiredId(row.getId()), row.getReceiptCode(),
                        requiredId(row.getSupplierId()), row.getStatus())).toList();
        return new WarehouseReadOnlyCandidateService.Page<>(rows, page + 1, size, data.getTotalElements());
    }
    @Override public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.DeviceRow>
            devices(int page, int size) {
        var data = devices.findAll(request(page, size, "id"));
        List<WarehouseReadOnlyCandidateService.DeviceRow> rows = data.getContent().stream()
                .map(row -> new WarehouseReadOnlyCandidateService.DeviceRow(
                        requiredId(row.getId()), requiredId(row.getVariantId()),
                        row.getImei(), row.getStatus())).toList();
        return new WarehouseReadOnlyCandidateService.Page<>(rows, page + 1, size, data.getTotalElements());
    }
    @Override public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.InventoryRow>
            inventory(int page, int size) {
        var data = inventory.findAll(request(page, size, "variantId"));
        java.util.Set<Long> variantIds = data.getContent().stream()
                .map(row -> row.getVariantId()).filter(Objects::nonNull).collect(java.util.stream.Collectors.toSet());
        java.util.Map<Long, ProductVariant> catalog = variants.findAllById(variantIds).stream()
                .filter(row -> row.getId() != null)
                .collect(java.util.stream.Collectors.toMap(ProductVariant::getId, row -> row));
        List<WarehouseReadOnlyCandidateService.InventoryRow> rows = data.getContent().stream()
                .map(row -> {
                    long id = requiredId(row.getVariantId());
                    Integer onHand = row.getOnHand(), reserved = row.getReserved();
                    if (onHand == null || reserved == null || onHand < 0 || reserved < 0
                            || reserved > onHand)
                        throw new IllegalStateException("invalid stock accounting snapshot");
                    ProductVariant variant = catalog.get(id);
                    if (variant == null || variant.getSkuCode() == null || variant.getSkuCode().isBlank()
                            || variant.getVariantName() == null || variant.getVariantName().isBlank())
                        throw new IllegalStateException("missing inventory SKU metadata");
                    return new WarehouseReadOnlyCandidateService.InventoryRow(id,
                            onHand, reserved, onHand - reserved,
                            variant.getSkuCode(), variant.getVariantName());
                }).toList();
        return new WarehouseReadOnlyCandidateService.Page<>(rows, page + 1, size, data.getTotalElements());
    }
    private static long requiredId(Long value) {
        if (value == null || value <= 0) throw new IllegalStateException("invalid source ID");
        return value;
    }
}
