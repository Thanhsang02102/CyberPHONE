/**
 * Task: S1-09 | Tuấn
 */
package vn.cyberphone.exception;


import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
@RestControllerAdvice
public class SharedGlobalExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(SharedGlobalExceptionHandler.class);

    public record ErrorBody(
    String code,
    String message,
    Object details,
    Instant timestamp
    ) {
    }

    // [S1-09] Chuẩn hóa nội dung lỗi JSON cho frontend | Tuấn
    private ResponseEntity<ErrorBody> response(
    HttpStatus status,
    String message,
    Object details) {

        return ResponseEntity
        .status(status)
        .body(new ErrorBody(
        status.name(),
        message,
        details,
        Instant.now()
        ));
    }

    // [S1-09] Trả lỗi nghiệp vụ do ServiceImpl phát sinh | Tuấn
    @ExceptionHandler(SharedApiException.class)

    public ResponseEntity<ErrorBody> business(SharedApiException ex) {
        return response(
        ex.status(),
        ex.getMessage(),
        null
        );
    }

    // [S1-09] Trả lỗi dữ liệu nhập form không hợp lệ | Tuấn
    @ExceptionHandler(MethodArgumentNotValidException.class)

    public ResponseEntity<ErrorBody> invalid(
    MethodArgumentNotValidException ex) {

        var errors = ex.getBindingResult()
        .getFieldErrors()
        .stream()
        .collect(java.util.stream.Collectors.toMap(
        e -> e.getField(),
        e -> e.getDefaultMessage(),
        (a, b) -> a + "; " + b
        ));

        return response(
        HttpStatus.BAD_REQUEST,
        "Dữ liệu không hợp lệ",
        errors
        );
    }

    // [S1-09] Trả lỗi tham số URL hoặc request không hợp lệ | Tuấn
    @ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        ConstraintViolationException.class,
        MissingServletRequestParameterException.class
    }
    )

    public ResponseEntity<ErrorBody> badInput(Exception ex) {
        return response(
        HttpStatus.BAD_REQUEST,
        "Tham số không hợp lệ",
        null
        );
    }

    // [S1-09] Báo dữ liệu trùng hoặc vi phạm ràng buộc database | Tuấn
    @ExceptionHandler(DataIntegrityViolationException.class)

    public ResponseEntity<ErrorBody> duplicate(
    DataIntegrityViolationException ex) {

        return response(
        HttpStatus.CONFLICT,
        "Dữ liệu trùng hoặc vi phạm ràng buộc",
        null
        );
    }

    // [S1-09] Trả mã tra cứu lỗi 500; ghi chi tiết vào backend log | Tuấn
    @ExceptionHandler(Exception.class)

    public ResponseEntity<ErrorBody> unexpected(Exception ex, HttpServletRequest request) {
        // Không trả chi tiết SQL/JPA ra frontend; mã tra cứu dùng để tìm log backend.
        String trace = java.util.UUID.randomUUID().toString().substring(0, 8);
        LOG.error("CyberPhone API failure [ref={}] method={} path={}",
        trace, request.getMethod(), request.getRequestURI(), ex);
        return response(HttpStatus.INTERNAL_SERVER_ERROR,
        "Lỗi máy chủ (mã " + trace + "). Xem backend console để xác định nguyên nhân.", null);
    }
}
