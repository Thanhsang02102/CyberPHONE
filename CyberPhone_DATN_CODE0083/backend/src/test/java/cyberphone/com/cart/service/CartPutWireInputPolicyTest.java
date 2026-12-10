package cyberphone.com.cart.service;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** CODE0027 candidate: source test. JUnit runtime requires real Maven dependencies. */
class CartPutWireInputPolicyTest {
    private static void rejectType(String contentType) {
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                () -> CartPutWireInputPolicy.requireJsonContentType(contentType));
    }
    private static void rejectBytes(byte[] bytes) {
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                () -> CartPutWireInputPolicy.requireWellFormedUtf8(bytes));
    }
    @Test void permitsOnlyUtf8Json() {
        for (String contentType : new String[]{"application/json", "Application/JSON",
                "application/json; charset=UTF-8", "application/json;charset=\"utf-8\"",
                " application/json ; CHARSET = \"UTF-8\"\t"}) {
            CartPutWireInputPolicy.requireJsonContentType(contentType);
        }
        for (String rejected : new String[]{"", "text/plain", "application/merge-patch+json",
                "application/json; charset=latin1", "application/json; charset=UTF-8; boundary=x",
                "application/json, application/json", "application/json\r\nX: y",
                "application/json; charset=utf-8; charset=utf-8", "application/json\u2003"}) {
            rejectType(rejected);
        }
        rejectType(null);
    }
    @Test void rejectsInvalidUtf8AndBom() {
        rejectBytes(null);
        rejectBytes(new byte[0]);
        rejectBytes(new byte[SelfCartPutWireJsonDecoder.MAX_JSON_BYTES + 1]);
        rejectBytes(new byte[]{(byte)0xef,(byte)0xbb,(byte)0xbf,'{','}'});
        for (byte[] invalid : new byte[][]{{(byte)0x80},{(byte)0xc0,(byte)0xaf},
                {(byte)0xe0,(byte)0x80,(byte)0x80},
                {(byte)0xed,(byte)0xa0,(byte)0x80},
                {(byte)0xf4,(byte)0x90,(byte)0x80,(byte)0x80},
                {(byte)0xe2,(byte)0x82}}) rejectBytes(invalid);
        CartPutWireInputPolicy.requireWellFormedUtf8(
                "{\"quantity\":1}".getBytes(StandardCharsets.UTF_8));
    }
}
