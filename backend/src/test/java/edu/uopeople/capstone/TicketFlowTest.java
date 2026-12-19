package edu.uopeople.capstone;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"app.db.path=target/unit4-test.db"})
@AutoConfigureMockMvc
class TicketFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockitoBean ClassifierClient classifier;

    private JsonNode create(String body) throws Exception {
        String response = mvc.perform(post("/api/tickets").with(user("alice").roles("REQUESTER"))
            .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(response);
    }

    @Test
    void creationRedactsBeforeStorageAndInferenceAndEnforcesOwnership() throws Exception {
        when(classifier.predict(anyString())).thenReturn(new ClassifierClient.Prediction("NETWORK", "MOCK_FIXED_NETWORK", "mock-v1"));
        JsonNode ticket = create("{\"subject\":\"Synthetic VPN issue\",\"description\":\"password:secret123 token=abc987 VPN fails\"}");
        String id = ticket.get("id").asText();
        assertEquals("PENDING_REVIEW", ticket.get("status").asText());
        assertEquals("NETWORK", ticket.get("predictedCategory").asText());
        assertFalse(ticket.toString().contains("secret123"));
        assertFalse(ticket.toString().contains("abc987"));
        ArgumentCaptor<String> sent = ArgumentCaptor.forClass(String.class);
        verify(classifier).predict(sent.capture());
        assertFalse(sent.getValue().contains("secret123"));
        assertFalse(sent.getValue().contains("abc987"));
        mvc.perform(get("/api/tickets/{id}", id).with(user("alice").roles("REQUESTER")))
            .andExpect(status().isOk());
        mvc.perform(get("/api/tickets/{id}", id).with(user("bob").roles("REQUESTER")))
            .andExpect(status().isForbidden());
        mvc.perform(get("/api/tickets/{id}", id).with(user("admin").roles("ADMIN")))
            .andExpect(status().isForbidden());
    }

    @Test
    void manualFallbackCanBeRoutedOnlyByAgentWithVersionCheck() throws Exception {
        when(classifier.predict(anyString())).thenReturn(null);
        JsonNode ticket = create("{\"subject\":\"Synthetic laptop issue\",\"description\":\"Laptop will not boot\"}");
        String id = ticket.get("id").asText();
        assertEquals("NEEDS_MANUAL_CLASSIFICATION", ticket.get("status").asText());
        String review = "{\"category\":\"HARDWARE\",\"expectedVersion\":0}";
        mvc.perform(post("/api/tickets/{id}/review", id).with(user("alice").roles("REQUESTER"))
            .contentType(MediaType.APPLICATION_JSON).content(review)).andExpect(status().isForbidden());
        mvc.perform(post("/api/tickets/{id}/review", id).with(user("agent").roles("AGENT"))
            .contentType(MediaType.APPLICATION_JSON).content(review))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ROUTED"))
            .andExpect(jsonPath("$.team").value("HARDWARE_SUPPORT"));
        mvc.perform(post("/api/tickets/{id}/review", id).with(user("agent").roles("AGENT"))
            .contentType(MediaType.APPLICATION_JSON).content(review)).andExpect(status().isConflict());
        mvc.perform(get("/api/tickets/{id}/audit", id).with(user("agent").roles("AGENT")))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].action").value("HUMAN_REVIEW"))
            .andExpect(jsonPath("$[0].finalCategory").value("HARDWARE"));
    }

    @Test
    void invalidPayloadAndMissingReviewVersionAreRejected() throws Exception {
        mvc.perform(post("/api/tickets").with(user("alice").roles("REQUESTER"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"subject\":\"\",\"description\":\"x\"}"))
            .andExpect(status().isBadRequest());
        JsonNode ticket = create("{\"subject\":\"Synthetic case\",\"description\":\"Issue description\"}");
        mvc.perform(post("/api/tickets/{id}/review", ticket.get("id").asText()).with(user("agent").roles("AGENT"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"category\":\"SOFTWARE\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void localUiLoadsWithoutCredentialsButTicketApiStillRequiresAuthentication() throws Exception {
        mvc.perform(get("/ui/index.html"))
            .andExpect(status().isOk());
        mvc.perform(get("/ui/app.js"))
            .andExpect(status().isOk());
        mvc.perform(get("/api/tickets"))
            .andExpect(status().isUnauthorized());
    }
}
