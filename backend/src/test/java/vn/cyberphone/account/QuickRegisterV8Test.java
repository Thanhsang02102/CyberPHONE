/**
 * Task: S6-03 | Trí
 */
package vn.cyberphone.account;




import vn.cyberphone.account.dto.AuthDtos.QuickRegisterRequest;
import vn.cyberphone.account.dto.AuthDtos.TokenResponse;
import vn.cyberphone.account.entity.Customer;
import vn.cyberphone.account.entity.Role;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminRoleRepository;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.repository.CustomerProfileRepository;
import vn.cyberphone.account.service.impl.CustomerAuthServiceImpl;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.security.JwtService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class QuickRegisterV8Test {
    @Mock AdminUserRepository users;
    @Mock AdminRoleRepository roles;
    @Mock CustomerProfileRepository customers;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;
    @InjectMocks CustomerAuthServiceImpl service;

    // [S6-03] Xử lý chức năng commonMocks của QuickRegisterV8Test | Trí
    private void commonMocks() {
        Role role = new Role();
        role.roleName = "CUSTOMER";
        when(roles.findByRoleName("CUSTOMER")).thenReturn(Optional.of(role));
        when(encoder.encode("Qwer@1234")).thenReturn("bcrypt");
        when(users.saveAndFlush(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);u.id = 900L;return u;
        }
        );
        when(jwt.issue(any(User.class))).thenReturn("jwt-v8");
    }

    // [S6-03] Hợp đồng nghiệp vụ cho thao tác trên giao diện | Trí
    @Test void minimalUsernameDoesNotFabricateEmailOrCustomerPhone() {
        commonMocks();
        TokenResponse token = service.quickRegister(new QuickRegisterRequest("newbuyer01","Qwer@1234"));
        assertEquals("jwt-v8", token.accessToken());
        assertEquals("newbuyer01", token.user().username());
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(saved.capture());
        assertNull(saved.getValue().email);
        assertNull(saved.getValue().phone);
        verifyNoInteractions(customers);
        // Customer created later with real checkout contact.
    }

    // [S6-03] Hợp đồng nghiệp vụ cho thao tác trên giao diện | Trí
    @Test void emailSignupGeneratesUsernameWithoutFakingPhone() {
        commonMocks();
        TokenResponse token = service.quickRegister(new QuickRegisterRequest("BUYER@example.com","Qwer@1234"));
        assertEquals("buyer", token.user().username());
        assertEquals("buyer@example.com", token.user().email());
        verifyNoInteractions(customers);
    }

    // [S6-03] Hợp đồng nghiệp vụ cho thao tác trên giao diện | Trí
    @Test void duplicatedUsernameIsRejected() {
        when(users.existsByUsernameIgnoreCase("taken")).thenReturn(true);
        SharedApiException error = assertThrows(SharedApiException.class, () -> service.quickRegister(new QuickRegisterRequest("taken","Qwer@1234")));
        assertEquals(HttpStatus.CONFLICT, error.status());
        verify(users, never()).saveAndFlush(any());
    }
}
