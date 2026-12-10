package cyberphone.com.common;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.common.exception.*;
public class GlobalRestExceptionHandlerTest {
    @Test void usesReviewedPublicErrorCodeOnly() {
        var result=new GlobalRestExceptionHandler().handleBusiness(
                new BusinessException(ErrorCode.BUSINESS_CONFLICT, new RuntimeException("private secret")));
        assertEquals(409,result.getStatusCodeValue());
        assertEquals("BUSINESS_CONFLICT",result.getBody().error().code());
        assertFalse(result.getBody().toString().contains("private secret"));
    }
}
