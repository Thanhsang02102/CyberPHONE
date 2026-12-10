package cyberphone.com.order.service;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.order.dto.CheckoutWireRequest;

/** Maven/Jackson runtime test source, NOT_EXECUTED in CODE0033 offline. */
class CheckoutWireJsonDecoderTest {
    private static final String OK="""
        {"idempotencyKey":"ABCD1234EFGH5678","fulfillmentMethod":"DELIVERY",
         "paymentMethod":"COD","recipientName":"Nguyễn Văn A","recipientPhone":"0912345678",
         "deliveryAddress":"12 Nguyễn Huệ, Quận 1","couponCode":null,
         "shippingQuoteRef":null,"currency":"VND",
         "cartLines":[{"variantId":7,"quantity":2},{"variantId":3,"quantity":1}]}
        """;
    private static CheckoutWireRequest decode(String json) {
        return CheckoutWireJsonDecoder.decode("application/json",json.getBytes(StandardCharsets.UTF_8));
    }
    @Test void canonicalValidJson() {
        CheckoutWireRequest r=decode(OK);
        assertEquals("ABCD1234EFGH5678",r.idempotencyKey());
        assertEquals(3L,r.intent().cartLines().get(0).variantId());
        assertEquals("22e5faee715271b1079d890dff3bddd864d52b60f5c12dd12ba560ae80bd6ee3",
                CheckoutFingerprintPolicy.sha256(r.intent()));
    }
    @Test void absentOptionalAndPickup() {
        CheckoutWireRequest r=decode("""
            {"idempotencyKey":"ABCDEFGHIJKLMNOP","fulfillmentMethod":"PICKUP","paymentMethod":"QR",
             "recipientName":"Lê Bình","recipientPhone":"0912345678","currency":"VND",
             "cartLines":[{"quantity":1,"variantId":9}]}
            """);
        assertNull(r.intent().deliveryAddress());
        assertNull(r.intent().shippingQuoteRef());
    }
    @Test void rejectStrictPayloadFailures() {
        String[] invalid={
            OK+"{}", OK.replace("\"currency\":\"VND\"","\"currency\":\"VND\",\"currency\":\"VND\""),
            OK.replace("\"currency\":\"VND\"","\"unknownField\":true,\"currency\":\"VND\""),
            OK.replace("\"variantId\":7","\"variantId\":7.0"),
            OK.replace("\"quantity\":2","\"quantity\":2.0"),
            OK.replace("\"quantity\":2","\"quantity\":\"2\""),
            OK.replace("\"quantity\":2","\"quantity\":2,\"quantity\":2"),
            OK.replace("\"variantId\":7","\"variantId\":9223372036854775808"),
            OK.replace("\"cartLines\":[","\"cartLines\":null,\"ignored\":["),
            OK.replace("\"paymentMethod\":\"COD\"","\"paymentMethod\":\"PAID\""),
            OK.replace("\"cartLines\":[{\"variantId\":7,\"quantity\":2},{\"variantId\":3,\"quantity\":1}]",
                    "\"cartLines\":[]"),
            OK.replace("\"cartLines\":[{\"variantId\":7,\"quantity\":2},{\"variantId\":3,\"quantity\":1}]",
                    "\"cartLines\":[{\"variantId\":7,\"quantity\":2},{\"variantId\":7,\"quantity\":1}]"),
            OK.replace("\"idempotencyKey\":\"ABCD1234EFGH5678\",", ""),
            OK.replace("\"recipientName\":\"Nguyễn Văn A\"","\"recipientName\":null"),
            OK.replace("\"currency\":\"VND\"","\"currency\":\"USD\""),
            OK.replace("\"paymentMethod\":\"COD\"","\"paymentMethod\":{\"evil\":\"COD\"}")
        };
        for (String payload:invalid) assertThrows(CheckoutWireInputPolicy.InvalidRequest.class,()->decode(payload),payload);
    }
    @Test void rejectBadUtf8OrMediaType() {
        assertThrows(CheckoutWireInputPolicy.InvalidRequest.class,
                ()->CheckoutWireJsonDecoder.decode("text/plain",OK.getBytes(StandardCharsets.UTF_8)));
        assertThrows(CheckoutWireInputPolicy.InvalidRequest.class,
                ()->CheckoutWireJsonDecoder.decode("application/json",new byte[]{(byte)0xc3,0x28}));
    }
}
