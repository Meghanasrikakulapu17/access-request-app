package com.vigilstack.accessrequest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AccessRequestApiTest {

    @Autowired MockMvc mvc;

    /** Creates a request through the API and returns its id. */
    private long createRequest() throws Exception {
        String json = """
                {"requesterName":"Asha","system":"GITHUB","reason":"Need repo access for project"}""";
        String response = mvc.perform(post("/api/requests").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    @Test
    void createRequest_startsAsPending() throws Exception {
        String json = """
                {"requesterName":"Asha","system":"AWS","reason":"Deploy the website"}""";
        mvc.perform(post("/api/requests").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.system").value("AWS"));
    }

    @Test
    void createRequest_withBlankName_returns400() throws Exception {
        String json = """
                {"requesterName":"  ","system":"SLACK","reason":"Chat with team"}""";
        mvc.perform(post("/api/requests").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void manager_canApprove_andHistoryShowsWhoAndWhen() throws Exception {
        long id = createRequest();
        mvc.perform(post("/api/requests/" + id + "/approve").header("X-Role", "MANAGER")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"managerName\":\"Ravi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.decidedBy").value("Ravi"));

        mvc.perform(get("/api/requests/" + id + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].action").value("CREATED"))
                .andExpect(jsonPath("$[0].actor").value("Asha"))
                .andExpect(jsonPath("$[1].action").value("APPROVED"))
                .andExpect(jsonPath("$[1].actor").value("Ravi"))
                .andExpect(jsonPath("$[1].createdAt").exists());
    }

    @Test
    void reject_withoutReason_returns400() throws Exception {
        long id = createRequest();
        mvc.perform(post("/api/requests/" + id + "/reject").header("X-Role", "MANAGER")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"managerName\":\"Ravi\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reject_withReason_savesReason() throws Exception {
        long id = createRequest();
        mvc.perform(post("/api/requests/" + id + "/reject").header("X-Role", "MANAGER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"managerName\":\"Ravi\",\"reason\":\"Not needed for your role\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value("Not needed for your role"));
    }

    @Test
    void employee_cannotApprove_returns403() throws Exception {
        long id = createRequest();
        mvc.perform(post("/api/requests/" + id + "/approve").header("X-Role", "EMPLOYEE")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"managerName\":\"Asha\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void approvingTwice_returns409() throws Exception {
        long id = createRequest();
        String body = "{\"managerName\":\"Ravi\"}";
        mvc.perform(post("/api/requests/" + id + "/approve").header("X-Role", "MANAGER")
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(post("/api/requests/" + id + "/approve").header("X-Role", "MANAGER")
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
    }
}
