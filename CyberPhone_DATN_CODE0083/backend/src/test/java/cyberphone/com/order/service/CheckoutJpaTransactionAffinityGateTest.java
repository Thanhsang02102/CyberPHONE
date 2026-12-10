package cyberphone.com.order.service;

import jakarta.persistence.EntityManagerFactory;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import cyberphone.com.order.repository.adapter.SpringCheckoutJpaTransactionAffinityGate;

/** JUnit source candidate: actual Spring/JUnit execution remains NOT_RUN. */
class CheckoutJpaTransactionAffinityGateTest {
    private static EntityManagerFactory factory() {
        return (EntityManagerFactory) Proxy.newProxyInstance(
            EntityManagerFactory.class.getClassLoader(),
            new Class<?>[] { EntityManagerFactory.class },
            (p,m,args) -> {
                if (m.getDeclaringClass() == Object.class) return switch (m.getName()) {
                    case "hashCode" -> System.identityHashCode(p);
                    case "equals" -> p == args[0];
                    case "toString" -> "TestEntityManagerFactory@" + Integer.toHexString(System.identityHashCode(p));
                    default -> throw new UnsupportedOperationException(m.getName());
                };
                throw new UnsupportedOperationException("JPA runtime not required in unit test: " + m.getName());
            });
    }
    @Test void onlyMatchingJpaManagerIsAccepted() {
        EntityManagerFactory first=factory(), second=factory();
        var manager=new JpaTransactionManager(first);
        var matching=new SpringCheckoutJpaTransactionAffinityGate(manager,first);
        matching.requireCompatibleManager();
        assertThrows(IllegalStateException.class,
                ()->new SpringCheckoutJpaTransactionAffinityGate(manager,second)
                        .requireCompatibleManager());
    }
    @Test void activeJpaBoundResourceIsMandatory() {
        EntityManagerFactory emf=factory();
        var gate=new SpringCheckoutJpaTransactionAffinityGate(new JpaTransactionManager(emf),emf);
        assertThrows(IllegalStateException.class,gate::requireJoinedJpaContext);
        TransactionSynchronizationManager.bindResource(emf,new Object());
        try {
            assertThrows(IllegalStateException.class,gate::requireJoinedJpaContext);
            TransactionSynchronizationManager.setActualTransactionActive(true);
            gate.requireJoinedJpaContext();
        } finally {
            TransactionSynchronizationManager.setActualTransactionActive(false);
            TransactionSynchronizationManager.unbindResource(emf);
        }
    }
}
