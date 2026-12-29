package com.benefitsync.api.api;

import com.benefitsync.api.model.AppUser;
import com.benefitsync.api.model.Role;
import com.benefitsync.api.repository.AppUserRepository;
import com.benefitsync.api.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Integration tests call the real HTTP endpoints (MockMvc) with the real
 * security rules and a database migrated by Flyway. Each test runs in a
 * transaction that is rolled back, and creates its own users with random
 * throwaway passwords, so tests share no state and need no secrets.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
abstract class ApiTestSupport {
    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected ObjectMapper json;
    @Autowired
    private AppUserRepository users;
    @Autowired
    private EmployeeRepository employees;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Random per test run; never written anywhere. */
    protected final String password = UUID.randomUUID().toString();

    @BeforeEach
    void createTestUsers() {
        createUser("test.maya", Role.EMPLOYEE, "emp-1001");   // seeded: Premium Health, 273.00
        createUser("test.jordan", Role.EMPLOYEE, "emp-1002"); // seeded: Basic Health, 157.00
        createUser("test.noah", Role.EMPLOYEE, "emp-1005");   // seeded: no enrollment
        createUser("test.admin", Role.ADMIN, null);
    }

    private void createUser(String username, Role role, String employeeId) {
        users.save(new AppUser(username, passwordEncoder.encode(password), role,
                employeeId == null ? null : employees.getReferenceById(employeeId)));
    }

    protected ResultActions login(String username, String pw) throws Exception {
        return mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("username", username, "password", pw))));
    }

    protected String tokenFor(String username) throws Exception {
        String body = login(username, password).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("token").asText();
    }

    protected ResultActions getAs(String token, String path) throws Exception {
        return mvc.perform(get(path).header("Authorization", "Bearer " + token));
    }

    protected ResultActions postAs(String token, String path, String body) throws Exception {
        return mvc.perform(post(path).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    protected JsonNode currentEnrollmentOf(String token) throws Exception {
        return json.readTree(getAs(token, "/api/enrollment/current").andReturn().getResponse().getContentAsString());
    }
}
