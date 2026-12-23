package com.diploma.diploma_backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DiplomaBackendIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    @Test
    void fr01_authenticationLogoutAndRolePermissions() throws Exception {
        // Unauthenticated request rejected with 401
        mockMvc.perform(get("/api/properties"))
                .andExpect(status().isUnauthorized());

        // Invalid credentials rejected with 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"owner@rental.kz\",\"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized());

        String ownerToken = loginAndGetToken("owner@rental.kz", "Password123!");
        String managerToken = loginAndGetToken("manager@rental.kz", "Password123!");
        String accountantToken = loginAndGetToken("accountant@rental.kz", "Password123!");

        // Owner can view users; Manager and Accountant get 403
        mockMvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + accountantToken))
                .andExpect(status().isForbidden());

        // Logout revokes token
        mockMvc.perform(post("/api/auth/logout").header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fr02_fr04_propertiesPremisesAndUnavailablePeriods() throws Exception {
        String ownerToken = loginAndGetToken("owner@rental.kz", "Password123!");
        String managerToken = loginAndGetToken("manager@rental.kz", "Password123!");

        // Create property (Owner only)
        String propBody = """
                {
                  "name": "Esentai Business Tower",
                  "address": "Al-Farabi 77/7",
                  "location": "Medeu",
                  "propertyType": "OFFICE"
                }
                """;
        mockMvc.perform(post("/api/properties")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(propBody))
                .andExpect(status().isForbidden());

        MvcResult propRes = mockMvc.perform(post("/api/properties")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(propBody))
                .andExpect(status().isCreated())
                .andReturn();
        long propertyId = objectMapper.readTree(propRes.getResponse().getContentAsString()).get("id").asLong();

        // Create premise
        String premiseBody = """
                {
                  "propertyId": %d,
                  "code": "B301",
                  "premiseType": "OFFICE",
                  "areaSqm": 95.50,
                  "floor": 3,
                  "renovationCondition": "GOOD"
                }
                """.formatted(propertyId);
        MvcResult premRes = mockMvc.perform(post("/api/premises")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(premiseBody))
                .andExpect(status().isCreated())
                .andReturn();
        long premiseId = objectMapper.readTree(premRes.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate code within same property rejected with 409
        mockMvc.perform(post("/api/premises")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(premiseBody))
                .andExpect(status().isConflict());

        // Add unavailable period and verify exclusion from availability search
        mockMvc.perform(post("/api/premises/" + premiseId + "/unavailable-periods")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startDate\":\"2027-05-01\",\"endDate\":\"2027-05-15\",\"reason\":\"Renovation\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/premises")
                        .param("propertyId", String.valueOf(propertyId))
                        .param("availableFrom", "2027-05-10")
                        .param("availableTo", "2027-05-20")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/premises")
                        .param("propertyId", String.valueOf(propertyId))
                        .param("availableFrom", "2027-05-16")
                        .param("availableTo", "2027-05-30")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void fr03_tenantValidationAndPermissions() throws Exception {
        String managerToken = loginAndGetToken("manager@rental.kz", "Password123!");
        String accountantToken = loginAndGetToken("accountant@rental.kz", "Password123!");

        // Missing all contacts rejected with 400
        mockMvc.perform(post("/api/tenants")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Empty Contact LLC\"}"))
                .andExpect(status().isBadRequest());

        // Accountant cannot create tenant -> 403
        mockMvc.perform(post("/api/tenants")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accountantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid LLC\",\"phone\":\"+77010001122\"}"))
                .andExpect(status().isForbidden());

        // Manager creates tenant -> 201
        mockMvc.perform(post("/api/tenants")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid LLC\",\"phone\":\"+77010001122\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Valid LLC"));
    }
}
