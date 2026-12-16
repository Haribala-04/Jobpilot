package com.jobpilot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-end checks of authentication, authorisation and input validation against an in-memory database. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiSecurityIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String register(String email) throws Exception {
        String body = mapper.writeValueAsString(java.util.Map.of("email", email, "password", "Password123", "fullName", "Test User"));
        MvcResult r = mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn();
        JsonNode json = mapper.readTree(r.getResponse().getContentAsString());
        assertNotNull(json.get("token").asText());
        return json.get("token").asText();
    }

    private static String unique() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/api/v1/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void protectedEndpointsRequireAToken() throws Exception {
        mvc.perform(get("/api/v1/profile")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/jobs")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/profile").header("Authorization", "Bearer not-a-real-token")).andExpect(status().isUnauthorized());
    }

    @Test
    void registerLoginAndReadProfile() throws Exception {
        String email = unique();
        String token = register(email);
        mvc.perform(get("/api/v1/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email));
        String login = mapper.writeValueAsString(java.util.Map.of("email", email, "password", "Password123"));
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(login)).andExpect(status().isOk());
    }

    @Test
    void wrongPasswordIsRejectedWithoutRevealingWhetherTheEmailExists() throws Exception {
        String email = unique();
        register(email);
        String bad = mapper.writeValueAsString(java.util.Map.of("email", email, "password", "WrongPassword1"));
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Invalid email or password"));
        String unknown = mapper.writeValueAsString(java.util.Map.of("email", unique(), "password", "WrongPassword1"));
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(unknown))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void registrationValidatesInput() throws Exception {
        String body = mapper.writeValueAsString(java.util.Map.of("email", "not-an-email", "password", "short", "fullName", "X"));
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        String email = unique();
        register(email);
        String body = mapper.writeValueAsString(java.util.Map.of("email", email, "password", "Password123", "fullName", "Again"));
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
    }

    @Test
    void jobSeekerCannotUseAdminEndpoints() throws Exception {
        String token = register(unique());
        mvc.perform(get("/api/v1/admin/users").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/admin/sources/1/run").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/stats")).andExpect(status().isUnauthorized());
    }

    @Test
    void resumeUploadRejectsUnsupportedAndSpoofedFiles() throws Exception {
        String token = register(unique());
        MockMultipartFile exe = new MockMultipartFile("file", "malware.exe", "application/octet-stream", new byte[]{1, 2, 3, 4, 5, 6});
        mvc.perform(multipart("/api/v1/resumes").file(exe).header("Authorization", "Bearer " + token)).andExpect(status().isBadRequest());
        MockMultipartFile fakePdf = new MockMultipartFile("file", "resume.pdf", "application/pdf", "this is not a pdf".getBytes());
        mvc.perform(multipart("/api/v1/resumes").file(fakePdf).header("Authorization", "Bearer " + token)).andExpect(status().isBadRequest());
    }

    @Test
    void jobsListIsEmptyWhenNothingHasBeenCollected() throws Exception {
        String token = register(unique());
        mvc.perform(get("/api/v1/jobs").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        MvcResult r = mvc.perform(get("/api/v1/dashboard/summary").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn();
        assertEquals(0, mapper.readTree(r.getResponse().getContentAsString()).get("totalJobs").asInt());
    }

    @Test
    void usersCannotSeeEachOthersApplications() throws Exception {
        String a = register(unique());
        String b = register(unique());
        mvc.perform(get("/api/v1/applications/1/history").header("Authorization", "Bearer " + a)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/applications").header("Authorization", "Bearer " + b))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }
}
