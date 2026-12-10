package cyberphone.com.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import cyberphone.com.account.restController.MeProfileRestController;
import cyberphone.com.account.service.MeProfileService;
import cyberphone.com.security.integration.AccessRequestGate;

/** CODE0013: ACTUAL Spring MVC/Security JUnit candidate; NOT_RUN offline.
 * Must run using Maven + Spring Security real dependencies, separately from
 * JDK-only policy probes. Protected routes delegate JWT/DB authorization to controllers. */
@WebMvcTest(controllers = MeProfileRestController.class)
@Import(HttpSecurityBoundaryConfiguration.class)
class HttpSecurityBoundaryMockMvcTest {
    @Autowired MockMvc mvc;
    @MockitoBean AccessRequestGate access;
    @MockitoBean MeProfileService profiles;

    @Test void missingBearerDeniedInsideMeController() throws Exception {
        mvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
        verifyNoInteractions(access, profiles);
    }

    @Test void validBearerMayReadOnlyItsProfile() throws Exception {
        var principal = new AccessRequestGate.Principal(7L, UUID.fromString("11111111-1111-4111-8111-111111111111"));
        when(access.evaluate(eq("fixture-token"), any(Instant.class)))
                .thenReturn(new AccessRequestGate.Result(AccessRequestGate.Outcome.ELIGIBLE_FOR_RBAC,principal));
        when(profiles.getForVerifiedSelf(principal))
                .thenReturn(new MeProfileService.ProfileData("7","owner","owner@example.test","Owner",null,List.of("CUSTOMER")));
        mvc.perform(get("/api/v1/me").header("Authorization","Bearer fixture-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("7"))
                .andExpect(jsonPath("$.data.roles[0]").value("CUSTOMER"));
    }

    @Test void adminRouteIsAllowlistedForItsControllerAuthorizationGate() throws Exception {
        // The MVC slice contains only MeProfileRestController, so allowlisting reaches MVC and returns 404.
        // The full admin controller independently requires a signed token and the current ADMIN role.
        mvc.perform(get("/api/v1/admin/users")).andExpect(status().isNotFound());
    }

    @Test void unimplementedLoginIsClosed() throws Exception {
        mvc.perform(post("/api/v1/auth/login")).andExpect(status().isForbidden());
    }

    @Test void patchMeIsClosedAndCsrfNotBypassed() throws Exception {
        mvc.perform(patch("/api/v1/me")).andExpect(status().isForbidden());
    }

    @Test void publicCatalogIsAllowlistedButNotMappedInMeOnlyMvcSlice() throws Exception {
        // This @WebMvcTest loads only MeProfileRestController, not the catalog controller.
        // Security PERMITS GET /api/v1/products. The MVC slice therefore returns 404,
        // not 403. A full application-context test must separately verify catalog HTTP.
        mvc.perform(get("/api/v1/products")).andExpect(status().isNotFound());
    }
}
