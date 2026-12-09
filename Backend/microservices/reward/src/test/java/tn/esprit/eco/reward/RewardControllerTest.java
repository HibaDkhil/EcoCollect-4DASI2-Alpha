package tn.esprit.eco.reward;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.eco.reward.dto.AwardPointsRequest;
import tn.esprit.eco.reward.dto.CatalogItemRequest;
import tn.esprit.eco.reward.dto.RedeemRewardRequest;
import tn.esprit.eco.reward.repository.RewardCatalogItemRepository;
import tn.esprit.eco.reward.repository.RewardProfileRepository;
import tn.esprit.eco.reward.repository.RewardTransactionRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class RewardControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private RewardProfileRepository profileRepository;
    @Autowired private RewardTransactionRepository transactionRepository;
    @Autowired private RewardCatalogItemRepository catalogRepository;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        profileRepository.deleteAll();
        catalogRepository.deleteAll();
    }

    @Test
    void awardAndRedeemFlowWorks() throws Exception {
        CatalogItemRequest itemReq = new CatalogItemRequest("Eco Bottle", "Stainless steel bottle", 120, true);
        String catalogJson = mockMvc.perform(post("/api/rewards/catalog")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemReq)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long itemId = objectMapper.readTree(catalogJson).get("id").asLong();

        AwardPointsRequest awardReq = new AwardPointsRequest("u-1", "Amira", 150, "Joined cleanup", "campaign", "c-1");
        mockMvc.perform(post("/api/rewards/award")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(awardReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPoints").value(150))
                .andExpect(jsonPath("$.badgeLevel").value("SILVER"));

        mockMvc.perform(post("/api/rewards/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RedeemRewardRequest("u-1", itemId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPoints").value(30))
                .andExpect(jsonPath("$.badgeLevel").value("BRONZE"));

        // Redeeming again without enough points must return 409 Conflict
        mockMvc.perform(post("/api/rewards/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RedeemRewardRequest("u-1", itemId))))
                .andExpect(status().isConflict());
    }
}
