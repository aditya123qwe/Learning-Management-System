package com.genc.lmsps;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test — logs in as admin123, creates course, registers student, enrolls.
 * Verifies full enrollment flow works in the monolith.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EnrollmentFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullEnrollmentFlow() throws Exception {
        // 1. Login and extract JWT
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin123\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String token = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.data.accessToken");
        String bearer = "Bearer " + token;

        // 2. Create a course
        mockMvc.perform(post("/api/enrollment/courses")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseCode\":\"IT101\",\"courseName\":\"Intro IT\",\"credits\":3,\"maxCapacity\":30}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.courseCode").value("IT101"));

        // 3. Enroll a new student in one step
        mockMvc.perform(post("/api/enrollment/enrollments/new-student")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Test Student\",\"program\":\"IT\",\"semester\":1,\"courseCode\":\"IT101\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.courseCode").value("IT101"))
                .andExpect(jsonPath("$.data.autoProvisioned").value(true));
    }
}

