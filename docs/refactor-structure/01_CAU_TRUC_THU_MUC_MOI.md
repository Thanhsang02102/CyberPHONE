# 01 — Cấu trúc thư mục mới

## Backend

```text
backend/src/main/java/vn/cyberphone/
├── account/       # auth, hồ sơ, khách hàng quản trị, user/role/permission, password reset
├── catalog/       # category/product/variant/specification/image và API tương ứng
├── discount/      # discount và discount-variant
├── favorite/      # favorite và review (review/favorite cùng nhóm tương tác khách hàng)
├── order/         # checkout, order, lịch sử trạng thái, idempotency/mutex
├── payment/       # lịch sử và xác nhận thanh toán
├── warehouse/     # supplier, receipt/issue, inventory, device/IMEI
├── chat/          # hội thoại/tin nhắn và hỗ trợ
├── report/        # dashboard, thống kê, report/export
├── common/        # UTC utility và endpoint diagnostic tổng hợp
├── config/        # DevAdminBootstrap hiện có
├── security/      # JWT, filter, permission guard, security config
└── exception/     # exception và global handler
```

Các module nghiệp vụ giữ cấu trúc con `dto`, `entity`, `repository`, `restController`, `service/impl` khi loại file đó tồn tại. Giữ nguyên cách viết package hiện hữu `restController` để không thêm đổi tên không cần thiết. Ứng dụng gốc vẫn ở `vn.cyberphone.CyberPhoneApplication`, do đó component/repository/entity scan mặc định vẫn bao phủ package con.

### Quyết định phân nhóm cụ thể

- `account`: User, Customer, Role, Permission, RolePermission/Audit, password reset, đăng nhập/hồ sơ/quản lý account.
- `catalog`: category, product, variant, image, specification; kể cả service sản phẩm public/admin.
- `discount`: Discount, DiscountVariant, API quản trị và khuyến mãi sản phẩm.
- `favorite`: favorite và review/moderation/statistics vì cùng là tương tác sản phẩm; tên nghiệp vụ giữ nguyên.
- `order`: checkout, đơn hàng, lịch sử trạng thái, mutex/idempotency.
- `payment`: payment history, danh sách/xác nhận thanh toán, payment information.
- `warehouse`: supplier, stock receipt/issue, inventory, device assignment và reconciliation.
- `chat`: chat khách hàng và hỗ trợ nhân viên.
- `report`: dashboard/report và thống kê đơn hàng tổng hợp.
- `common`: `SharedUtcTime` và `AdminDiagnosticsRestController`, vì endpoint diagnostic tập hợp report/order/catalog/warehouse thay vì sở hữu nghiệp vụ riêng.

## Frontend

```text
frontend/src/
├── modules/
│   ├── account/      # login/register/reset/profile/customer/permission management
│   ├── cart/         # cart view và store duy nhất
│   ├── catalog/      # storefront catalog/detail và product/category management
│   ├── favorite/     # danh sách yêu thích
│   ├── management/   # AdminFeatures tổng hợp nhiều tab/query tab
│   ├── order/        # checkout/order history/detail/staff order workflow
│   ├── payment/      # management payment
│   ├── report/       # dashboard/report
│   └── warehouse/    # management inventory workflow
├── shared/
│   ├── assets/       # management.css
│   ├── components/   # chat widget, table helpers/status
│   ├── layouts/      # ManagementLayout
│   ├── services/     # API Axios client, session và adapters duy nhất
│   └── utils/        # print documents
├── router/index.js
├── App.vue
├── main.js
└── style.css
```

Không có module `discount`/`chat` riêng cho view vì các chức năng hiện tại được tích hợp trong `AdminFeatures.vue` (tab) hoặc `ProductDetail.vue`/`ChatWidget.vue`; không tạo thư mục rỗng. Payment QR hiển thị trong trang order detail nên không có trang payment riêng để chuyển.

## Ranh giới API và dữ liệu

- Router URL, route name/meta/guard, route params/query và component logic được giữ nguyên; chỉ đường dẫn import đổi.
- API base URL, Axios interceptors, `sessionStorage` key (`cyberphone_token`, `cyberphone_user`), hành vi 401, request headers, tên adapter/hàm và return values không thay đổi.
- Store cart/promotion vẫn chỉ có một singleton; `localStorage` keys và cơ chế lưu không đổi.
- Không thay đổi backend endpoint/HTTP method/request-response, phân quyền, entity mappings, SQL hay schema.
