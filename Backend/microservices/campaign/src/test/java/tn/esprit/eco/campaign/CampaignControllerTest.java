package tn.esprit.eco.campaign;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.eco.campaign.dto.CampaignRequest;
import tn.esprit.eco.campaign.entity.CampaignStatus;
import tn.esprit.eco.campaign.repository.CampaignRepository;

import java.time.LocalDate;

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
class CampaignControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CampaignRepository campaignRepository;

    @BeforeEach
    void setUp() {
        campaignRepository.deleteAll();
    }

    @Test
    void fullCrudLifecycleWorks() throws Exception {
        CampaignRequest createReq = new CampaignRequest();
        createReq.setTitle("Beach Cleanup");
        createReq.setDescription("Clean plastic waste along the shore.");
        createReq.setLocation("La Marsa");
        createReq.setStartDate(LocalDate.of(2026, 7, 1));
        createReq.setEndDate(LocalDate.of(2026, 7, 2));
        createReq.setTargetParticipants(40);

        String responseBody = mockMvc.perform(post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Beach Cleanup"))
                .andExpect(jsonPath("$.status").value("UPCOMING"))
                .andReturn().getResponse().getContentAsString();

        Long createdId = objectMapper.readTree(responseBody).get("id").asLong();

        mockMvc.perform(get("/api/campaigns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/campaigns/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("La Marsa"));

        createReq.setTitle("Beach Cleanup Updated");
        createReq.setStatus(CampaignStatus.ACTIVE);
        mockMvc.perform(put("/api/campaigns/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Beach Cleanup Updated"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(patch("/api/campaigns/{id}/status", createdId)
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(delete("/api/campaigns/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/campaigns/{id}", createdId))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidDatesAndMissingFields() throws Exception {
        CampaignRequest badReq = new CampaignRequest();
        badReq.setTitle("Invalid Dates");
        badReq.setDescription("End before start");
        badReq.setStartDate(LocalDate.of(2026, 8, 10));
        badReq.setEndDate(LocalDate.of(2026, 8, 5));

        mockMvc.perform(post("/api/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badReq)))
                .andExpect(status().isBadRequest());
    }
}
