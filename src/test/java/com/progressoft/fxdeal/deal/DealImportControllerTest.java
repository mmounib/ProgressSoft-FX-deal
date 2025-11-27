package com.progressoft.fxdeal.deal;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.progressoft.fxdeal.common.GlobalExceptionHandler;
import com.progressoft.fxdeal.deal.api.DealImportRequest;
import com.progressoft.fxdeal.deal.api.DealImportSummary;
import com.progressoft.fxdeal.deal.api.DealProcessingResult;
import com.progressoft.fxdeal.deal.api.DealProcessingStatus;
import com.progressoft.fxdeal.deal.api.DealRequest;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = DealImportController.class)
@Import(GlobalExceptionHandler.class)
class DealImportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DealImportService dealImportService;

    private DealImportSummary sampleSummary;

    @BeforeEach
    void setUp() {
        sampleSummary = new DealImportSummary(1, 1, 0, 0,
                List.of(new DealProcessingResult("ID-1", DealProcessingStatus.ACCEPTED, null)));
        Mockito.when(dealImportService.importDeals(anyList())).thenReturn(sampleSummary);
    }

    @Test
    void shouldAcceptImportRequest() throws Exception {
        DealImportRequest request = new DealImportRequest(List.of(new DealRequest(
                "ID-1", "USD", "EUR", Instant.parse("2024-01-01T00:00:00Z"), BigDecimal.TEN)));

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1));

        verify(dealImportService).importDeals(anyList());
    }

    @Test
    void shouldRejectEmptyPayload() throws Exception {
        DealImportRequest emptyRequest = new DealImportRequest(List.of());

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(emptyRequest)))
                .andExpect(status().isBadRequest());
    }
}
