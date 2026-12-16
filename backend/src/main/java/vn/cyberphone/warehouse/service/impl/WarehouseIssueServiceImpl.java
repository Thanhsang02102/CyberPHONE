/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.entity.OrderDetail;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderDetailRepository;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.warehouse.dto.WarehouseDtos.ManualIssueRequest;
import vn.cyberphone.warehouse.dto.WarehouseDtos.StockLine;
import vn.cyberphone.warehouse.dto.WarehouseDtos;
import vn.cyberphone.warehouse.entity.StockIssue;
import vn.cyberphone.warehouse.entity.StockIssueDetail;
import vn.cyberphone.warehouse.repository.WarehouseDeviceUnitRepository;
import vn.cyberphone.warehouse.repository.WarehouseStockIssueDetailRepository;
import vn.cyberphone.warehouse.repository.WarehouseStockIssueRepository;
import vn.cyberphone.warehouse.service.WarehouseIssueService;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class WarehouseIssueServiceImpl implements WarehouseIssueService {
    private final AdminProductVariantRepository variants;
    private final WarehouseStockIssueRepository issues;
    private final WarehouseStockIssueDetailRepository issueLines;
    private final WarehouseDeviceUnitRepository devices;
    private final SaleOrderDetailRepository orderLines;
    private final SaleOrderRepository orders;

    // [S4-03] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Sang
    public WarehouseIssueServiceImpl(AdminProductVariantRepository variants, WarehouseStockIssueRepository issues, WarehouseStockIssueDetailRepository issueLines, WarehouseDeviceUnitRepository devices, SaleOrderDetailRepository orderLines, SaleOrderRepository orders) {
        this.variants = variants;
        this.issues = issues;
        this.issueLines = issueLines;
        this.devices = devices;
        this.orderLines = orderLines;
        this.orders = orders;
    }

    // [S4-03] Phiếu xuất kho | Sang
    private static SharedApiException invalid(String detail) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, detail);
    }

    // [S4-03] Phiếu xuất kho | Sang
    private static SharedApiException conflict(String detail) {
        return new SharedApiException(HttpStatus.CONFLICT, detail);
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-03] Tab Xuất kho: bảng phiếu xuất và lọc trạng thái | Sang
    public List<Map<String, Object>> issues() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (StockIssue doc : issues.findTop100ByOrderByIdDesc()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", doc.id);
            row.put("orderId", doc.orderId);
            row.put("status", doc.status);
            row.put("total", doc.totalCost);
            row.put("createdAt", doc.issueDate);
            result.add(row);
        }
        return result;
    }

    @Override @Transactional(readOnly = true)

    // [S4-03] Nút Xem chi tiết phiếu xuất | Sang
    public Map<String, Object> issueDetail(long id) {
        StockIssue doc = issues.findById(id).orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND,"Phiếu xuất không tồn tại"));
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", doc.id);
        r.put("status", doc.status);
        r.put("createdAt", doc.issueDate);
        r.put("total", doc.totalCost);
        r.put("orderId", doc.orderId);
        List<Map<String, Object>> details = new ArrayList<>();
        for (StockIssueDetail x:issueLines.findByStockIssueIdOrderByProductVariantIdAsc(id)) {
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

    // [S4-03] Phiếu xuất kho | Sang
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

    // [S4-03] Nút Tạo phiếu xuất DRAFT | Sang
    public long createIssue(WarehouseDtos.ManualIssueRequest req, long actor) {
        validateDistinctLines(req.items());
        StockIssue document = new StockIssue();
        document.createdByUserId = actor;
        document.status = "DRAFT";
        document.totalCost = BigDecimal.ZERO;
        document.issueDate = nowUtc();
        issues.saveAndFlush(document);
        for (var line : req.items()) {
            StockIssueDetail detail = new StockIssueDetail();
            detail.stockIssueId = document.id;
            detail.productVariantId = line.variantId();
            detail.quantity = line.quantity();
            detail.unitCost = line.unitCost();
            issueLines.save(detail);
        }
        issueLines.flush();
        return document.id;
    }

    @Override
    @Transactional

    // [S4-03] Nút Xác nhận xuất kho | Sang
    public void confirmIssue(long id) {
        StockIssue document = issues.findLockedById(id)
        .orElseThrow(() -> conflict("Không tồn tại phiếu xuất"));
        if (document.orderId != null || !"DRAFT".equals(document.status))
        throw conflict("Chỉ có thể xác nhận phiếu xuất thủ công DRAFT");
        confirmIssueStock(document, false);
    }

    @Override
    @Transactional

    // [S4-03] Xác nhận xuất kho từ nút chuyển trạng thái đơn hàng | Sang
    public void confirmOrderIssue(long issueId) {
        StockIssue document = issues.findLockedById(issueId)
        .orElseThrow(() -> conflict("Không tồn tại phiếu xuất đơn hàng"));
        if (document.orderId == null) throw conflict("Phiếu xuất không thuộc đơn hàng");
        SalesOrder order = orders.findLockedById(document.orderId)
        .orElseThrow(() -> conflict("Đơn hàng không tồn tại"));
        if (!"PREPARING".equals(order.status)) throw conflict("Đơn hàng phải đang PREPARING");
        confirmIssueStock(document, true);
    }

    /**
    * Single physical stock writer for both manual issue and order fulfillment.
    * Caller must hold the locked issue row and (when linked) locked order row.
    */

    // [S4-03] Trừ tồn đã giữ hoặc chưa giữ trong giao dịch xuất kho | Sang
    public void confirmIssueStock(StockIssue document, boolean forOrder) {
        if (!"DRAFT".equals(document.status)) throw conflict("Phiếu xuất đã xác nhận");
        List<StockIssueDetail> lines = issueLines.findByStockIssueIdOrderByProductVariantIdAsc(document.id);
        if (lines.isEmpty()) throw conflict("Phiếu xuất không có dòng chi tiết");
        if (forOrder != (document.orderId != null)) throw conflict("Sai loại phiếu xuất");
        if (forOrder) validateOrderIssueLines(document.orderId, lines);

        Set<Long> seen = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (StockIssueDetail line : lines) {
            if (line.quantity == null || line.quantity <= 0 || line.unitCost == null ||
            line.unitCost.signum() < 0 || !seen.add(line.productVariantId)) {
                throw conflict("Phiếu xuất chứa dòng không hợp lệ hoặc trùng SKU");
            }
            if (!forOrder && devices.countByProductVariantId(line.productVariantId) > 0)
            throw conflict("SKU theo dõi IMEI chỉ xuất qua đơn hàng");
            int updated = forOrder
            ? variants.issueReserved(line.productVariantId, line.quantity)
            : variants.issueUnreserved(line.productVariantId, line.quantity);
            if (updated != 1) throw conflict("Không đủ tồn khả dụng/đã giữ cho SKU " + line.productVariantId);
            total = total.add(line.unitCost.multiply(BigDecimal.valueOf(line.quantity)));
        }
        document.totalCost = total;
        document.status = "CONFIRMED";
        issues.saveAndFlush(document);
    }

    // [S4-03] Phiếu xuất kho | Sang
    private void validateOrderIssueLines(long orderId, List<StockIssueDetail> issueItems) {
        Map<Long, Long> expected = new TreeMap<>();
        for (OrderDetail line : orderLines.findByOrderIdOrderByIdAsc(orderId)) {
            expected.merge(line.productVariantId, (long) line.quantity, Long::sum);
        }
        Map<Long, Long> issued = new TreeMap<>();
        for (StockIssueDetail line : issueItems) {
            issued.merge(line.productVariantId, (long) line.quantity, Long::sum);
        }
        if (expected.isEmpty() || !expected.equals(issued))
        throw conflict("Phiếu xuất không khớp sản phẩm của đơn hàng");
    }
}
