
package com.expensetracker.expensetracker.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:integrationdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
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
class TransactionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String createUserAndLogin() throws Exception {

        String email = "test" + UUID.randomUUID() + "@example.com";
        String password = "Password123!";

        // Register user
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Integration Test User",
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isCreated());

        // Login user and receive JWT
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn();

        String response = loginResult.getResponse().getContentAsString();

        return com.jayway.jsonpath.JsonPath
                .read(response, "$.accessToken");
    }

    private String transactionJson(String title) {

        return """
                {
                    "title": "%s",
                    "amount": 1500.00,
                    "category": "Food",
                    "type": "EXPENSE",
                    "date": "2026-11-26"
                }
                """.formatted(title);
    }

    @Test
    void testUnauthorizedAccessWithoutToken() throws Exception {

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUserRegistrationAndLogin() throws Exception {

        String token = createUserAndLogin();

        org.junit.jupiter.api.Assertions.assertNotNull(token);
        org.junit.jupiter.api.Assertions.assertFalse(token.isBlank());
    }

    @Test
    void testCreateAndRetrieveTransaction() throws Exception {

        String token = createUserAndLogin();

        // Create transaction
        MvcResult createResult = mockMvc.perform(
                        post("/api/transactions")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(transactionJson("Integration Grocery"))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration Grocery"))
                .andExpect(jsonPath("$.category").value("Food"))
                .andReturn();

        String response = createResult.getResponse().getContentAsString();

        Integer id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        // Retrieve created transaction
        mockMvc.perform(
                        get("/api/transactions/" + id)
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Integration Grocery"));
    }

    @Test
    void testUpdateAndDeleteTransaction() throws Exception {

        String token = createUserAndLogin();

        // Create transaction
        MvcResult createResult = mockMvc.perform(
                        post("/api/transactions")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(transactionJson("Original Title"))
                )
                .andExpect(status().isCreated())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();

        Integer id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        // Update transaction
        mockMvc.perform(
                        put("/api/transactions/" + id)
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(transactionJson("Updated Title"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));

        // Delete transaction
        mockMvc.perform(
                        delete("/api/transactions/" + id)
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isNoContent());

        // Verify transaction is deleted
        mockMvc.perform(
                        get("/api/transactions/" + id)
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void testUserCannotAccessAnotherUsersTransaction() throws Exception {

        String firstUserToken = createUserAndLogin();

        // First user creates transaction
        MvcResult createResult = mockMvc.perform(
                        post("/api/transactions")
                                .header("Authorization", "Bearer " + firstUserToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(transactionJson("Private Transaction"))
                )
                .andExpect(status().isCreated())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();

        Integer id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        // Second user registers and logs in
        String secondUserToken = createUserAndLogin();

        // Second user tries to access first user's transaction
        mockMvc.perform(
                        get("/api/transactions/" + id)
                                .header("Authorization", "Bearer " + secondUserToken)
                )
                .andExpect(status().isNotFound());
    }
}
