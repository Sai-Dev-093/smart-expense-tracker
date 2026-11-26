
package com.expensetracker.expensetracker.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private UserDetailsService userDetailsService;
    private JwtAuthenticationFilter filter;

    private final String email = "sai@gmail.com";
    private final String token = "dummy-jwt-token";

    @BeforeEach
    void setUp() {

        jwtService = mock(JwtService.class);
        userDetailsService = mock(UserDetailsService.class);

        filter = new JwtAuthenticationFilter(
                jwtService,
                userDetailsService
        );

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // 1. Authorization header is missing
    @Test
    void testFilterWithoutAuthorizationHeader() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        verifyNoInteractions(jwtService);
        verifyNoInteractions(userDetailsService);

        assertNotNull(chain.getRequest());
    }

    // 2. Authorization header does not start with Bearer
    @Test
    void testFilterWithInvalidAuthorizationHeader() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader("Authorization", "Basic abc123");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        verifyNoInteractions(jwtService);
        verifyNoInteractions(userDetailsService);

        assertNotNull(chain.getRequest());
    }

    // 3. Valid JWT authentication
    @Test
    void testFilterWithValidToken() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        UserDetails userDetails = User.withUsername(email)
                .password("password")
                .authorities("ROLE_USER")
                .build();

        when(jwtService.extractEmail(token)).thenReturn(email);

        when(userDetailsService.loadUserByUsername(email))
                .thenReturn(userDetails);

        when(jwtService.isTokenValid(token, email))
                .thenReturn(true);

        filter.doFilter(request, response, chain);

        assertNotNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertEquals(
                email,
                SecurityContextHolder.getContext()
                        .getAuthentication().getName()
        );

        assertNotNull(chain.getRequest());
    }

    // 4. Email extracted from token is null
    @Test
    void testFilterWhenEmailIsNull() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        when(jwtService.extractEmail(token)).thenReturn(null);

        filter.doFilter(request, response, chain);

        verifyNoInteractions(userDetailsService);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertNotNull(chain.getRequest());
    }

    // 5. User is already authenticated
    @Test
    void testFilterWhenUserIsAlreadyAuthenticated() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        UsernamePasswordAuthenticationToken existingAuth =
                new UsernamePasswordAuthenticationToken(
                        email, null
                );

        SecurityContextHolder.getContext()
                .setAuthentication(existingAuth);

        when(jwtService.extractEmail(token)).thenReturn(email);

        filter.doFilter(request, response, chain);

        verifyNoInteractions(userDetailsService);

        assertSame(
                existingAuth,
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertNotNull(chain.getRequest());
    }

    // 6. Token validation returns false
    @Test
    void testFilterWithInvalidToken() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        UserDetails userDetails = User.withUsername(email)
                .password("password")
                .authorities("ROLE_USER")
                .build();

        when(jwtService.extractEmail(token)).thenReturn(email);

        when(userDetailsService.loadUserByUsername(email))
                .thenReturn(userDetails);

        when(jwtService.isTokenValid(token, email))
                .thenReturn(false);

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertNotNull(chain.getRequest());
    }

    // 7. JWT exception occurs
    @Test
    void testFilterWhenJwtExceptionOccurs() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        when(jwtService.extractEmail(token))
                .thenThrow(mock(JwtException.class));

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertNotNull(chain.getRequest());
    }

    // 8. User does not exist
    @Test
    void testFilterWhenUserDoesNotExist() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        when(jwtService.extractEmail(token)).thenReturn(email);

        when(userDetailsService.loadUserByUsername(email))
                .thenThrow(new UsernameNotFoundException("User not found"));

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertNotNull(chain.getRequest());
    }
}
