package com.benefitsync.api.api;

import com.benefitsync.api.security.TokenService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthApiTest extends ApiTestSupport {
    @Autowired
    private JwtEncoder jwtEncoder;

    @Test
    void loginReturnsAOneHourTokenThatOpensTheApi() throws Exception {
        String body = login("test.maya", password)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.employeeId").value("emp-1001"))
                .andReturn().getResponse().getContentAsString();

        JsonNode response = json.readTree(body);
        Duration lifetime = Duration.between(Instant.now(), Instant.parse(response.get("expiresAt").asText()));
        assertThat(lifetime).isBetween(Duration.ofMinutes(59), Duration.ofMinutes(60));
        assertThat(body).doesNotContainIgnoringCase("password");

        getAs(response.get("token").asText(), "/api/plans").andExpect(status().isOk());
    }

    @Test
    void wrongUsernameAndWrongPasswordGiveTheSameError() throws Exception {
        JsonNode unknownUser = errorBody(login("no.such.user", password).andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString());
        JsonNode wrongPassword = errorBody(login("test.maya", "not-" + password).andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString());

        assertThat(unknownUser).isEqualTo(wrongPassword);
        assertThat(unknownUser.get("message").asText()).isEqualTo("Invalid username or password.");
    }

    @Test
    void everyApiRouteExceptLoginNeedsAToken() throws Exception {
        mvc.perform(get("/api/plans")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/enrollment/current")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/enrollment").contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Login required."));
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        // Correctly signed, but its hour ended a minute ago (relative to now, not a fixed date).
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(TokenService.ISSUER).subject("test.maya")
                .issuedAt(now.minus(Duration.ofMinutes(61))).expiresAt(now.minus(Duration.ofMinutes(1)))
                .claim(TokenService.ROLES_CLAIM, List.of("EMPLOYEE"))
                .claim(TokenService.EMPLOYEE_ID_CLAIM, "emp-1001")
                .build();
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        getAs(expired, "/api/enrollment/current")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Your session is invalid or has expired. Please log in again."));
    }

    @Test
    void tamperedTokenCannotGrantAdmin() throws Exception {
        String token = tokenFor("test.maya");
        getAs(token, "/api/admin/stats").andExpect(status().isForbidden()); // genuine employee token

        // Rewrite the payload to claim ADMIN but keep the original signature.
        String[] parts = token.split("\\.");
        ObjectNode payload = (ObjectNode) json.readTree(Base64.getUrlDecoder().decode(parts[1]));
        payload.putArray(TokenService.ROLES_CLAIM).add("ADMIN");
        String forgedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.writeValueAsString(payload).getBytes(StandardCharsets.UTF_8));
        String tampered = parts[0] + "." + forgedPayload + "." + parts[2];

        getAs(tampered, "/api/admin/stats").andExpect(status().isUnauthorized());
    }

    private JsonNode errorBody(String body) throws Exception {
        ObjectNode node = (ObjectNode) json.readTree(body);
        node.remove("timestamp"); // the only field allowed to differ
        return node;
    }
}
