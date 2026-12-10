package cyberphone.com.account.service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import cyberphone.com.account.entity.AppUser;
import cyberphone.com.account.entity.Role;
import cyberphone.com.account.entity.UserRole;
import cyberphone.com.account.repository.AppUserRepository;
import cyberphone.com.account.repository.UserRoleRepository;
import cyberphone.com.account.service.impl.MeProfileServiceImpl;
import cyberphone.com.security.integration.AccessRequestGate;

class MeProfileServiceTest {
    @Test void onlyTrustedPrincipalMayLoadOwnProfile() {
        AppUserRepository users = mock(AppUserRepository.class);
        UserRoleRepository roles = mock(UserRoleRepository.class);
        AppUser user = new AppUser();
        user.setId(42L);
        user.setUsername("u");
        user.setEmail("u@example.test");
        user.setFullName("User");
        user.setStatus("ACTIVE");
        when(users.findById(42L)).thenReturn(Optional.of(user));
        Role customer = mock(Role.class);
        when(customer.getId()).thenReturn(1L);
        when(customer.getCode()).thenReturn("CUSTOMER");
        UserRole assignment = mock(UserRole.class);
        when(assignment.getUserId()).thenReturn(42L);
        when(assignment.getRoleId()).thenReturn(1L);
        when(assignment.getRoleIdRef()).thenReturn(customer);
        when(roles.findAllByUserId(42L)).thenReturn(List.of(assignment));

        var service = new MeProfileServiceImpl(users, roles);
        var result = service.getForVerifiedSelf(
                new AccessRequestGate.Principal(42L, UUID.randomUUID()));
        assertEquals("42", result.id());
        assertEquals(List.of("CUSTOMER"), result.roles());
    }

    @Test void inactiveAccountIsRejectedBeforeLoadingRoles() {
        AppUserRepository users = mock(AppUserRepository.class);
        UserRoleRepository roles = mock(UserRoleRepository.class);
        AppUser user = new AppUser();
        user.setId(42L);
        user.setStatus("DISABLED");
        when(users.findById(42L)).thenReturn(Optional.of(user));
        var service = new MeProfileServiceImpl(users, roles);
        assertThrows(MeProfileService.ProfileAccessRevokedException.class,
                () -> service.getForVerifiedSelf(
                        new AccessRequestGate.Principal(42L, UUID.randomUUID())));
        verifyNoInteractions(roles);
    }

    @Test void returnedRolesCannotBeModified() {
        var profile = new MeProfileService.ProfileData(
                "42", "u", "u@example.test", "User", null, List.of("CUSTOMER"));
        assertThrows(UnsupportedOperationException.class, () -> profile.roles().add("ADMIN"));
    }

    @Test void cannotSerializeEntireJpaEntityViaProfileEnvelope() {
        var fields=MeProfileService.ProfileData.class.getRecordComponents();
        assertEquals(List.of("id","username","email","fullName","phone","roles"),
                java.util.Arrays.stream(fields).map(java.lang.reflect.RecordComponent::getName).toList());
    }
}
