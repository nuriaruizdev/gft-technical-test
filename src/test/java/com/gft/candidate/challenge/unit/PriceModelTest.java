package com.gft.candidate.challenge.unit;

import com.gft.candidate.challenge.application.domain.model.Price;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PriceModelTest {

    @Test
    @DisplayName("Price object is created with all required fields")
    void priceCreationWithAllFields() {
        LocalDateTime start = LocalDateTime.of(2020, 6, 14, 0, 0);
        LocalDateTime end = LocalDateTime.of(2020, 12, 31, 23, 59);

        Price price = new Price(1L, 35455L, 1, start, end, 0, new BigDecimal("35.50"), "EUR");

        assertEquals(1L, price.getBrandId());
        assertEquals(35455L, price.getProductId());
        assertEquals(1, price.getPriceList());
        assertEquals(start, price.getStartDate());
        assertEquals(end, price.getEndDate());
        assertEquals(0, price.getPriority());
        assertEquals(new BigDecimal("35.50"), price.getPrice());
        assertEquals("EUR", price.getCurrency());
    }

    @Test
    @DisplayName("Two prices with same values are equal")
    void pricesWithSameValuesAreEqual() {
        LocalDateTime start = LocalDateTime.of(2020, 6, 14, 0, 0);
        LocalDateTime end = LocalDateTime.of(2020, 12, 31, 23, 59);

        Price price1 = new Price(1L, 35455L, 1, start, end, 0, new BigDecimal("35.50"), "EUR");
        Price price2 = new Price(1L, 35455L, 1, start, end, 0, new BigDecimal("35.50"), "EUR");

        assertEquals(price1, price2);
        assertEquals(price1.hashCode(), price2.hashCode());
    }

    @Test
    @DisplayName("Two prices with different priorities are not equal")
    void pricesWithDifferentPrioritiesAreNotEqual() {
        LocalDateTime start = LocalDateTime.of(2020, 6, 14, 0, 0);
        LocalDateTime end = LocalDateTime.of(2020, 12, 31, 23, 59);

        Price price1 = new Price(1L, 35455L, 1, start, end, 0, new BigDecimal("35.50"), "EUR");
        Price price2 = new Price(1L, 35455L, 1, start, end, 1, new BigDecimal("35.50"), "EUR");

        assertNotEquals(price1, price2);
    }

    @Test
    @DisplayName("Price with higher priority value has correct priority")
    void priceWithHigherPriorityValue() {
        Price lowPriority = new Price(1L, 35455L, 1, LocalDateTime.now(), LocalDateTime.now().plusDays(1), 0, new BigDecimal("35.50"), "EUR");
        Price highPriority = new Price(1L, 35455L, 2, LocalDateTime.now(), LocalDateTime.now().plusDays(1), 5, new BigDecimal("25.45"), "EUR");

        assertTrue(highPriority.getPriority() > lowPriority.getPriority());
    }

    @Test
    @DisplayName("Price currency is correctly stored")
    void priceCurrencyIsCorrect() {
        Price euroPrice = new Price(1L, 35455L, 1, LocalDateTime.now(), LocalDateTime.now().plusDays(1), 0, new BigDecimal("35.50"), "EUR");
        Price usdPrice = new Price(1L, 35455L, 1, LocalDateTime.now(), LocalDateTime.now().plusDays(1), 0, new BigDecimal("40.00"), "USD");

        assertEquals("EUR", euroPrice.getCurrency());
        assertEquals("USD", usdPrice.getCurrency());
        assertNotEquals(euroPrice, usdPrice);
    }
}

