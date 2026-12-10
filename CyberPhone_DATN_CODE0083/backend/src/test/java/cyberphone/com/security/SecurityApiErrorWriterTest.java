package cyberphone.com.security;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.common.exception.ErrorCode;
/** SecurityFilterChain wiring and HTTP runtime tests still NOT_RUN. */
public class SecurityApiErrorWriterTest {
    @Test void typedSecurityCodesNeverUseBusinessStatuses() {
        assertEquals(401, ErrorCode.AUTHENTICATION_REQUIRED.httpStatus());
        assertEquals(403, ErrorCode.ACCESS_DENIED.httpStatus());
    }
}
