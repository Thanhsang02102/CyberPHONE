package cyberphone.com.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import cyberphone.com.cart.restController.SelfCartPutRestController;
import cyberphone.com.cart.service.SelfCartPutService;
import cyberphone.com.security.integration.AccessRequestGate;

/** Cart writes require CSRF and are still authenticated/authorized by the controller. */
@WebMvcTest(controllers=SelfCartPutRestController.class)
@Import(HttpSecurityBoundaryConfiguration.class)
class CartPutSecurityBoundaryMockMvcTest {
    @Autowired MockMvc mvc;
    @MockitoBean AccessRequestGate gate;
    @MockitoBean SelfCartPutService service;

    @Test void noCsrfRejected() throws Exception {
        mvc.perform(put("/api/v1/me/cart/items/50").contentType("application/json")
               .content("{\"quantity\":3}"))
            .andExpect(status().isForbidden());
        verifyNoInteractions(gate,service);
    }

    @Test void validCsrfReachesControllerAuthenticationGate() throws Exception {
        when(gate.evaluate(anyString(), any(Instant.class)))
                .thenReturn(new AccessRequestGate.Result(AccessRequestGate.Outcome.DENY_401,null));
        mvc.perform(put("/api/v1/me/cart/items/50").with(csrf())
               .header("Authorization","Bearer invalid-token")
               .contentType("application/json").content("{\"quantity\":3}"))
            .andExpect(status().isUnauthorized());
        verify(gate).evaluate(anyString(), any(Instant.class));
        verifyNoInteractions(service);
    }
}
