package cyberphone.com.cart.repository.adapter;

import cyberphone.com.account.entity.Role;
import cyberphone.com.account.entity.UserRole;
import cyberphone.com.account.repository.UserRoleRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JpaCurrentCustomerRoleCheckerTest {
    private final UserRoleRepository roles = mock(UserRoleRepository.class);
    private final JpaCurrentCustomerRoleChecker checker = new JpaCurrentCustomerRoleChecker(roles);

    @Test
    void adminCanCheckoutAndUseItsOwnCartButIsNotACustomer() {
        UserRole admin = assignment(7L, 3L, "ADMIN");
        when(roles.findAllByUserId(7L)).thenReturn(List.of(admin));

        assertTrue(checker.isEligibleForCheckout(7L));
        assertFalse(checker.isCurrentCustomer(7L));
    }

    @Test
    void customerCanCheckout() {
        UserRole customer = assignment(8L, 4L, "CUSTOMER");
        when(roles.findAllByUserId(8L)).thenReturn(List.of(customer));

        assertTrue(checker.isCurrentCustomer(8L));
        assertTrue(checker.isEligibleForCheckout(8L));
    }

    @Test
    void staffOnlyRoleCanCheckoutAndUseItsOwnCart() {
        UserRole sales = assignment(9L, 5L, "SALES");
        when(roles.findAllByUserId(9L)).thenReturn(List.of(sales));

        assertTrue(checker.isEligibleForCheckout(9L));
        assertTrue(checker.hasAnyAssignedRole(9L));
        assertFalse(checker.isCurrentCustomer(9L));
    }

    private static UserRole assignment(long userId, long roleId, String code) {
        Role role = mock(Role.class);
        when(role.getId()).thenReturn(roleId);
        when(role.getCode()).thenReturn(code);
        UserRole assignment = mock(UserRole.class);
        when(assignment.getUserId()).thenReturn(userId);
        when(assignment.getRoleId()).thenReturn(roleId);
        when(assignment.getRoleIdRef()).thenReturn(role);
        return assignment;
    }
}
