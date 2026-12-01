package com.oudhtrade.admin.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.oudhtrade.admin.config.CorsConfig;
import com.oudhtrade.admin.config.CorsConfig;
import com.oudhtrade.admin.exception.GlobalExceptionHandler;
import com.oudhtrade.admin.exception.ResourceNotFoundException;
import com.oudhtrade.admin.filter.RequestLoggingFilter;
import com.oudhtrade.admin.service.ChecklistService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ChecklistController.class)
@Import({CorsConfig.class, GlobalExceptionHandler.class, RequestLoggingFilter.class})
class ChecklistControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private ChecklistService checklistService;

    @Test
    void checklistEndpointDoesNotRequireLogin() throws Exception {
        when(checklistService.findAll(null, null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/checklists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void missingChecklistReturnsJson404() throws Exception {
        UUID id = UUID.randomUUID();
        when(checklistService.findById(id)).thenThrow(new ResourceNotFoundException("Checklist not found."));

        mockMvc.perform(get("/api/checklists/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Checklist not found."));
    }

    @Test
    void invalidDraftReturnsJson400WithoutCallingService() throws Exception {
        StringBuilder documents = new StringBuilder("[");
        for (int i = 0; i < 31; i++) {
            if (i > 0) documents.append(',');
            documents.append("\"Document ").append(i).append('"');
        }
        documents.append(']');

        mockMvc.perform(put("/api/checklists/{id}/draft", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"documents\":" + documents + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("documents must contain no more than 30 items."));
    }
}
