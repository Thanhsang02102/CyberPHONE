/**
 * Task: S6-04 | Sang
 */
package vn.cyberphone.warehouse;




import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.repository.SaleOrderDetailRepository;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.warehouse.entity.StockIssue;
import vn.cyberphone.warehouse.entity.StockIssueDetail;
import vn.cyberphone.warehouse.entity.StockReceipt;
import vn.cyberphone.warehouse.entity.StockReceiptDetail;
import vn.cyberphone.warehouse.repository.WarehouseDeviceUnitRepository;
import vn.cyberphone.warehouse.repository.WarehouseStockIssueDetailRepository;
import vn.cyberphone.warehouse.repository.WarehouseStockIssueRepository;
import vn.cyberphone.warehouse.repository.WarehouseStockReceiptDetailRepository;
import vn.cyberphone.warehouse.repository.WarehouseStockReceiptRepository;
import vn.cyberphone.warehouse.repository.WarehouseSupplierRepository;
import vn.cyberphone.warehouse.service.impl.WarehouseIssueServiceImpl;
import vn.cyberphone.warehouse.service.impl.WarehouseReceiptServiceImpl;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit checks for warehouse validation/rollback signals; not a concurrency proof. */
@ExtendWith(MockitoExtension.class)
class WarehouseJpaServiceTest {
    @Mock AdminProductVariantRepository variants;
    @Mock WarehouseSupplierRepository suppliers;
    @Mock WarehouseStockReceiptRepository receipts;
    @Mock WarehouseStockReceiptDetailRepository receiptLines;
    @Mock WarehouseStockIssueRepository issues;
    @Mock WarehouseStockIssueDetailRepository issueLines;
    @Mock WarehouseDeviceUnitRepository devices;
    @Mock SaleOrderDetailRepository orderLines;
    @Mock SaleOrderRepository orders;
    @InjectMocks WarehouseReceiptServiceImpl receiptService;
    @InjectMocks WarehouseIssueServiceImpl issueService;

    // [S6-04] Xử lý thành phần dùng chung của ứng dụng | Sang
    @Test
    void rejectAlreadyConfirmedReceipt() {
        StockReceipt doc = new StockReceipt();
        doc.id = 21L;
        doc.status = "CONFIRMED";
        when(receipts.findLockedById(21L)).thenReturn(Optional.of(doc));
        assertThrows(SharedApiException.class, () -> receiptService.confirmReceipt(21L));
        verifyNoInteractions(receiptLines, variants);
    }

    // [S6-04] Xử lý thành phần dùng chung của ứng dụng | Sang
    @Test
    void rejectEmptyReceipt() {
        StockReceipt doc = new StockReceipt();
        doc.id = 21L;
        doc.status = "DRAFT";
        when(receipts.findLockedById(21L)).thenReturn(Optional.of(doc));
        when(receiptLines.findByStockReceiptIdOrderByProductVariantIdAsc(21L)).thenReturn(List.of());
        assertThrows(SharedApiException.class, () -> receiptService.confirmReceipt(21L));
        verify(variants, never()).receiveStock(anyLong(), anyInt());
    }

    // [S6-04] Xử lý thành phần dùng chung của ứng dụng | Sang
    @Test
    void receiptValidatesAllStockRows() {
        StockReceipt doc = new StockReceipt();
        doc.id = 21L;
        doc.status = "DRAFT";
        StockReceiptDetail line = new StockReceiptDetail();
        line.productVariantId = 5L;
        line.quantity = 3;
        line.unitCost = new BigDecimal("120.00");
        when(receipts.findLockedById(21L)).thenReturn(Optional.of(doc));
        when(receiptLines.findByStockReceiptIdOrderByProductVariantIdAsc(21L)).thenReturn(List.of(line));
        when(variants.receiveStock(5L, 3)).thenReturn(1);
        receiptService.confirmReceipt(21L);
        assertEquals("CONFIRMED", doc.status);
        assertEquals(new BigDecimal("360.00"), doc.totalAmount);
        verify(receipts).saveAndFlush(doc);
    }

    // [S6-04] Xử lý thành phần dùng chung của ứng dụng | Sang
    @Test
    void insufficientStockFailsBeforeConfirmation() {
        StockIssue doc = new StockIssue();
        doc.id = 40L;
        doc.status = "DRAFT";
        StockIssueDetail line = new StockIssueDetail();
        line.productVariantId = 5L;
        line.quantity = 3;
        line.unitCost = BigDecimal.ZERO;
        when(issues.findLockedById(40L)).thenReturn(Optional.of(doc));
        when(issueLines.findByStockIssueIdOrderByProductVariantIdAsc(40L)).thenReturn(List.of(line));
        when(devices.countByProductVariantId(5L)).thenReturn(0L);
        when(variants.issueUnreserved(5L, 3)).thenReturn(0);
        assertThrows(SharedApiException.class, () -> issueService.confirmIssue(40L));
        verify(issues, never()).saveAndFlush(doc);
    }
}
