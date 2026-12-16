/**
 * Task: S4-08 | Trí
 */
package vn.cyberphone.common.restController;




import vn.cyberphone.catalog.repository.AdminProductSpecificationRepository;
import vn.cyberphone.order.repository.CustomerCheckoutMutexRepository;
import vn.cyberphone.report.service.ManagerReportService;
import vn.cyberphone.warehouse.service.WarehouseInventoryService;
import vn.cyberphone.warehouse.service.WarehouseIssueService;
import vn.cyberphone.warehouse.service.WarehouseReceiptService;
import vn.cyberphone.warehouse.service.WarehouseReconciliationService;
import vn.cyberphone.warehouse.service.WarehouseSupplierService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API chẩn đoán chỉ dành cho quản trị, không sửa dữ liệu hoặc trả thông tin đăng nhập. */
@RestController
@RequestMapping("/api/admin/diagnostics")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDiagnosticsRestController {
    private static final Logger LOG = LoggerFactory.getLogger(AdminDiagnosticsRestController.class);
    private final WarehouseInventoryService inventory;
    private final WarehouseSupplierService suppliers;
    private final WarehouseReceiptService receipts;
    private final WarehouseIssueService issues;
    private final WarehouseReconciliationService reconciliation;
    private final ManagerReportService reports;
    private final CustomerCheckoutMutexRepository checkoutMutex;
    private final AdminProductSpecificationRepository specifications;

    // [S4-08] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public AdminDiagnosticsRestController(WarehouseInventoryService inventory,
    WarehouseSupplierService suppliers, WarehouseReceiptService receipts,
    WarehouseIssueService issues, WarehouseReconciliationService reconciliation,
    ManagerReportService reports, CustomerCheckoutMutexRepository checkoutMutex,
    AdminProductSpecificationRepository specifications) {
        this.inventory = inventory;
        this.suppliers = suppliers;
        this.receipts = receipts;
        this.issues = issues;
        this.reconciliation = reconciliation;
        this.reports = reports;
        this.checkoutMutex = checkoutMutex;
        this.specifications = specifications;
    }

    // [S4-08] Nút Kiểm tra tình trạng các module và bảng dữ liệu | Trí
    private void check(List<Map<String, Object>> result, String label, Supplier<?> query) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("module", label);
        try {
            Object data = query.get();
            row.put("ok", true);
            row.put("rows", data instanceof List<?> list?list.size():null);
        }
        catch (Exception ex) {
            String ref = java.util.UUID.randomUUID().toString().substring(0, 8);
            LOG.error("V7 database diagnostic {} [ref={}]", label, ref, ex);
            row.put("ok", false);
            row.put("errorId", ref);
            row.put("errorClass", ex.getClass().getSimpleName());
        }
        result.add(row);
    }

    @GetMapping

    // [S4-08] Nút Kiểm tra tình trạng các module và bảng dữ liệu; API GET / | Trí
    public Map<String, Object> check() {
        List<Map<String, Object>> checks = new ArrayList<>();
        check(checks,"checkout_mutex", () -> checkoutMutex.existsById(1));
        check(checks,"product_specifications", () -> specifications.count());
        check(checks,"warehouse_stock", inventory::inventory);
        check(checks,"warehouse_suppliers", suppliers::suppliers);
        check(checks,"warehouse_receipts", receipts::receipts);
        check(checks,"warehouse_issues", issues::issues);
        check(checks,"warehouse_reconciliation", reconciliation::reconcile);
        check(checks,"reports", () -> reports.reports(null, null));
        return Map.of("checks", checks,"readOnly", true,"time", java.time.Instant.now().toString());
    }
}
