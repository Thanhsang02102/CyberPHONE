package cyberphone.com.order.service;

import java.time.Clock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.BeanFactoryTransactionAttributeSourceAdvisor;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import cyberphone.com.order.repository.adapter.SpringCheckoutMethodAdvisabilityGate;
import cyberphone.com.order.repository.adapter.SpringCheckoutProgrammaticBoundary;
import cyberphone.com.order.service.impl.CheckoutAtomicSubmitServiceImpl;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CheckoutProxyDispatchTest {
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void actualAdviceRollsBackWhenSubmitRejectsNullPrincipal(boolean classProxy) {
        var manager = mock(PlatformTransactionManager.class);
        var status = mock(TransactionStatus.class);
        when(manager.getTransaction(any(TransactionDefinition.class))).thenReturn(status);
        var beans = new DefaultListableBeanFactory();
        var otherManager = mock(PlatformTransactionManager.class);
        beans.registerSingleton("ordersJpaManager", manager);
        beans.registerAlias("ordersJpaManager", CheckoutTransactionBeanNames.MANAGER);
        beans.registerSingleton("reportManager", otherManager);
        var advisor = advisor(beans);
        var factory = factory(classProxy);
        factory.addAdvisor(advisor);
        var submitter = (CheckoutAtomicSubmitService) factory.getProxy();
        new SpringCheckoutMethodAdvisabilityGate(submitter).requireTransactionalSubmitProxy();
        var error = assertThrows(NullPointerException.class, () -> submitter.submit(null, null));
        assertEquals("trusted principal", error.getMessage());
        verify(manager).getTransaction(any(TransactionDefinition.class));
        verify(manager).rollback(status);
        verify(manager, never()).commit(any());
        verifyNoInteractions(otherManager);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void rejectsSecondTransactionAdvisorBeforeBegin(boolean classProxy) {
        var manager = mock(PlatformTransactionManager.class);
        var beans = new DefaultListableBeanFactory();
        beans.registerSingleton(CheckoutTransactionBeanNames.MANAGER, manager);
        var factory = factory(classProxy);
        factory.addAdvisor(advisor(beans));
        factory.addAdvisor(advisor(beans));
        var submitter = (CheckoutAtomicSubmitService) factory.getProxy();
        var gate = new SpringCheckoutMethodAdvisabilityGate(submitter);
        var affinity = mock(CheckoutJpaTransactionAffinityGate.class);
        var boundary = new SpringCheckoutProgrammaticBoundary(
                manager, affinity, gate);
        var failure = assertThrows(IllegalStateException.class, boundary::begin);
        assertEquals("Multiple Checkout transaction advisors", failure.getMessage());
        verifyNoInteractions(manager, affinity);
    }

    private static BeanFactoryTransactionAttributeSourceAdvisor advisor(DefaultListableBeanFactory beans) {
        var source = new AnnotationTransactionAttributeSource();
        var interceptor = new TransactionInterceptor();
        interceptor.setBeanFactory(beans);
        interceptor.setTransactionAttributeSource(source);
        interceptor.afterPropertiesSet();
        var advisor = new BeanFactoryTransactionAttributeSourceAdvisor();
        advisor.setTransactionAttributeSource(source);
        advisor.setAdvice(interceptor);
        return advisor;
    }

    private static ProxyFactory factory(boolean classProxy) {
        var factory = new ProxyFactory(new CheckoutAtomicSubmitServiceImpl(mock(CheckoutSubmissionGuard.class),
                mock(CheckoutQuoteSource.class), mock(CheckoutAtomicStore.class), Clock.systemUTC()));
        factory.setProxyTargetClass(classProxy);
        return factory;
    }
}
