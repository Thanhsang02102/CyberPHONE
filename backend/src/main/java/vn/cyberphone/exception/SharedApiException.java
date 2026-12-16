/**
 * Task: S1-09 | Tuấn
 */
package vn.cyberphone.exception;

import org.springframework.http.HttpStatus;
public class SharedApiException extends RuntimeException {

    private final HttpStatus status;

    // [S1-09] Tạo ngoại lệ nghiệp vụ kèm mã HTTP để ControllerAdvice xử lý | Tuấn
    public SharedApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    // [S1-09] Trả mã HTTP của lỗi nghiệp vụ | Tuấn
    public HttpStatus status() {
        return status;
    }
}
