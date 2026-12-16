/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.warehouse.dto.WarehouseDtos.ReceiptRequest;
import vn.cyberphone.warehouse.dto.WarehouseDtos.StockLine;
import vn.cyberphone.warehouse.dto.WarehouseDtos;
import vn.cyberphone.warehouse.entity.StockReceipt;
import vn.cyberphone.warehouse.entity.StockReceiptDetail;
import vn.cyberphone.warehouse.repository.WarehouseStockReceiptDetailRepository;
import vn.cyberphone.warehouse.repository.WarehouseStockReceiptRepository;
import vn.cyberphone.warehouse.repository.WarehouseSupplierRepository;
import vn.cyberphone.warehouse.service.WarehouseReceiptService;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class WarehouseReceiptServiceImpl implements WarehouseReceiptService {
    private final AdminProductVariantRepository variants;
    private final WarehouseSupplierRepository suppliers;
    private final WarehouseStockReceiptRepository receipts;
    private final WarehouseStockReceiptDetailRepository receiptLines;

    // [S4-03] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Sang
    public WarehouseReceiptServiceImpl(AdminProductVariantRepository variants, WarehouseSupplierRepository suppliers, WarehouseStockReceiptRepository receipts, WarehouseStockReceiptDetailRepository receiptLines) {
        this.variants = variants;
        this.suppliers = suppliers;
        this.receipts = receipts;
        this.receiptLines = receiptLines;
    }

    // [S4-03] Phiếu nhập kho | Sang
    private static SharedApiException invalid(String detail) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, detail);
    }

    // [S4-03] Phiếu nhập kho | Sang
    private static SharedApiException conflict(String detail) {
        return new SharedApiException(HttpStatus.CONFLICT, detail);
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-03] Tab Nhập kho: bảng phiếu nhập và lọc trạng thái | Sang
    public List<Map<String, Object>> receipts() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (StockReceipt doc : receipts.findTop100ByOrderByIdDesc()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", doc.id);
            row.put("status", doc.status);
            row.put("supplierName", suppliers.findById(doc.supplierId).map(s -> s.name).orElse("?"));
            row.put("createdAt", doc.receiptDate);
            row.put("total", doc.totalAmount);
            result.add(row);
        }
        return result;
    }

    @Override @Transactional(readOnly = true)

    // [S4-03] Nút Xem chi tiết phiếu nhập | Sang
    public Map<String, Object> receiptDetail(long id) {
        StockReceipt doc = receipts.findById(id).orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND,"Phiếu nhập không tồn tại"));
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", doc.id);
        r.put("status", doc.status);
        r.put("createdAt", doc.receiptDate);
        r.put("total", doc.totalAmount);
        r.put("supplierName", suppliers.findById(doc.supplierId).map(s -> s.name).orElse("—"));
        List<Map<String, Object>> details = new ArrayList<>();
        for (StockReceiptDetail x:receiptLines.findByStockReceiptIdOrderByProductVariantIdAsc(id)) {
            Map<String, Object> line = new LinkedHashMap<>();
            line.put("sku", variants.findById(x.productVariantId).map(v -> v.sku).orElse("#"+x.productVariantId));
            line.put("quantity", x.quantity);
            line.put("unitCost", x.unitCost);
            line.put("lineTotal", x.lineTotal);
            details.add(line);
        }
        r.put("lines", details);
        return r;
    }

    // [S4-03] Phiếu nhập kho | Sang
    private void validateDistinctLines(List<WarehouseDtos.StockLine> lines) {
        if (lines == null || lines.isEmpty()) throw invalid("Chứng từ phải có sản phẩm");
        Set<Long> seen = new HashSet<>();
        for (var line : lines) {
            if (line == null || line.variantId() == null || line.quantity() <= 0 ||
            line.unitCost() == null || line.unitCost().signum() < 0) {
                throw invalid("Dòng chứng từ không hợp lệ");
            }
            if (!seen.add(line.variantId())) throw invalid("Mỗi SKU chỉ xuất hiện một lần");
            if (!variants.existsById(line.variantId())) throw invalid("Không tồn tại SKU " + line.variantId());
        }
    }

    @Override
    @Transactional

    // [S4-03] Nút Tạo phiếu nhập DRAFT | Sang
    public long createReceipt(WarehouseDtos.ReceiptRequest req, long actor) {
        validateDistinctLines(req.items());
        if (!suppliers.existsById(req.supplierId())) throw invalid("Nhà cung cấp không hợp lệ");
        StockReceipt document = new StockReceipt();
        document.supplierId = req.supplierId();
        document.createdByUserId = actor;
        document.status = "DRAFT";
        document.totalAmount = BigDecimal.ZERO;
        document.receiptDate = nowUtc();
        receipts.saveAndFlush(document);
        for (var line : req.items()) {
            StockReceiptDetail detail = new StockReceiptDetail();
            detail.stockReceiptId = document.id;
            detail.productVariantId = line.variantId();
            detail.quantity = line.quantity();
            detail.unitCost = line.unitCost();
            receiptLines.save(detail);
        }
        receiptLines.flush();
        return document.id;
    }

    @Override
    @Transactional

    // [S4-03] Nút Xác nhận nhập kho; tăng tồn SKU nguyên tử | Sang
    public void confirmReceipt(long id) {
        StockReceipt document = receipts.findLockedById(id)
        .orElseThrow(() -> conflict("Không tồn tại phiếu nhập"));
        if (!"DRAFT".equals(document.status)) throw conflict("Chỉ xác nhận phiếu nhập DRAFT");
        List<StockReceiptDetail> lines = receiptLines.findByStockReceiptIdOrderByProductVariantIdAsc(id);
        if (lines.isEmpty()) throw conflict("Phiếu nhập không có dòng chi tiết");
        BigDecimal total = BigDecimal.ZERO;
        Set<Long> seen = new HashSet<>();
        for (StockReceiptDetail line : lines) {
            if (line.quantity == null || line.quantity <= 0 || line.unitCost == null ||
            line.unitCost.signum() < 0 || !seen.add(line.productVariantId)) {
                throw conflict("Phiếu nhập chứa dòng không hợp lệ hoặc trùng SKU");
            }
            // Atomic stock increment with overflow guard; rollback all lines on one failure.

            if (variants.receiveStock(line.productVariantId, line.quantity) != 1)
            throw conflict("Không thể cộng tồn cho SKU " + line.productVariantId);
            total = total.add(line.unitCost.multiply(BigDecimal.valueOf(line.quantity)));
        }
        document.totalAmount = total;
        document.status = "CONFIRMED";
        receipts.saveAndFlush(document);
    }
}
