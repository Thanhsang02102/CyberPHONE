package cyberphone.com.order.service;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import cyberphone.com.order.dto.CheckoutWireRequest;
import cyberphone.com.order.service.impl.CheckoutAtomicSubmitServiceImpl;
import cyberphone.com.security.integration.AccessRequestGate;
import static org.junit.jupiter.api.Assertions.*;

/** Source compiles offline, real JUnit & Spring ApplicationContext tests NOT_RUN. */
class CheckoutAopProxyGateTest {
 @Test void implDeclaresRequiredNamedTransactionManager() throws Exception {
   Method submit=CheckoutAtomicSubmitServiceImpl.class.getMethod("submit",
        AccessRequestGate.Principal.class,CheckoutWireRequest.class);
   Transactional t=submit.getAnnotation(Transactional.class);
   assertNotNull(t);
   assertEquals(CheckoutTransactionBeanNames.MANAGER,t.transactionManager());
   assertEquals(Propagation.REQUIRED,t.propagation());
   assertEquals(false,t.readOnly());
 }
}
