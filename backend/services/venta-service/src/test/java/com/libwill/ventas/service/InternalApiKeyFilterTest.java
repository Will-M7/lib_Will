package com.libwill.ventas.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.libwill.ventas.config.InternalApiKeyFilter;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

class InternalApiKeyFilterTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void apiKeyCorrectaCreaRoleInternal() throws ServletException, IOException {
        var request = new MockHttpServletRequest();
        request.addHeader("X-Internal-Api-Key", "test-key");

        new InternalApiKeyFilter("test-key").doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .extracting("authority")
                .contains("ROLE_INTERNAL");
    }

    @Test
    void apiKeyIncorrectaNoAutentica() throws ServletException, IOException {
        var request = new MockHttpServletRequest();
        request.addHeader("X-Internal-Api-Key", "bad-key");

        new InternalApiKeyFilter("test-key").doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
