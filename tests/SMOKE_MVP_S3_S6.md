# API smoke prompts – Sprint 3–6

1. Seed dev role/product và nhập stock bằng API Warehouse.
2. `POST /api/orders/checkout` với `Idempotency-Key: <random UUID>` và body:

```json
{"fullName":"Khách Demo","phone":"0912345678","address":"123 Đường thử nghiệm","fulfillment":"DELIVERY","paymentMethod":"COD","discountCode":null,"items":[{"variantId":1,"quantity":1}]}
```

3. Ghi `order.id`, `guestToken`. Gọi lại chính key/payload, kiểm `replayed=true`, cùng ID, không tăng `reserved_quantity`.
4. `GET /api/orders/guest/{id}` với header `X-Order-Token: <guestToken>`. Không được đưa token vào query string/access log.
5. SALES JWT `POST /api/staff/orders/{id}/status` body `{"action":"CONFIRM"}`, sau đó `PREPARE`; WAREHOUSE JWT `FULFILL`.
6. `GET /api/warehouse/stock` và `/api/warehouse/reconciliation`, kiểm stock/reserved/available.
7. `GET /api/admin/dashboard` với ADMIN/MANAGER JWT; kiểm không có CANCELLED trong estimatedRevenue.

Không dùng ID=1 nếu seed cho ra ID khác; không coi tài liệu này là log đã test.
