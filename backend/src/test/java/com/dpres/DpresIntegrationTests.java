package com.dpres;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DpresIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicDisastersAndFirstAidAccessible() throws Exception {
        mockMvc.perform(get("/api/disasters")).andExpect(status().isOk());
        mockMvc.perform(get("/api/first-aid")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student@dpres.edu", roles = {"STUDENT"})
    void studentCannotAccessAdminOrTeacherEndpoints() throws Exception {
        mockMvc.perform(get("/api/analytics/summary")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/institutions")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users/students-progress")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "teacher@dpres.edu", roles = {"TEACHER"})
    void teacherCanAccessTeacherSummaryButNotAdminInstitutions() throws Exception {
        mockMvc.perform(get("/api/analytics/teacher-summary")).andExpect(status().isOk());
        mockMvc.perform(get("/api/institutions")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@dpres.edu", roles = {"ADMIN"})
    void adminCanAccessInstitutionsAndReports() throws Exception {
        mockMvc.perform(get("/api/institutions")).andExpect(status().isOk());
        mockMvc.perform(get("/api/analytics/summary")).andExpect(status().isOk());
        mockMvc.perform(get("/api/reports/export/csv")).andExpect(status().isOk());
        mockMvc.perform(get("/api/reports/export/pdf")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student@dpres.edu", roles = {"STUDENT"})
    void aiAssistantRespondsToEarthquakeQuery() throws Exception {
        mockMvc.perform(post("/api/assistant/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What should I do during an earthquake?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").exists());
    }
}
