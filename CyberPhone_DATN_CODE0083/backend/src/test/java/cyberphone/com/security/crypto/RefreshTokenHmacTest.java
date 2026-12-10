package cyberphone.com.security.crypto;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

/** JUnit 5 source only: NOT_RUN until Maven/JUnit libraries are available. */
class RefreshTokenHmacTest {
    @Test void publishedRfc4231Vector() {
        byte[] key = new byte[131]; Arrays.fill(key, (byte) 0xaa);
        byte[] payload = "Test Using Larger Than Block-Size Key - Hash Key First"
                .getBytes(StandardCharsets.US_ASCII);
        assertEquals("60e431591ee0b67f0d8a26aacbf5b77f8e0bc6213728c5140546040f0ee37f54",
                RefreshTokenHmac.computeHex(key,payload));
    }
    @Test void keyedDigestNeverMatchesChangedToken() {
        byte[] key=new byte[32];Arrays.fill(key,(byte)3);
        String token="ey.header.payload.sig";
        String digest=RefreshTokenHmac.computeHex(key,token);
        assertTrue(RefreshTokenHmac.verify(key,token,digest));
        assertFalse(RefreshTokenHmac.verify(key,token+"x",digest));
    }
    @Test void wrongKeyAndMalformedDigestFailClosed() {
        byte[] k=new byte[32];Arrays.fill(k,(byte)1);
        byte[] other=new byte[32];Arrays.fill(other,(byte)2);
        String digest=RefreshTokenHmac.computeHex(k,"ey.header.sig");
        assertFalse(RefreshTokenHmac.verify(other,"ey.header.sig",digest));
        assertThrows(IllegalArgumentException.class,()->RefreshTokenHmac.verify(k,"ey.header.sig",digest.toUpperCase()));
    }
}
