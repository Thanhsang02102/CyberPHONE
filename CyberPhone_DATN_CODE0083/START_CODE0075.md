# MASTER PROMPT — TIẾP TỤC CODE0075 | CyberPhone_DATN

**Nguồn:** `CyberPhone_DATN_CODE0074.zip` hoặc `T1_CyberPhone_V36_HANDOFF_FULL_CODE0074_2026-11-21.zip`. Đọc `README.md`, `docs/CODE0074_BACKEND_SPRINT3_PART1.md`, `docs/CODE0074_SPRINT3_API_STATUS.csv`, hồ sơ QA trong FULL HANDOFF. **Không bắt đầu lại, không thay code bằng báo cáo.**

**Trạng thái:** Backend Sprint 3 (CODE0074 phần 1/2) có 11/25 REST method/path mapping source; Sprint 2 30/30 source mappings; frontend vẫn kế thừa CODE0073. Java package `cyberphone.com`, thư mục `restController`; DB DEV `Cyberphone_DATN`/TEST `Cyberphone_DATN_TEST`; JDK21, Spring Boot 3.5.16, Vue3, JWT RS256, session + CSRF + RBAC. SOURCE/TEST_STUB != Maven/SQL/HTTP runtime.

**CODE0074 đã làm:** Discount GET/POST/PATCH/Validate, sequence SQL DEV/TEST và migration không phá dữ liệu; POST checkout/preview read-only; staff order list/detail; Warehouse supplier/receipt/device/inventory GET. Test JVM policy Discount 21, discount service giả lập 18, warehouse giả lập 15; S2 guard 22; frontend Node 102; mutation 3 detected; Spring/SQL E2E chưa chạy.

**Đề xuất CODE0075:** 14 API Sprint3 còn thiếu, đặc biệt Orders/POS và Warehouse, phân loại writer/reader; giữ nguyên G3 Warehouse `PENDING_NOT_APPROVED`, G4 `NO-GO`, Cart PUT/DELETE DENY, Sprint6 UAT PENDING. Không tự bật transaction writers thiếu căn cứ; dùng negative case và test có bằng chứng. Sử dụng V15 và MasterPrompt v2.0 từ `reference/` làm tài liệu tham khảo, không thay thế source hiện hành. Không tự chuyển CODE0076 khi chưa phê duyệt.

**Bàn giao:** Xuất project ZIP gọn và FULL HANDOFF ZIP (giữ archive history, raw log, SHA/diff, test matrix, blocker, prompt). Báo cáo trong chat: Sprint, files, việc đã làm, test thật, giới hạn, kế hoạch CODE0076. Group reviewer Trí bắt buộc, PR của Trí cần reviewer độc lập.
