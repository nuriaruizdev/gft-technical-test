package com.gft.candidate.challenge.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gft.candidate.challenge.GftChallengeApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.gft.candidate.challenge.infrastructure.in.rest.dto.PriceResponse;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = GftChallengeApplication.class)
class PriceEndpointIT {

    MockMvc mockMvc;

    @Autowired
    WebApplicationContext wac;

    ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.wac).build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    private void expect(String isoDate, long productId, long brandId, int expectedPriceList, BigDecimal expectedPrice) throws Exception {
        MvcResult result = mockMvc.perform(get("/prices")
                .param("date", isoDate)
                .param("productId", String.valueOf(productId))
                .param("brandId", String.valueOf(brandId))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        assertNotNull(json);
        PriceResponse body = objectMapper.readValue(json, PriceResponse.class);
        assertEquals(expectedPriceList, body.priceList);
        assertEquals(0, expectedPrice.compareTo(body.price));
        assertEquals(productId, body.productId);
        assertEquals(brandId, body.brandId);
    }

    @Test
    @DisplayName("Test 1: 2020-06-14 10:00 product 35455 brand 1 => tariff 1 price 35.50")
    void testCase1() throws Exception {
        expect("2020-06-14T10:00:00", 35455, 1, 1, new BigDecimal("35.50"));
    }

    @Test
    @DisplayName("Test 2: 2020-06-14 16:00 product 35455 brand 1 => tariff 2 price 25.45")
    void testCase2() throws Exception {
        expect("2020-06-14T16:00:00", 35455, 1, 2, new BigDecimal("25.45"));
    }

    @Test
    @DisplayName("Test 3: 2020-06-14 21:00 product 35455 brand 1 => tariff 1 price 35.50")
    void testCase3() throws Exception {
        expect("2020-06-14T21:00:00", 35455, 1, 1, new BigDecimal("35.50"));
    }

    @Test
    @DisplayName("Test 4: 2020-06-15 10:00 product 35455 brand 1 => tariff 3 price 30.50")
    void testCase4() throws Exception {
        expect("2020-06-15T10:00:00", 35455, 1, 3, new BigDecimal("30.50"));
    }

    @Test
    @DisplayName("Test 5: 2020-06-16 21:00 product 35455 brand 1 => tariff 4 price 38.95")
    void testCase5() throws Exception {
        expect("2020-06-16T21:00:00", 35455, 1, 4, new BigDecimal("38.95"));
    }

    @Test
    @DisplayName("Test Error 1: Brand not found - should return 404")
    void testBrandNotFound() throws Exception {
        mockMvc.perform(get("/prices")
                .param("date", "2020-06-14T10:00:00")
                .param("productId", "35455")
                .param("brandId", "999") // Brand que no existe
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Test Error 2: No price found for valid brand - should return 404")
    void testNoPriceFound() throws Exception {
        mockMvc.perform(get("/prices")
                .param("date", "2025-12-31T10:00:00") // Fecha fuera de rango
                .param("productId", "35455")
                .param("brandId", "1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Test Error 3: Missing required parameter date - should return 400")
    void testMissingDateParameter() throws Exception {
        mockMvc.perform(get("/prices")
                .param("productId", "35455")
                .param("brandId", "1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Test Error 4: Invalid date format - should return 400")
    void testInvalidDateFormat() throws Exception {
        mockMvc.perform(get("/prices")
                .param("date", "invalid-date")
                .param("productId", "35455")
                .param("brandId", "1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Test Error 5: Invalid productId (negative) - should return 400")
    void testInvalidProductId() throws Exception {
        mockMvc.perform(get("/prices")
                .param("date", "2020-06-14T10:00:00")
                .param("productId", "-1")
                .param("brandId", "1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Test Error 6: Invalid brandId (zero) - should return 400")
    void testInvalidBrandId() throws Exception {
        mockMvc.perform(get("/prices")
                .param("date", "2020-06-14T10:00:00")
                .param("productId", "35455")
                .param("brandId", "0")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Test Error 7: Missing all parameters - should return 400")
    void testMissingAllParameters() throws Exception {
        mockMvc.perform(get("/prices")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
