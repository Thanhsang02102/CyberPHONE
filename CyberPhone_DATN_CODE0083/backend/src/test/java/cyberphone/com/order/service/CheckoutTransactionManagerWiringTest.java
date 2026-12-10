package cyberphone.com.order.service;

import jakarta.persistence.EntityManagerFactory;
import java.lang.reflect.Method;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import cyberphone.com.config.MeCandidateWiring;
import cyberphone.com.order.dto.CheckoutWireRequest;
import cyberphone.com.order.service.impl.CheckoutAtomicSubmitServiceImpl;
import cyberphone.com.security.integration.AccessRequestGate;
import static org.junit.jupiter.api.Assertions.*;

/** Compiles offline; real JUnit/Spring proxy execution still NOT_RUN. */
class CheckoutTransactionManagerWiringTest {
    @Test void namedManagerMatchesOuterBoundaryAndSubmit() throws Exception {
        Method submit = CheckoutAtomicSubmitServiceImpl.class.getDeclaredMethod(
                "submit", AccessRequestGate.Principal.class, CheckoutWireRequest.class);
        Transactional advice = submit.getAnnotation(Transactional.class);
        assertNotNull(advice);
        assertEquals(CheckoutTransactionBeanNames.MANAGER, advice.transactionManager());
        assertEquals("transactionManager", advice.transactionManager());
        Method outer = Arrays.stream(MeCandidateWiring.class.getDeclaredMethods())
                .filter(m -> m.getName().equals("checkoutProgrammaticBoundary"))
                .findFirst().orElseThrow();
        assertNotNull(outer.getAnnotation(Bean.class));
        assertEquals(PlatformTransactionManager.class, outer.getParameterTypes()[0]);
        assertEquals(EntityManagerFactory.class, outer.getParameterTypes()[1]);
        assertEquals(CheckoutTransactionBeanNames.MANAGER,
                outer.getParameters()[0].getAnnotation(Qualifier.class).value());
        assertEquals(CheckoutTransactionBeanNames.ENTITY_MANAGER_FACTORY,
                outer.getParameters()[1].getAnnotation(Qualifier.class).value());
    }
}
