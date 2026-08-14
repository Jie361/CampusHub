package org.example.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthTaskOrderReviewIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void completeMainFlow() throws Exception {
        int userA = register("20261001", "13800001001", "UserA");
        String tokenA = login("20261001");
        int taskId = publishTask(tokenA, "Express pickup");

        int userB = register("20261002", "13800001002", "UserB");
        String tokenB = login("20261002");
        int orderId = acceptTask(tokenB, taskId);

        mockMvc.perform(post("/orders/" + orderId + "/complete-request")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WAITING_CONFIRM"));

        mockMvc.perform(post("/orders/" + orderId + "/confirm")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("FINISHED"));

        review(tokenA, orderId, userB, 5);
        review(tokenB, orderId, userA, 4);

        mockMvc.perform(get("/users/credit").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.creditScore").value(101));

        mockMvc.perform(get("/notifications").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void protectedEndpointRequiresToken() throws Exception {
        mockMvc.perform(get("/users/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void invalidRegisterRequestIsRejected() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("password", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void publisherCannotAcceptOwnTask() throws Exception {
        register("20261003", "13800001003", "UserC");
        String token = login("20261003");
        int taskId = publishTask(token, "Self accept check");

        mockMvc.perform(post("/tasks/" + taskId + "/accept")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(2004));
    }

    private int register(final String studentId, final String phone, final String nickname) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "studentId", studentId,
                                "phone", phone,
                                "nickname", nickname,
                                "password", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        return read(result).at("/data/userId").asInt();
    }

    private String login(final String account) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("account", account, "password", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        return read(result).at("/data/token").asText();
    }

    private int publishTask(final String token, final String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "title", title,
                                "description", "Small package",
                                "category", "EXPRESS",
                                "location", "Building 3",
                                "reward", "10"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("OPEN"))
                .andReturn();
        return read(result).at("/data/taskId").asInt();
    }

    private int acceptTask(final String token, final int taskId) throws Exception {
        MvcResult result = mockMvc.perform(post("/tasks/" + taskId + "/accept")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"))
                .andReturn();
        return read(result).at("/data/orderId").asInt();
    }

    private void review(final String token, final int orderId, final int targetUserId, final int rating) throws Exception {
        mockMvc.perform(post("/reviews")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "orderId", orderId,
                                "targetUserId", targetUserId,
                                "rating", rating,
                                "comment", "Good"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    private String json(final Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private JsonNode read(final MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}
