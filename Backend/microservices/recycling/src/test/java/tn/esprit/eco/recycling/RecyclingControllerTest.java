package tn.esprit.eco.recycling;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.eco.recycling.dto.RecyclingCenterRequest;
import tn.esprit.eco.recycling.dto.RecyclingRecordRequest;
import tn.esprit.eco.recycling.entity.MaterialType;
import tn.esprit.eco.recycling.repository.RecyclingCenterRepository;
import tn.esprit.eco.recycling.repository.RecyclingRecordRepository;

import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RecyclingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RecyclingRecordRepository recordRepository;

    @Autowired
    private RecyclingCenterRepository centerRepository;

    @BeforeEach
    void setUp() {
        recordRepository.deleteAll();
        centerRepository.deleteAll();
    }

    @Test
    void centerCrudAndNearbyAndRecordFlowWorks() throws Exception {
        RecyclingCenterRequest req = new RecyclingCenterRequest(
                "Tunis Hub", "10 Rue de Tunis", "Tunis",
                36.8065, 10.1815, Set.of(MaterialType.PLASTIC, MaterialType.GLASS),
                3000.0, true, "+216 71 111 222"
        );

        String created = mockMvc.perform(post("/api/recycling/centers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();

        Long centerId = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/recycling-centers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/recycling/centers/nearby")
                        .param("latitude", "36.80")
                        .param("longitude", "10.18")
                        .param("radiusKm", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].distanceKm").exists());

        RecyclingRecordRequest recordReq = new RecyclingRecordRequest(centerId, "citizen", MaterialType.PLASTIC, 5.0);
        mockMvc.perform(post("/api/recycling/records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recordReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pointsEarned").value(50));

        // Unaccepted material should return 400
        RecyclingRecordRequest badMaterial = new RecyclingRecordRequest(centerId, "citizen", MaterialType.ELECTRONICS, 2.0);
        mockMvc.perform(post("/api/recycling/records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badMaterial)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/recycling/centers/{id}", centerId))
                .andExpect(status().isNoContent());
    }
}
