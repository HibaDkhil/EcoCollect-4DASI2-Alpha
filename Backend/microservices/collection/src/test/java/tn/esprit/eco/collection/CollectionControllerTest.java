package tn.esprit.eco.collection;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.eco.collection.client.RecyclingClient;
import tn.esprit.eco.collection.repository.CollectionRequestRepository;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class CollectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CollectionRequestRepository requestRepository;

    @MockBean
    private RecyclingClient recyclingClient;

    @BeforeEach
    void setUp() {
        requestRepository.deleteAll();
    }

    private static final String REQUEST_JSON = """
            {"citizenId":"citizen-42","description":"Bulky waste","latitude":36.8,"longitude":10.18}""";

    private long createRequest(String json) throws Exception {
        String body = mockMvc.perform(post("/api/collections/requests")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private long createTask(long requestId, String json) throws Exception {
        String body = mockMvc.perform(post("/api/collections/requests/" + requestId + "/tasks")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void requestCrudLifecycleWorks() throws Exception {
        long id = createRequest(REQUEST_JSON);

        mockMvc.perform(get("/api/collections/requests/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.citizenId").value("citizen-42"));

        mockMvc.perform(get("/api/collections/requests").param("status", "PENDING").param("citizenId", "citizen-42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/api/collections/requests/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"citizenId":"citizen-42","description":"Updated description"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated description"));

        mockMvc.perform(patch("/api/collections/requests/" + id + "/status").param("status", "ACCEPTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        // no longer PENDING -> cannot be edited
        mockMvc.perform(put("/api/collections/requests/" + id)
                        .contentType(MediaType.APPLICATION_JSON).content(REQUEST_JSON))
                .andExpect(status().isConflict());

        // COMPLETED can't be set by hand
        mockMvc.perform(patch("/api/collections/requests/" + id + "/status").param("status", "COMPLETED"))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/collections/requests/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/collections/requests/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidRequests() throws Exception {
        mockMvc.perform(post("/api/collections/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"citizenId":"","description":""}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.citizenId").exists())
                .andExpect(jsonPath("$.validationErrors.description").exists());

        mockMvc.perform(post("/api/collections/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"citizenId":"c1","description":"d","latitude":36.8}"""))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/collections/requests").param("status", "NOPE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void taskFlowCompletesTheRequest() throws Exception {
        long requestId = createRequest(REQUEST_JSON);
        long taskId = createTask(requestId, """
                {"agentId":"agent-7","scheduledDate":"2030-01-10T09:00:00"}""");

        mockMvc.perform(get("/api/collections/requests/" + requestId))
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
        mockMvc.perform(get("/api/collections/tasks/" + taskId))
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.agentId").value("agent-7"))
                .andExpect(jsonPath("$.requestId").value(requestId));

        // can't complete before starting
        mockMvc.perform(patch("/api/collections/tasks/" + taskId + "/complete")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"collectedWeight\":12.5}"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/collections/tasks/" + taskId + "/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // weight is required and must be positive
        mockMvc.perform(patch("/api/collections/tasks/" + taskId + "/complete")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"collectedWeight\":-1}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/collections/tasks/" + taskId + "/complete")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"collectedWeight\":12.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.collectedWeight").value(12.5))
                .andExpect(jsonPath("$.completedDate").exists());

        mockMvc.perform(get("/api/collections/requests/" + requestId))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(patch("/api/collections/tasks/" + taskId + "/cancel"))
                .andExpect(status().isConflict());
    }

    @Test
    void unassignedTaskCanBeAssignedAndFilteredByAgent() throws Exception {
        long requestId = createRequest(REQUEST_JSON);
        long taskId = createTask(requestId, "{}");

        mockMvc.perform(get("/api/collections/tasks/" + taskId))
                .andExpect(jsonPath("$.status").value("UNASSIGNED"));

        mockMvc.perform(patch("/api/collections/tasks/" + taskId + "/start"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/collections/tasks/" + taskId + "/assign").param("agentId", "agent-9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));

        mockMvc.perform(get("/api/collections/tasks").param("agentId", "agent-9").param("status", "ASSIGNED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/collections/requests/" + requestId + "/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void cancellingARequestCancelsItsOpenTasks() throws Exception {
        long requestId = createRequest(REQUEST_JSON);
        long taskId = createTask(requestId, "{\"agentId\":\"agent-1\"}");

        mockMvc.perform(patch("/api/collections/requests/" + requestId + "/status").param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(get("/api/collections/tasks/" + taskId))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // a cancelled request cannot receive new tasks
        mockMvc.perform(post("/api/collections/requests/" + requestId + "/tasks")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isConflict());
    }

    @Test
    void scheduleLifecycleWorks() throws Exception {
        long requestId = createRequest(REQUEST_JSON);
        long taskId = createTask(requestId, "{\"agentId\":\"agent-1\"}");

        mockMvc.perform(get("/api/collections/tasks/" + taskId + "/schedule")).andExpect(status().isNotFound());

        mockMvc.perform(put("/api/collections/tasks/" + taskId + "/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startTime\":\"2030-01-10T11:00:00\",\"endTime\":\"2030-01-10T09:00:00\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/collections/tasks/" + taskId + "/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startTime\":\"2030-01-10T09:00:00\",\"endTime\":\"2030-01-10T11:00:00\",\"notes\":\"Big truck\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(taskId))
                .andExpect(jsonPath("$.notes").value("Big truck"));

        // second PUT replaces the existing schedule (one schedule per task)
        mockMvc.perform(put("/api/collections/tasks/" + taskId + "/schedule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startTime\":\"2030-01-11T09:00:00\",\"endTime\":\"2030-01-11T10:00:00\",\"notes\":\"Moved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes").value("Moved"));

        mockMvc.perform(get("/api/collections/tasks/" + taskId))
                .andExpect(jsonPath("$.schedule.notes").value("Moved"));

        mockMvc.perform(delete("/api/collections/tasks/" + taskId + "/schedule")).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/collections/tasks/" + taskId + "/schedule")).andExpect(status().isNotFound());
    }

    @Test
    void nearbyRecyclingCentersUsesRecyclingService() throws Exception {
        when(recyclingClient.findNearbyCenters(anyDouble(), anyDouble()))
                .thenReturn(List.of(Map.of("id", 1, "name", "Tunis Green Center")));

        long id = createRequest(REQUEST_JSON);
        mockMvc.perform(get("/api/collections/requests/" + id + "/recycling-centers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Tunis Green Center"));

        long noCoords = createRequest("{\"citizenId\":\"c1\",\"description\":\"No location\"}");
        mockMvc.perform(get("/api/collections/requests/" + noCoords + "/recycling-centers"))
                .andExpect(status().isBadRequest());
    }
}
