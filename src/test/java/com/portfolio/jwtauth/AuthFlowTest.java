package com.portfolio.jwtauth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.jwtauth.model.User;
import com.portfolio.jwtauth.security.JwtUtil;
import com.portfolio.jwtauth.service.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @Autowired UserRepository repo;
    @Autowired JwtUtil jwtUtil;

    private String body(String u, String e, String p) {
        return "{\"username\":\"" + u + "\",\"email\":\"" + e + "\",\"password\":\"" + p + "\"}";
    }

    private MvcResult register(String u) throws Exception {
        return mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content(body(u, u + "@x.com", "pw12345"))).andReturn();
    }

    @Test
    void helloRequiresValidToken() throws Exception {
        mvc.perform(get("/api/auth/hello")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/hello").header("Authorization", "Bearer garbage"))
            .andExpect(status().isUnauthorized());

        MvcResult r = register("carol");
        JsonNode json = om.readTree(r.getResponse().getContentAsString());
        mvc.perform(get("/api/auth/hello").header("Authorization", "Bearer " + json.get("token").asText()))
            .andExpect(status().isOk());
    }

    @Test
    void duplicateRegistrationIs409() throws Exception {
        register("dave");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content(body("dave", "other@x.com", "pw12345"))).andExpect(status().isConflict());
    }

    @Test
    void badLoginIs401AndInvalidBodyIs400() throws Exception {
        register("erin");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"erin\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"\",\"email\":\"bad\",\"password\":\"\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void adminEndpointEnforcesRoles() throws Exception {
        JsonNode user = om.readTree(register("frank").getResponse().getContentAsString());
        mvc.perform(get("/api/auth/admin").header("Authorization", "Bearer " + user.get("token").asText()))
            .andExpect(status().isForbidden());

        User u = repo.findByUsername("frank").orElseThrow();
        u.setRole(User.Role.ADMIN);
        repo.save(u);
        String adminToken = jwtUtil.generateToken("frank", "ADMIN");
        mvc.perform(get("/api/auth/admin").header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk());
    }
}
