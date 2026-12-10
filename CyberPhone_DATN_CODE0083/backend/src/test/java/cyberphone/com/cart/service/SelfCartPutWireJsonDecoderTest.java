package cyberphone.com.cart.service;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** CODE0026: REAL Jackson parser tests pending Maven dependency resolution. */
class SelfCartPutWireJsonDecoderTest {
    private static int read(String json) {
        return SelfCartPutWireJsonDecoder.decode(json.getBytes(StandardCharsets.UTF_8)).quantity();
    }
    private static void invalid(String json) {
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class, () -> read(json));
    }
    @Test void acceptsCanonicalJsonAndWhitespace() {
        assertEquals(1, read("{\"quantity\":1}"));
        assertEquals(20, read(" \n { \"quantity\" : 20 } \t"));
    }
    @Test void rejectsDuplicateKeysIncludingEscapedEquivalent() {
        invalid("{\"quantity\":1,\"quantity\":2}");
        invalid("{\"quantity\":1,\"quan\\u0074ity\":2}");
    }
    @Test void rejectsExtraKeysInvalidTypesAndTrailingPayloads() {
        for (String bad : new String[] {
                "{}", "[]", "null", "true", "{\"quantity\":null}",
                "{\"quantity\":1,\"price\":0}", "{\"quantity\":\"1\"}",
                "{\"quantity\":1.0}", "{\"quantity\":1e0}",
                "{\"quantity\":true}", "{\"quantity\":0}",
                "{\"quantity\":21}", "{\"quantity\":9223372036854775808}",
                "{\"quantity\":1}{}", "{\"Quantity\":1}", "{bad}",
        }) invalid(bad);
    }
    @Test void rejectsNullEmptyAndOversizedBytePayloads() {
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                () -> SelfCartPutWireJsonDecoder.decode(null));
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                () -> SelfCartPutWireJsonDecoder.decode(new byte[0]));
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                () -> SelfCartPutWireJsonDecoder.decode(new byte[SelfCartPutWireJsonDecoder.MAX_JSON_BYTES+1]));
    }
    @Test void rejectsMalformedWireUtf8BeforeJsonParsing() {
        for (byte[] raw : new byte[][]{
                {(byte)0x80}, {(byte)0xc0, (byte)0xaf},
                {(byte)0xed, (byte)0xa0, (byte)0x80},
                {(byte)0xef, (byte)0xbb, (byte)0xbf, '{', '}'},
                {(byte)0xe2, (byte)0x82}
        }) {
            assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                    () -> SelfCartPutWireJsonDecoder.decode(raw));
        }
    }
}
