/**
 * Task: S3-03 | Dũng
 */
package vn.cyberphone.order.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.account.entity.Customer;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.repository.CustomerProfileRepository;
import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.discount.entity.Discount;
import vn.cyberphone.discount.entity.DiscountVariant;
import vn.cyberphone.discount.repository.AdminDiscountRepository;
import vn.cyberphone.discount.repository.AdminDiscountVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.dto.OrderDtos.CheckoutRequest;
import vn.cyberphone.order.dto.OrderDtos;
import vn.cyberphone.order.entity.CheckoutIdempotency;
import vn.cyberphone.order.entity.CheckoutMutex;
import vn.cyberphone.order.entity.OrderDetail;
import vn.cyberphone.order.entity.OrderStatusHistory;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.CustomerCheckoutIdempotencyRepository;
import vn.cyberphone.order.repository.CustomerCheckoutMutexRepository;
import vn.cyberphone.order.repository.SaleOrderDetailRepository;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.order.repository.SaleOrderStatusHistoryRepository;
import vn.cyberphone.order.service.CustomerCheckoutService;
import vn.cyberphone.order.service.SaleOrderService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CustomerCheckoutServiceImpl implements CustomerCheckoutService {
    private final CustomerCheckoutMutexRepository checkoutMutex;
    private final CustomerCheckoutIdempotencyRepository idempotency;
    private final CustomerProfileRepository customers;
    private final AdminUserRepository users;
    private final AdminDiscountRepository discounts;
    private final AdminDiscountVariantRepository discountVariants;
    private final AdminProductVariantRepository variants;
    private final SaleOrderRepository orders;
    private final SaleOrderDetailRepository orderDetails;
    private final SaleOrderStatusHistoryRepository histories;
    private final SaleOrderService orderReader;
    private final byte[] tokenSecret;

    // [S3-03] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Dũng
    public CustomerCheckoutServiceImpl(CustomerCheckoutMutexRepository checkoutMutex, CustomerCheckoutIdempotencyRepository idempotency, CustomerProfileRepository customers, AdminUserRepository users, AdminDiscountRepository discounts, AdminDiscountVariantRepository discountVariants, AdminProductVariantRepository variants, SaleOrderRepository orders, SaleOrderDetailRepository orderDetails, SaleOrderStatusHistoryRepository histories, SaleOrderService orderReader, @Value("${cyberphone.jwt-secret-base64}") String secret) {
        this.checkoutMutex = checkoutMutex;
        this.idempotency = idempotency;
        this.customers = customers;
        this.users = users;
        this.discounts = discounts;
        this.discountVariants = discountVariants;
        this.variants = variants;
        this.orders = orders;
        this.orderDetails = orderDetails;
        this.histories = histories;
        this.orderReader = orderReader;
        this.tokenSecret = secret.isBlank() ? new byte[0] : Base64.getDecoder().decode(secret);
    }

    // [S3-03] Kiểm tra dữ liệu giỏ hàng/đặt hàng | Dũng
    private static SharedApiException invalid(String text) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, text);
    }

    // [S3-04] Báo lỗi đặt hàng trùng hoặc tranh chấp tồn | Dũng
    private static SharedApiException conflict(String text) {
        return new SharedApiException(HttpStatus.CONFLICT, text);
    }

    // [S3-04] Tạo dấu vân tay yêu cầu chống gửi trùng | Dũng
    public static String sha256(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        }
        catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    // [S3-03] Sinh mã truy cập đơn khách | Dũng
    private String guestToken(String key) {
        if (tokenSecret.length < 32) throw new IllegalStateException("JWT secret is required");
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(tokenSecret,"HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(
            mac.doFinal(("cyberphone-guest-order:v1:" + key).getBytes(StandardCharsets.UTF_8)));
        }
        catch (Exception ex) {
            throw new IllegalStateException("Cannot generate guest token", ex);
        }
    }

    // [S3-04] Kiểm tra yêu cầu checkout gửi trùng | Dũng
    private static String requestHash(OrderDtos.CheckoutRequest req, Long userId,
    SortedMap<Long, Integer> lines) {
        return sha256(String.join("|", Arrays.asList(
        String.valueOf(userId), req.fullName().trim(), req.phone().trim(),
        Objects.toString(req.address(),"").trim(), req.fulfillment(), req.paymentMethod(),
        Objects.toString(req.discountCode(),"").trim().toUpperCase(Locale.ROOT), lines.toString())));
    }

    // [S3-03] Nút Đặt hàng: kiểm tra giỏ SKU và phương thức nhận | Dũng
    private SortedMap<Long, Integer> validateBasket(OrderDtos.CheckoutRequest req, String key) {
        if (req == null || key == null || !key.matches("[A-Za-z0-9_-]{16,100}"))
        throw invalid("Thiếu Idempotency-Key hợp lệ (16–100 ký tự)");
        if (req.fullName() == null || req.fullName().isBlank() || req.phone() == null)
        throw invalid("Thiếu tên hoặc số điện thoại");
        String digits = req.phone().replaceAll("\\D", "");
        if (digits.length() < 8 || digits.length() > 15) throw invalid("Số điện thoại cần 8–15 chữ số");
        if (req.paymentMethod()==null || !Set.of("COD","BANK_TRANSFER").contains(req.paymentMethod()))
        throw invalid("Chỉ hỗ trợ COD hoặc chuyển khoản thủ công");
        if (req.fulfillment()==null || !Set.of("DELIVERY","PICKUP").contains(req.fulfillment()))
        throw invalid("Hình thức nhận hàng không hợp lệ");
        if ("DELIVERY".equals(req.fulfillment()) && (req.address()==null || req.address().isBlank()))
        throw invalid("Giao hàng yêu cầu địa chỉ");
        if (req.items()==null) throw invalid("Giỏ hàng trống");
        SortedMap<Long, Integer> basket = new TreeMap<>();
        for (var line : req.items()) {
            if (line==null || line.variantId()==null || line.quantity()<1)
            throw invalid("Sản phẩm hoặc số lượng không hợp lệ");
            long count = (long)basket.getOrDefault(line.variantId(), 0)+line.quantity();
            if (count>100) throw invalid("Tối đa 100 sản phẩm mỗi SKU");
            basket.put(line.variantId(), (int)count);
        }
        if (basket.isEmpty()) throw invalid("Giỏ hàng trống");
        return basket;
    }

    @Override
    @Transactional

    // [S3-03] Nút Đặt hàng COD/QR, giữ tồn và tạo đơn | Dũng
    public Map<String, Object> checkout(OrderDtos.CheckoutRequest request, String idempotencyKey, Long userId) {
        if (userId == null) throw new SharedApiException(HttpStatus.UNAUTHORIZED,
        "Vui lòng đăng nhập hoặc đăng ký trước khi đặt hàng");
        SortedMap<Long, Integer> basket = validateBasket(request, idempotencyKey);
        String key = idempotencyKey.toLowerCase(Locale.ROOT);
        String fingerprint = requestHash(request, userId, basket);

        // Deliberate throughput tradeoff: one DB row serializes all checkouts,
        // preventing same-key concurrent inserts without relying on a missing-key gap lock.

        checkoutMutex.findLockedById(1).orElseThrow(() ->         new IllegalStateException("CheckoutMutex row missing. Run database/00_SETUP_ALL_DEV.sql"));
        Optional<CheckoutIdempotency> previous = idempotency.findById(key);
        if (previous.isPresent()) {
            if (!fingerprint.equals(previous.get().requestHash))
            throw conflict("Idempotency-Key đã được sử dụng cho nội dung khác");
            return checkoutResponse(previous.get().orderId,
            userId == null ? guestToken(key) : null, true);
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        List<CheckedLine> checked = new ArrayList<>();
        for (var entry : basket.entrySet()) {
            long variantId = entry.getKey();
            ProductVariant variant = variants.findById(variantId)
            .orElseThrow(() -> conflict("Không tìm thấy SKU: " + variantId));
            if (!"ACTIVE".equals(variant.status) || !variant.getProduct().isActive() || !variant.getProduct().getCategory().isActive())
            throw conflict("Sản phẩm/SKU không còn kinh doanh: " + variantId);
            // SQL Server atomic conditional update through a Spring Data JPA repository.

            if (variants.reserveAvailable(variantId, entry.getValue()) != 1)
            throw conflict("Không đủ tồn khả dụng cho SKU " + variantId);
            checked.add(new CheckedLine(variant, entry.getValue(), variant.getProduct().getName()));
            subtotal = subtotal.add(variant.price.multiply(BigDecimal.valueOf(entry.getValue())));
        }

        Discount discount = null;
        BigDecimal discountValue = BigDecimal.ZERO;

        if (request.discountCode()!=null && !request.discountCode().isBlank()) {
            discount = discounts.findByCodeIgnoreCase(request.discountCode().trim())
            .orElseThrow(() -> invalid("Mã giảm giá không tồn tại hoặc hết hạn"));
            LocalDateTime now = nowUtc();
            if (discount.startDate.isAfter(now) || discount.endDate.isBefore(now))
            throw invalid("Mã giảm giá không tồn tại hoặc hết hạn");
            BigDecimal eligibleSubtotal = subtotal;
            if ("VARIANT".equals(discount.scope)) {
                Set<Long> allowed = new HashSet<>();
                for (DiscountVariant link:discountVariants.findByDiscountId(discount.id))
                allowed.add(link.productVariantId);
                eligibleSubtotal = BigDecimal.ZERO;
                for (CheckedLine line:checked) {
                    if (allowed.contains(line.variant.id))
                    eligibleSubtotal = eligibleSubtotal.add(line.variant.price.multiply(BigDecimal.valueOf(line.quantity)));
                }
                if (eligibleSubtotal.signum()==0)
                throw invalid("Mã giảm giá này không áp dụng cho SKU trong giỏ hàng");
            }
            else if (!"ORDER".equals(discount.scope)) {
                throw invalid("Phạm vi mã giảm giá không hợp lệ");
            }
            discountValue = "PERCENT".equals(discount.discountType)
            ? eligibleSubtotal.multiply(discount.discountValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
            : discount.discountValue;
            discountValue = discountValue.min(eligibleSubtotal);
            if (discount.maxDiscountAmount != null) discountValue = discountValue.min(discount.maxDiscountAmount);
            discountValue = discountValue.min(subtotal);
        }

        Customer customer = userId == null ? null : customers.findByUserId(userId).orElse(null);
        if (customer == null) {
            customer = new Customer();
            if (userId != null) customer.user = users.getReferenceById(userId);
            customer.fullName = request.fullName().trim();
            customer.phone = request.phone().trim();
            customer.address = request.address();
            customers.saveAndFlush(customer);
        }
        else {
            customer.fullName = request.fullName().trim();
            customer.phone = request.phone().trim();
            if (request.address() != null && !request.address().isBlank())
            customer.address = request.address().trim();
            customers.saveAndFlush(customer);
        }

        // Fill only missing identity details after quick registration.
        // Ordering for someone else must not overwrite an existing verified contact profile.
        if (userId != null) {
            users.findById(userId).ifPresent(account -> {
                if (account.phone == null || account.phone.isBlank()) {
                    account.phone = request.phone().trim();
                    if (account.fullName == null || account.fullName.equals(account.username))
                    account.fullName = request.fullName().trim();
                    users.save(account);
                }
            }
            );
        }

        String token = userId == null ? guestToken(key) : null;
        SalesOrder order = new SalesOrder();
        order.customerId = customer.id;
        order.createdByUserId = userId;
        order.discountId = discount == null ? null : discount.id;
        order.contactName = request.fullName().trim();
        order.contactPhone = request.phone().trim();
        order.shippingAddress = "PICKUP".equals(request.fulfillment()) ? null : request.address().trim();
        order.fulfillmentMethod = request.fulfillment();
        order.paymentMethod = request.paymentMethod();
        order.status = "PENDING";
        order.paymentStatus = "UNPAID";
        order.subtotal = subtotal;
        order.orderDiscountTotal = discountValue;
        order.shippingFee = shippingFee(request.fulfillment());
        order.totalAmount = subtotal.subtract(discountValue).add(order.shippingFee);
        order.guestAccessHash = token == null ? null : sha256(token);
        order.createdAt = nowUtc();

        orders.saveAndFlush(order);

        for (CheckedLine item : checked) {
            OrderDetail line = new OrderDetail();
            line.orderId = order.id;
            line.productVariantId = item.variant.id;
            line.unitPrice = item.variant.price;
            line.quantity = item.quantity;
            line.snapshotSku = item.variant.sku;
            line.snapshotProductName = item.productName;
            orderDetails.save(line);
        }
        orderDetails.flush();
        recordHistory(order.id, null,"PENDING", userId,"Khách đặt hàng");
        CheckoutIdempotency dedupe = new CheckoutIdempotency();
        dedupe.requestKey = key;
        dedupe.requestHash = fingerprint;
        dedupe.orderId = order.id;
        dedupe.createdAt = nowUtc();
        idempotency.saveAndFlush(dedupe);
        return checkoutResponse(order.id, token, false);
    }

    // [S3-07] Tính phí giao hàng tại trang Thanh toán | Dũng
    private static BigDecimal shippingFee(String fulfillment) {
        return "DELIVERY".equals(fulfillment) ? BigDecimal.valueOf(30000) : BigDecimal.ZERO;
    }

    // [S3-03] Phản hồi cho trang Đặt hàng thành công | Dũng
    private Map<String, Object> checkoutResponse(long id, String token, boolean replayed) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("order", orderReader.snapshot(id));
        response.put("guestToken", token);
        response.put("replayed", replayed);
        return response;
    }

    // [S3-03] Xử lý chức năng CheckedLine của CustomerCheckout | Dũng
    private record CheckedLine(ProductVariant variant, int quantity, String productName) {
    }

    // [S3-03] Lưu lịch sử trạng thái PENDING khi khách đặt hàng | Dũng
    private void recordHistory(long orderId, String from, String to, Long actor, String note) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.orderId = orderId;
        history.fromStatus = from;
        history.toStatus = to;
        history.changedByUserId = actor;
        history.note = note;
        history.changedAt = nowUtc();
        histories.save(history);
    }
}
