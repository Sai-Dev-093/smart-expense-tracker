
package com.expensetracker.expensetracker.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityConfigTest {

    private CustomUserDetailsService userDetailsService;
    private PasswordEncoder passwordEncoder;
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    private SecurityConfig securityConfig;

    @BeforeEach
    void setUp() {
        userDetailsService = mock(CustomUserDetailsService.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtAuthenticationFilter = mock(JwtAuthenticationFilter.class);

        securityConfig = new SecurityConfig(
                userDetailsService,
                passwordEncoder,
                jwtAuthenticationFilter,
                "http://localhost:3000, http://localhost:5500"
        );
    }

    @Test
    void testAuthenticationProvider() {
        DaoAuthenticationProvider provider =
                (DaoAuthenticationProvider) securityConfig.authenticationProvider();

        assertNotNull(provider);
    }

    @Test
    void testAuthenticationManager() throws Exception {
        AuthenticationConfiguration configuration =
                mock(AuthenticationConfiguration.class);

        AuthenticationManager manager = mock(AuthenticationManager.class);

        when(configuration.getAuthenticationManager()).thenReturn(manager);

        AuthenticationManager result =
                securityConfig.authenticationManager(configuration);

        assertNotNull(result);
        assertSame(manager, result);
    }

    @Test
    void testCorsConfigurationSource() {
        CorsConfigurationSource source =
                securityConfig.corsConfigurationSource();

        assertNotNull(source);

        CorsConfiguration cors =
                source.getCorsConfiguration(
                        new org.springframework.mock.web.MockHttpServletRequest()
                );

        assertNotNull(cors);
        assertEquals(
                2,
                cors.getAllowedOrigins().size()
        );

        assertTrue(cors.getAllowedOrigins()
                .contains("http://localhost:3000"));

        assertTrue(cors.getAllowedOrigins()
                .contains("http://localhost:5500"));

        assertTrue(cors.getAllowedMethods().contains("GET"));
        assertTrue(cors.getAllowedMethods().contains("POST"));
        assertTrue(cors.getAllowedMethods().contains("DELETE"));

        assertTrue(cors.getAllowedHeaders().contains("Authorization"));
        assertTrue(cors.getAllowedHeaders().contains("Content-Type"));

        assertTrue(cors.getExposedHeaders().contains("Authorization"));

        assertFalse(cors.getAllowCredentials());
    }

    @Test
    void testCorsConfigurationRemovesEmptyOrigins() {
        SecurityConfig config = new SecurityConfig(
                userDetailsService,
                passwordEncoder,
                jwtAuthenticationFilter,
                "http://localhost:3000, ,http://localhost:5500,"
        );

        CorsConfigurationSource source =
                config.corsConfigurationSource();

        CorsConfiguration cors =
                source.getCorsConfiguration(
                        new org.springframework.mock.web.MockHttpServletRequest()
                );

        assertNotNull(cors);
        assertEquals(2, cors.getAllowedOrigins().size());
    }
}
