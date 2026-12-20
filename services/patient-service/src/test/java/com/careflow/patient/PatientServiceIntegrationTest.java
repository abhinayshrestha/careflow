package com.careflow.patient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class PatientServiceIntegrationTest {

    private static final String FRONT_DESK_TOKEN = "front-desk-token";
    private static final String ORPHAN_TOKEN = "orphan-token";
    private static final String OTHER_PRACTICE_TOKEN = "other-practice-token";
    private static final String VALID_PATIENT = """
            {"firstName": "Maria", "lastName": "Lopez", "dateOfBirth": "1985-04-12"}
            """;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @BeforeEach
    void stubTokens() {
        given(jwtDecoder.decode(FRONT_DESK_TOKEN))
                .willReturn(jwt(FRONT_DESK_TOKEN, "frontdesk1", List.of("/practices/prc_demo1"), "FRONT_DESK"));
        given(jwtDecoder.decode(ORPHAN_TOKEN))
                .willReturn(jwt(ORPHAN_TOKEN, "orphan1", List.of(), "FRONT_DESK"));
        given(jwtDecoder.decode(OTHER_PRACTICE_TOKEN))
                .willReturn(jwt(OTHER_PRACTICE_TOKEN, "frontdesk2", List.of("/practices/prc_demo2"), "FRONT_DESK"));
    }

    @Test
    void migrationsEnableRowLevelSecurity() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select relname, relrowsecurity from pg_class where relname in ('patient', 'coverage') order by relname");

        assertThat(rows)
                .extracting(row -> row.get("relname"), row -> row.get("relrowsecurity"))
                .containsExactly(tuple("coverage", true), tuple("patient", true));
    }

    @Test
    void healthIsOpenWithoutToken() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void requestWithoutTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/session"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("X-Correlation-Id"));
    }

    @Test
    void validTokenMapsKeycloakRoles() throws Exception {
        mockMvc.perform(get("/api/session").header("Authorization", "Bearer " + FRONT_DESK_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("frontdesk1"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_FRONT_DESK"));
    }

    @Test
    void correlationIdIsEchoed() throws Exception {
        mockMvc.perform(get("/api/session")
                        .header("Authorization", "Bearer " + FRONT_DESK_TOKEN)
                        .header("X-Correlation-Id", "test-123"))
                .andExpect(header().string("X-Correlation-Id", "test-123"));
    }

    @Test
    void practiceComesFromToken() throws Exception {
        mockMvc.perform(get("/api/session").header("Authorization", "Bearer " + FRONT_DESK_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.practiceId").value("prc_demo1"));
    }

    @Test
    void userWithoutPracticeIsForbidden() throws Exception {
        mockMvc.perform(get("/api/session").header("Authorization", "Bearer " + ORPHAN_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    void registeredPatientCanBeReadBySamePractice() throws Exception {
        String location = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + FRONT_DESK_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PATIENT))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        mockMvc.perform(get(location).header("Authorization", "Bearer " + FRONT_DESK_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Lopez"));

    }

    @Test
    void otherPracticeGetsNotFound() throws Exception {
        String location = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + FRONT_DESK_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PATIENT))
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location).header("Authorization", "Bearer " + OTHER_PRACTICE_TOKEN))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidPatientReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + FRONT_DESK_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": "", "lastName": "Lopez", "dateOfBirth": "2999-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.dateOfBirth").exists())
                .andExpect(jsonPath("$.correlationId").exists());
    }


    private static Jwt jwt(String tokenValue, String username, List<String> practices, String... roles) {
        Instant now = Instant.now();
        return Jwt.withTokenValue(tokenValue)
                .header("alg", "none")
                .subject("user-" + username)
                .claim("preferred_username", username)
                .claim("practices", practices)
                .claim("realm_access", Map.of("roles", List.of(roles)))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .build();
    }

}
