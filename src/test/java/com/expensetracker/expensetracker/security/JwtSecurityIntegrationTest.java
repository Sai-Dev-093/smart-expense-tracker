
package com.expensetracker.expensetracker.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.crypto.SecretKey;
import java.util.UUID;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:securitydb;DB_CLOSE_DELAY=-1;MODE=MySQL",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
                "jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
                "jwt.expiration=3600000"
        }
)
@AutoConfigureMockMvc
class JwtSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String SECRET =
            "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=";

    private static final String PASSWORD = "Password123!";

    // Register a user and return the JWT token
    private String registerAndLogin() throws Exception {

        String email = "security" + UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Security Test User",
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isCreated());

        MvcResult result = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "email": "%s",
                                            "password": "%s"
                                        }
                                        """.formatted(email, PASSWORD))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        return com.jayway.jsonpath.JsonPath.read(
                response, "$.accessToken"
        );
    }

    // Create an expired JWT signed with the application's test key
    private String createExpiredToken() {

        SecretKey key = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(SECRET)
        );

        Date past = new Date(System.currentTimeMillis() - 60000);

        return Jwts.builder()
                .subject("expired@example.com")
                .issuedAt(past)
                .expiration(past)
                .signWith(key)
                .compact();
    }

    // 1. Valid JWT should allow access
    @Test
    void testValidTokenAllowsAccess() throws Exception {

        String token = registerAndLogin();

        mockMvc.perform(
                        get("/api/transactions")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk());
    }

    // 2. Malformed JWT should be rejected
    @Test
    void testMalformedTokenRejected() throws Exception {

        mockMvc.perform(
                        get("/api/transactions")
                                .header("Authorization", "Bearer abc.def.ghi")
                )
                .andExpect(status().isUnauthorized());
    }

    // 3. Invalid JWT should be rejected
    @Test
    void testInvalidTokenRejected() throws Exception {

        mockMvc.perform(
                        get("/api/transactions")
                                .header("Authorization", "Bearer invalidtoken")
                )
                .andExpect(status().isUnauthorized());
    }

    // 4. Expired JWT should be rejected
    @Test
    void testExpiredTokenRejected() throws Exception {

        String expiredToken = createExpiredToken();

        mockMvc.perform(
                        get("/api/transactions")
                                .header("Authorization", "Bearer " + expiredToken)
                )
                .andExpect(status().isUnauthorized());
    }

    // 5. Duplicate email registration should be rejected
    @Test
    void testDuplicateEmailRegistrationRejected() throws Exception {

        String email = "duplicate" + UUID.randomUUID() + "@example.com";

        String request = """
                {
                    "name": "Duplicate Test",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, PASSWORD);

        // First registration
        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated());

        // Second registration with the same email
        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());
    }

    // 6. Missing Authorization header should be rejected
    @Test
    void testMissingAuthorizationHeaderRejected() throws Exception {

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isUnauthorized());
    }
}
