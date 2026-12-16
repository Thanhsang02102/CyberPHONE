/**
 * Task: S1-06 | Trí
 */
package vn.cyberphone.common.util;


import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/** Centralized UTC timestamp source for persistent business events. */
public final class SharedUtcTime {
    // [S1-06] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    private SharedUtcTime() {
        // Utility class: no instances.
    }

    // [S1-06] Xử lý thành phần dùng chung của ứng dụng | Trí
    public static LocalDateTime nowUtc() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }
}
