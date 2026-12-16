package com.careflow.patient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    }

    @Test
    void flywayCreatesPatientTable() {
        Integer applied = jdbcTemplate.queryForObject(
                "select count(*) from flyway_schema_history where success", Integer.class
        );
        String table = jdbcTemplate.queryForObject(
                "select to_regclass('public.patient')::text", String.class);
        assertThat(applied).isEqualTo(1);
        assertThat(table).isEqualTo("patient");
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
