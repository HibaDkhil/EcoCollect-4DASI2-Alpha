package tn.esprit.eco.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.eco.report.dto.ReportRequest;
import tn.esprit.eco.report.entity.ReportCategory;
import tn.esprit.eco.report.entity.ReportStatus;
import tn.esprit.eco.report.repository.ReportRepository;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReportRepository reportRepository;

    @BeforeEach
    void setUp() {
        reportRepository.deleteAll();
    }

    @Test
    void fullCrudLifecycleWorks() throws Exception {
        ReportRequest createReq = new ReportRequest();
        createReq.setTitle("Illegal dumping near river");
        createReq.setDescription("Large pile of construction waste found.");
        createReq.setCategory(ReportCategory.ILLEGAL_DUMPING);
        createReq.setLocation("Oued Medjerda");
        createReq.setReporterId("citizen-1");

        String responseBody = mockMvc.perform(post("/api/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Illegal dumping near river"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();

        Long createdId = objectMapper.readTree(responseBody).get("id").asLong();

        mockMvc.perform(get("/api/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/reports/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("ILLEGAL_DUMPING"));

        createReq.setTitle("Illegal dumping updated");
        createReq.setStatus(ReportStatus.IN_REVIEW);
        mockMvc.perform(put("/api/reports/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Illegal dumping updated"))
                .andExpect(jsonPath("$.status").value("IN_REVIEW"));

        mockMvc.perform(patch("/api/reports/{id}/status", createdId)
                        .param("status", "VALIDATED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VALIDATED"));

        mockMvc.perform(delete("/api/reports/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/reports/{id}", createdId))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        ReportRequest badReq = new ReportRequest();
        badReq.setTitle("");
        badReq.setDescription("Missing title");
        badReq.setCategory(ReportCategory.OTHER);

        mockMvc.perform(post("/api/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badReq)))
                .andExpect(status().isBadRequest());
    }
}
