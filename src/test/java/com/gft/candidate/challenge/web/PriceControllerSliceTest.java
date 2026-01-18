package com.gft.candidate.challenge.web;

import com.gft.candidate.challenge.adapter.in.web.PriceController;
import com.gft.candidate.challenge.application.port.in.GetApplicablePriceUseCase;
import com.gft.candidate.challenge.application.port.in.PriceDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PriceControllerSliceTest {

    @Test
    @DisplayName("Controller returns 200 and price body when service returns a price")
    void controllerReturnsPrice() throws Exception {
        PriceDto dto = new PriceDto(1L, 35455L, 1, LocalDateTime.parse("2020-06-14T00:00:00"), LocalDateTime.parse("2020-12-31T23:59:59"), new BigDecimal("35.50"), "EUR");
        GetApplicablePriceUseCase stubUseCase = (brandId, productId, date) -> Optional.of(dto);
        PriceController controller = new PriceController(stubUseCase);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(get("/prices")
                        .param("date", "2020-06-14T10:00:00")
                        .param("productId", "35455")
                        .param("brandId", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.priceList").value(1))
                .andExpect(jsonPath("$.price").value(35.50))
                .andExpect(jsonPath("$.curr").value("EUR"));
    }

    @Test
    @DisplayName("Controller returns 404 when no price found")
    void controllerReturnsNotFound() throws Exception {
        GetApplicablePriceUseCase stubUseCase = (brandId, productId, date) -> Optional.empty();
        PriceController controller = new PriceController(stubUseCase);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(get("/prices")
                        .param("date", "2020-06-14T10:00:00")
                        .param("productId", "35455")
                        .param("brandId", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Controller validates required parameters")
    void controllerValidatesParameters() throws Exception {
        GetApplicablePriceUseCase stubUseCase = (brandId, productId, date) -> Optional.empty();
        PriceController controller = new PriceController(stubUseCase);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        // Missing date parameter
        mockMvc.perform(get("/prices")
                        .param("productId", "35455")
                        .param("brandId", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
    }
}
