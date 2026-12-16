/**
 * Task: S5-05 | Tuấn
 */
package vn.cyberphone.report.service.impl;




import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.entity.OrderDetail;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderDetailRepository;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.report.service.ManagerReportService;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ManagerReportServiceImpl implements ManagerReportService {
    private final SaleOrderRepository orders;
    private final SaleOrderDetailRepository details;
    private final AdminProductVariantRepository variants;

    // [S5-05] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Tuấn
    public ManagerReportServiceImpl(SaleOrderRepository orders, SaleOrderDetailRepository details, AdminProductVariantRepository variants) {
        this.orders = orders;
        this.details = details;
        this.variants = variants;
    }

    // [S5-05] Bộ lọc Từ ngày/Đến ngày trong báo cáo | Tuấn
    private Range range(String from, String to) {
        try {
            LocalDate end = to==null||to.isBlank()?LocalDate.now(ZoneOffset.UTC):LocalDate.parse(to);
            LocalDate start = from==null||from.isBlank()?end.minusDays(29):LocalDate.parse(from);
            if (start.isAfter(end)||java.time.temporal.ChronoUnit.DAYS.between(start, end)>366)
            throw new SharedApiException(HttpStatus.BAD_REQUEST,"Khoảng ngày phải từ 1 đến 367 ngày");
            return new Range(start, end);
        }
        catch (DateTimeParseException ex) {
            throw new SharedApiException(HttpStatus.BAD_REQUEST,"Ngày phải theo định dạng YYYY-MM-DD");
        }
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-05] Nút Lọc báo cáo theo khoảng ngày; thống kê doanh thu | Tuấn
    public Map<String, Object> reports(String from, String to) {
        Range r = range(from, to);
        LocalDateTime start = r.from().atStartOfDay();
        LocalDateTime end = r.to().plusDays(1).atStartOfDay();
        List<SalesOrder> created = orders.findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(start, end);
        List<SalesOrder> paid = orders.findByPaidAtGreaterThanEqualAndPaidAtLessThan(start, end);
        BigDecimal paidRevenue = BigDecimal.ZERO;
        Map<String, Daily> daily = new TreeMap<>();
        for (SalesOrder o:paid) {
            if (!"PAID".equals(o.paymentStatus) || "CANCELLED".equals(o.status))continue;
            paidRevenue = paidRevenue.add(o.totalAmount);
            String date = o.paidAt.toLocalDate().toString();
            Daily d = daily.computeIfAbsent(date, k -> new Daily());
            d.orders++;
            d.revenue = d.revenue.add(o.totalAmount);
        }
        BigDecimal orderValue = BigDecimal.ZERO;
        Map<String, Daily> states = new TreeMap<>();
        Map<Long, ProductTotals> top = new HashMap<>();
        for (SalesOrder o:created) {
            Daily d = states.computeIfAbsent(o.status, k -> new Daily());
            d.orders++;
            d.revenue = d.revenue.add(o.totalAmount);
            if ("CANCELLED".equals(o.status))continue;
            orderValue = orderValue.add(o.totalAmount);
            for (OrderDetail line:details.findByOrderIdOrderByIdAsc(o.id)) {
                ProductVariant variant = variants.findById(line.productVariantId).orElse(null);
                if (variant==null)continue;
                ProductTotals total = top.computeIfAbsent(variant.getProduct().getId(),
                k -> new ProductTotals(variant.getProduct().getName()));
                total.quantity+=line.quantity;
                total.amount = total.amount.add(line.unitPrice.multiply(BigDecimal.valueOf(line.quantity)));
            }
        }
        List<Map<String, Object>> days = new ArrayList<>();
        for (var e:daily.entrySet())days.add(Map.<String, Object>of("day", e.getKey(),
        "orders", e.getValue().orders,"revenue", e.getValue().revenue));
        List<Map<String, Object>> statusRows = new ArrayList<>();
        for (var e:states.entrySet())statusRows.add(Map.<String, Object>of("status", e.getKey(),
        "orders", e.getValue().orders,"amount", e.getValue().revenue));
        List<ProductTotals> ranked = new ArrayList<>(top.values());
        ranked.sort(Comparator.comparingLong((ProductTotals x) -> x.quantity).reversed().thenComparing(x -> x.product));
        List<Map<String, Object>> products = new ArrayList<>();
        for (int i = 0;i<Math.min(10, ranked.size());i++) {
            ProductTotals p = ranked.get(i);
            products.add(Map.<String, Object>of("product", p.product,"quantity", p.quantity,"total", p.amount));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("from", r.from().toString());
        out.put("to", r.to().toString());
        out.put("totalOrders", created.size());
        out.put("paidRevenue", paidRevenue);
        out.put("orderValue", orderValue);
        out.put("statusRows", statusRows);
        out.put("dailyRevenue", days);
        out.put("topProducts", products);
        out.put("definition","Doanh thu thực thu = đơn đã xác nhận PAID, theo ngày xác nhận; không coi đơn đặt là tiền đã nhận.");
        return out;
    }

    @Override

    // [S5-05] Nút Xuất Excel (.xlsx) | Tuấn
    public byte[] excel(Map<String, Object> data) throws Exception {

        try(var workbook = new XSSFWorkbook();var out = new ByteArrayOutputStream()){
            Sheet sheet = workbook.createSheet("Doanh thu theo ngay");
            int r = 0;
            Row head = sheet.createRow(r++);
            head.createCell(0).setCellValue("CYBERPHONE - BAO CAO DOANH THU");
            sheet.createRow(r++).createCell(0).setCellValue("Tu "+data.get("from")+" den "+data.get("to"));
            sheet.createRow(r++).createCell(0).setCellValue("Tong don hang: "+data.get("totalOrders"));
            sheet.createRow(r++).createCell(0).setCellValue("Gia tri don khong huy (VND): "+data.get("orderValue"));
            sheet.createRow(r++).createCell(0).setCellValue("Doanh thu da thu (VND): "+data.get("paidRevenue"));
            r++;
            Row cols = sheet.createRow(r++);
            for (int i = 0;i<3;i++)cols.createCell(i).setCellValue(new String[]{
                "Ngay da thanh toan","So don","Doanh thu (VND)"
            }
            [i]);
            @SuppressWarnings("unchecked") List<Map<String, Object>> rows = (List<Map<String, Object>>)data.get("dailyRevenue");
            for (var x:rows){
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(String.valueOf(x.get("day")));
                row.createCell(1).setCellValue(((Number)x.get("orders")).doubleValue());
                row.createCell(2).setCellValue(((Number)x.get("revenue")).doubleValue());
            }
            sheet.setColumnWidth(0, 6700);
            sheet.setColumnWidth(1, 5000);
            sheet.setColumnWidth(2, 6700);
            Sheet orders = workbook.createSheet("Trang thai don");
            Row oh = orders.createRow(0);
            oh.createCell(0).setCellValue("Trang thai");
            oh.createCell(1).setCellValue("So don");
            oh.createCell(2).setCellValue("Gia tri don (VND)");
            @SuppressWarnings("unchecked") List<Map<String, Object>> states = (List<Map<String, Object>>)data.get("statusRows");
            int i = 1;
            for (var row:states){
                Row v = orders.createRow(i++);
                v.createCell(0).setCellValue(String.valueOf(row.get("status")));
                v.createCell(1).setCellValue(((Number)row.get("orders")).doubleValue());
                v.createCell(2).setCellValue(((Number)row.get("amount")).doubleValue());
            }
            for (int c = 0;c<3;c++)orders.setColumnWidth(c, 6400);
            Sheet products = workbook.createSheet("San pham ban chay");
            Row ph = products.createRow(0);
            ph.createCell(0).setCellValue("San pham");
            ph.createCell(1).setCellValue("So luong");
            ph.createCell(2).setCellValue("Gia tri (VND)");
            @SuppressWarnings("unchecked") List<Map<String, Object>> tops = (List<Map<String, Object>>)data.get("topProducts");
            i = 1;
            for (var row:tops){
                Row v = products.createRow(i++);
                v.createCell(0).setCellValue(String.valueOf(row.get("product")));
                v.createCell(1).setCellValue(((Number)row.get("quantity")).doubleValue());
                v.createCell(2).setCellValue(((Number)row.get("total")).doubleValue());
            }
            products.setColumnWidth(0, 12000);
            products.setColumnWidth(1, 4300);
            products.setColumnWidth(2, 6800);
            workbook.write(out);
            return out.toByteArray();
        }
    }

    @Override

    // [S5-05] Nút Xuất PDF (.pdf) | Tuấn
    public byte[] pdf(Map<String, Object> data) throws Exception {
        File font = List.of("C:/Windows/Fonts/arial.ttf","C:/Windows/Fonts/tahoma.ttf",
        "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf")
        .stream().map(File::new).filter(File::isFile).findFirst()
        .orElseThrow(() -> new IllegalStateException("Thieu font Unicode (Arial/Tahoma/DejaVu)"));
        try(var doc = new PDDocument();var out = new ByteArrayOutputStream()){
            var textFont = PDType0Font.load(doc, font);
            List<String> lines = new ArrayList<>();
            lines.add("CYBERPHONE - BÁO CÁO DOANH THU");
            lines.add("Từ "+data.get("from")+" đến "+data.get("to"));
            lines.add("Tổng đơn hàng: "+data.get("totalOrders"));
            lines.add("Giá trị đơn chưa hủy: "+data.get("orderValue")+" VND");
            lines.add("Doanh thu xác nhận đã thu: "+data.get("paidRevenue")+" VND");
            lines.add("Ngày thanh toán | Số đơn | Doanh thu (VND)");
            @SuppressWarnings("unchecked") List<Map<String, Object>> rows = (List<Map<String, Object>>)data.get("dailyRevenue");
            for (var row:rows)lines.add(row.get("day")+" | "+row.get("orders")+" | "+row.get("revenue"));
            if (rows.isEmpty())lines.add("Không có dữ liệu thanh toán trong khoảng ngày này.");
            lines.add("---------------------");
            lines.add("TRẠNG THÁI ĐƠN HÀNG");
            @SuppressWarnings("unchecked") List<Map<String, Object>> states = (List<Map<String, Object>>)data.get("statusRows");
            for (var row:states)lines.add(row.get("status")+" | "+row.get("orders")+" đơn | "+row.get("amount")+" VND");
            lines.add("---------------------");
            lines.add("TOP SẢN PHẨM BÁN CHẠY");
            @SuppressWarnings("unchecked") List<Map<String, Object>> products = (List<Map<String, Object>>)data.get("topProducts");
            for (var row:products)lines.add(row.get("product")+" | "+row.get("quantity")+" chiếc | "+row.get("total")+" VND");
            lines.add("Ghi chú: chỉ tính đơn đã xác nhận PAID và chưa hủy trong doanh thu.");
            // Paginate at 35 rows so long date ranges never run beyond an A4 page.
            for (int offset = 0;offset<lines.size();offset+=35){
                PDPage page = new PDPage(PDRectangle.A4);
                doc.addPage(page);
                try(PDPageContentStream stream = new PDPageContentStream(doc, page)){
                    stream.beginText();
                    stream.setFont(textFont, 11);
                    stream.setLeading(19);
                    stream.newLineAtOffset(40, 790);
                    for (int i = offset;i<Math.min(offset+35, lines.size());i++){
                        String line = lines.get(i);
                        if (line.length()>95)line = line.substring(0, 95);
                        stream.showText(line);
                        stream.newLine();
                    }
                    stream.endText();
                }
            }
            doc.save(out);
            return out.toByteArray();
        }
    }

    // [S5-05] Xử lý chức năng Range của ManagerReport | Tuấn
    private record Range(LocalDate from, LocalDate to) {
    }

    private static final class Daily {
        long orders;
        BigDecimal revenue = BigDecimal.ZERO;
    }

    private static final class ProductTotals {
        final String product;
        long quantity;
        BigDecimal amount = BigDecimal.ZERO;
        ProductTotals(String product){
            this.product = product;
        }
    }
}
