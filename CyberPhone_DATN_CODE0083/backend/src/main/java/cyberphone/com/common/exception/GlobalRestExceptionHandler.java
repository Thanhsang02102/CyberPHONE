package cyberphone.com.common.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import cyberphone.com.common.dto.ApiErrorResponse;

/** CODE0038 candidate: typed errors + Bean Validation/framework decoding failures only.
 * NOT a catch-all; existing Controller-local response contracts are intentionally untouched.
 * SecurityFilterChain authentication and authorization failures require their OWN entrypoint/
 * access-denied handler; they do not reliably pass through MVC exception advice.
 */
@RestControllerAdvice
public class GlobalRestExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(BusinessException error) {
        return respond(error.errorCode());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleBeanValidation(MethodArgumentNotValidException ignored) {
        return respond(ErrorCode.VALIDATION_FAILED);
    }
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraint(ConstraintViolationException ignored) {
        return respond(ErrorCode.VALIDATION_FAILED);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleMalformedBody(HttpMessageNotReadableException ignored) {
        return respond(ErrorCode.INVALID_REQUEST);
    }
    /** Unique/FK/check constraints may fail at flush. Do not leak SQL text to clients. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleIntegrity(DataIntegrityViolationException ignored) {
        return ResponseEntity.status(409).body(ApiErrorResponse.from(ErrorCode.BUSINESS_CONFLICT));
    }
    private static ResponseEntity<ApiErrorResponse> respond(ErrorCode code) {
        return ResponseEntity.status(code.httpStatus()).body(ApiErrorResponse.from(code));
    }
}
