package mascotasperdidas.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import mascotasperdidas.api.dto.AuthResponse;
import mascotasperdidas.api.dto.LoginRequest;
import mascotasperdidas.controllers.AuthController;
import mascotasperdidas.controllers.user.UserNotificationsController;
import mascotasperdidas.services.AuthService;
import mascotasperdidas.services.EmailConfirmationService;
import mascotasperdidas.services.NotificationService;
import mascotasperdidas.user.PendingRegistrationRepository;
import mascotasperdidas.user.User;
import mascotasperdidas.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, UserNotificationsController.class},
        properties = "jwt.secret=test-only-key-for-mascotas-perdidas-unit-tests")
@Import({ApplicationConfig.class, SecurityConfig.class, JwtService.class, AuthService.class,
        UserDetailsServiceImpl.class, CustomAuthenticationEntryPoint.class, CustomAccessDeniedHandler.class})
class SessionLogoutTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder encoder;
    @MockitoBean UserRepository users;
    @MockitoBean AuthSessionRepository sessions;
    @MockitoBean NotificationService notifications;
    @MockitoBean EmailConfirmationService confirmations;
    @MockitoBean PendingRegistrationRepository pending;

    private final LoginRequest login = new LoginRequest("session@example.test", "test-only-password");

    @BeforeEach
    void setUp() {
        User user = User.confirmedUser("session", login.email(), encoder.encode(login.password()));
        ReflectionTestUtils.setField(user, "id", 1L);
        when(users.findByEmail(login.email())).thenReturn(Optional.of(user));

        Map<UUID, AuthSession> active = new HashMap<>();
        when(sessions.save(any())).thenAnswer(call -> {
            AuthSession session = call.getArgument(0);
            ReflectionTestUtils.setField(session, "id", UUID.randomUUID());
            active.put(session.getId(), session);
            return session;
        });
        when(sessions.findActive(any(), any())).thenAnswer(call ->
                Optional.ofNullable(active.get(call.getArgument(0))));
        doAnswer(call -> active.remove(call.getArgument(0))).when(sessions).revoke(any());
    }

    @Test
    void logoutRevokesAccessAndRenewalOnlyForOneLogin() throws Exception {
        var first = signIn();
        var other = signIn();
        var renewed = mvc.perform(post("/api/auth/refresh").param("refreshToken", first.refreshToken()))
                .andExpect(status().isOk()).andReturn().getResponse();
        var access = json.readValue(renewed.getContentAsByteArray(), AuthResponse.class).token();
        checkAccess(access, 200);

        logout(first.token());
        logout(first.token());
        checkAccess(first.token(), 401);
        checkAccess(access, 401);
        mvc.perform(post("/api/auth/refresh").param("refreshToken", first.refreshToken()))
                .andExpect(status().isUnauthorized());

        checkAccess(other.token(), 200);
        mvc.perform(post("/api/auth/refresh").param("refreshToken", other.refreshToken()))
                .andExpect(status().isOk());
    }

    @Test
    void missingOrInvalidAccessDoesNotCloseAnySession() throws Exception {
        var current = signIn();
        mvc.perform(post("/api/auth/logout")).andExpect(status().isNoContent());
        logout("invalid");
        logout(current.refreshToken());
        checkAccess(current.token(), 200);
    }

    private AuthResponse signIn() throws Exception {
        var response = mvc.perform(post("/api/auth/login").contentType("application/json")
                        .content(json.writeValueAsBytes(login)))
                .andExpect(status().isOk()).andReturn().getResponse();
        return json.readValue(response.getContentAsByteArray(), AuthResponse.class);
    }

    private void logout(String token) throws Exception {
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    private void checkAccess(String token, int statusCode) throws Exception {
        mvc.perform(get("/api/user/notifications/unread-count").header("Authorization", "Bearer " + token))
                .andExpect(status().is(statusCode));
    }
}
