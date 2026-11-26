
package com.expensetracker.expensetracker.security;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties = {
        "app.cors.allowed-origins=http://localhost:3000",
        "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "jwt.expiration=3600000"
})
@AutoConfigureMockMvc
class SecurityFilterChainTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    void testRegisterEndpointIsPublic() throws Exception {
        mockMvc.perform(post("/api/auth/register"))
                .andExpect(result ->
                        assertNotEquals(
                                401,
                                result.getResponse().getStatus()
                        ));
    }

    @Test
    void testLoginEndpointIsPublic() throws Exception {
        mockMvc.perform(post("/api/auth/login"))
                .andExpect(result ->
                        assertNotEquals(
                                401,
                                result.getResponse().getStatus()
                        ));
    }

    @Test
    void testOptionsRequestIsPublic() throws Exception {
        mockMvc.perform(options("/api/dashboard")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk());
    }
    @Test
    void testJwtFilterIsRegistered() {

        SecurityFilterChain chain =
                springSecurityFilterChain.getFilterChains().get(0);

        boolean jwtFilterPresent = chain.getFilters()
                .stream()
                .anyMatch(filter ->
                        filter instanceof JwtAuthenticationFilter);

        assertTrue(jwtFilterPresent);
    }

    @Test
    void testSecurityFilterChainExists() {
        assertNotNull(springSecurityFilterChain);
        assertFalse(springSecurityFilterChain.getFilterChains().isEmpty());
    }
}
