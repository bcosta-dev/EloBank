package com.elobank.auth;

import com.elobank.health.HealthController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {HealthController.class, CsrfController.class})
@Import({SecurityConfig.class, SecurityTest.CustomerProbe.class})
class SecurityTest {
    private static final String LOGIN = "/api/auth/login";
    private static final String CUSTOMERS = "/api/customers";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PasswordEncoder encoder;

    @MockitoBean
    private OperatorAccounts accounts;

    @BeforeEach
    void setUp() {
        when(accounts.loadUserByUsername("test-operator")).thenReturn(User.withUsername("test-operator")
                .password(encoder.encode("test-password"))
                .roles("OPERATOR")
                .build());
        when(accounts.loadUserByUsername("unknown"))
                .thenThrow(new UsernameNotFoundException("Invalid credentials"));
    }

    @Test
    void healthAndCsrfArePublic() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void operatorLoginCreatesSessionAndLogoutInvalidatesIt() throws Exception {
        var session = (MockHttpSession) mvc.perform(post(LOGIN).with(csrf())
                        .param("username", "test-operator").param("password", "test-password"))
                .andExpect(status().isNoContent()).andReturn().getRequest().getSession(false);
        mvc.perform(post(CUSTOMERS).session(session).with(csrf())).andExpect(status().isOk());
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
    }

    @Test
    void rejectsInvalidCredentials() throws Exception {
        mvc.perform(post(LOGIN).with(csrf()).param("username", "test-operator").param("password", "wrong"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post(LOGIN).with(csrf()).param("username", "unknown").param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsLoginWithoutCsrf() throws Exception {
        mvc.perform(post(LOGIN).param("username", "test-operator").param("password", "test-password"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsAnonymousAndCustomerOnProtectedRoute() throws Exception {
        mvc.perform(post(CUSTOMERS).with(csrf())).andExpect(status().isUnauthorized());
        mvc.perform(post(CUSTOMERS).with(csrf()).with(user("customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    @RestController
    static class CustomerProbe {
        @PostMapping(CUSTOMERS)
        void probe() {
        }
    }
}
