package com.esprit.candidature.api;

import com.esprit.candidature.dto.Address;
import com.esprit.candidature.dto.Candidate;
import com.esprit.candidature.dto.JobResponse;
import com.esprit.candidature.foreignClient.CandidatClient;
import com.esprit.candidature.foreignClient.JobClient;
import com.esprit.candidature.repository.CandidatureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class CandidatureApiTests {

    private static final String APPLICATIONS_URL = "/mic3/candidature/applications";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CandidatureRepository candidatures;

    @MockitoBean
    private CandidatClient candidatClient;

    @MockitoBean
    private JobClient jobClient;

    @BeforeEach
    void clearDatabase() {
        candidatures.deleteAll();
    }

    @Test
    void createsOnceAndRejectsDuplicate() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(new Candidate(
                1L,
                "Badia",
                "Abouhdid",
                "badia@example.com",
                new Address(1L, "Avenue Habib Bourguiba", "12B", "1001", 1L)));
        when(jobClient.findById(1L)).thenReturn(new JobResponse(
                1L, "Développeur Java", "Description", true, LocalDate.now()));
        String request = """
                {
                  "candidateId": 1,
                  "jobId": 1,
                  "motivation": "Motivation"
                }
                """;

        mockMvc.perform(post(APPLICATIONS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.candidateId").value(1))
                .andExpect(jsonPath("$.motivation").value("Motivation"));

        mockMvc.perform(post(APPLICATIONS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsFutureApplicationDate() throws Exception {
        String request = """
                {
                  "candidateId": 1,
                  "jobId": 1,
                  "motivation": "Motivation",
                  "applicationDate": "2999-01-01"
                }
                """;

        mockMvc.perform(post(APPLICATIONS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void publishesOpenApiSpecification() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/mic3/candidature/applications'].post").exists());
    }
}
