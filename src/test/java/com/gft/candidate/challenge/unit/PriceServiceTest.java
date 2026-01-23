package com.gft.candidate.challenge.unit;

import com.gft.candidate.challenge.domain.exception.BrandNotFoundException;
import com.gft.candidate.challenge.domain.model.Price;
import com.gft.candidate.challenge.application.usecases.GetApplicablePriceUseCase;
import com.gft.candidate.challenge.application.port.out.BrandValidationPort;
import com.gft.candidate.challenge.application.port.out.PriceQueryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PriceServiceTest {

    @Test
    @DisplayName("Returns the price with highest priority when multiple are available")
    void returnsHighestPriority() {
        Price lowPriority = new Price(1L, 35455L, 1,
            LocalDateTime.now().minusDays(1),
            LocalDateTime.now().plusDays(1),
            0,
            new BigDecimal("10.00"),
            "EUR");

        Price highPriority = new Price(1L, 35455L, 2,
            LocalDateTime.now().minusDays(1),
            LocalDateTime.now().plusDays(1),
            5,
            new BigDecimal("20.00"),
            "EUR");

        BrandValidationPort brandValidation = brandId -> true;
        PriceQueryPort stubPort = (brandId, productId, date) -> Arrays.asList(lowPriority, highPriority);
        GetApplicablePriceUseCase getApplicablePriceUseCase = new GetApplicablePriceUseCase(stubPort, brandValidation);

        Optional<Price> result = getApplicablePriceUseCase.getApplicablePrice(1L, 35455L, LocalDateTime.now());

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getBrandId());
        assertEquals(35455L, result.get().getProductId());
        assertEquals(2, result.get().getPriceList());
        assertEquals(new BigDecimal("20.00"), result.get().getPrice());
    }

    @Test
    @DisplayName("Returns empty when no prices are applicable")
    void returnsEmptyWhenNone() {
        BrandValidationPort brandValidation = brandId -> true;
        PriceQueryPort stubPort = (brandId, productId, date) -> Collections.emptyList();
        GetApplicablePriceUseCase getApplicablePriceUseCase = new GetApplicablePriceUseCase(stubPort, brandValidation);

        Optional<Price> result = getApplicablePriceUseCase.getApplicablePrice(1L, 35455L, LocalDateTime.now());

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Returns single price when only one is available")
    void returnsSinglePrice() {
        Price singlePrice = new Price(1L, 35455L, 1,
            LocalDateTime.now().minusDays(1),
            LocalDateTime.now().plusDays(1),
            0,
            new BigDecimal("15.00"),
            "EUR");

        BrandValidationPort brandValidation = brandId -> true;
        PriceQueryPort stubPort = (brandId, productId, date) -> Collections.singletonList(singlePrice);
        GetApplicablePriceUseCase getApplicablePriceUseCase = new GetApplicablePriceUseCase(stubPort, brandValidation);

        Optional<Price> result = getApplicablePriceUseCase.getApplicablePrice(1L, 35455L, LocalDateTime.now());

        assertTrue(result.isPresent());
        assertEquals(new BigDecimal("15.00"), result.get().getPrice());
    }

    @Test
    @DisplayName("Selects correct price from multiple with different priorities")
    void selectsCorrectPriceFromMultiple() {
        Price priority0 = new Price(1L, 35455L, 1,
            LocalDateTime.parse("2020-06-14T00:00:00"),
            LocalDateTime.parse("2020-12-31T23:59:59"),
            0,
            new BigDecimal("35.50"),
            "EUR");

        Price priority1 = new Price(1L, 35455L, 2,
            LocalDateTime.parse("2020-06-14T15:00:00"),
            LocalDateTime.parse("2020-06-14T18:30:00"),
            1,
            new BigDecimal("25.45"),
            "EUR");

        BrandValidationPort brandValidation = brandId -> true;
        PriceQueryPort stubPort = (brandId, productId, date) -> Arrays.asList(priority0, priority1);
        GetApplicablePriceUseCase getApplicablePriceUseCase = new GetApplicablePriceUseCase(stubPort, brandValidation);

        Optional<Price> result = getApplicablePriceUseCase.getApplicablePrice(1L, 35455L, LocalDateTime.parse("2020-06-14T16:00:00"));

        assertTrue(result.isPresent());
        assertEquals(2, result.get().getPriceList());
        assertEquals(new BigDecimal("25.45"), result.get().getPrice());
    }

    @Test
    @DisplayName("Throws BrandNotFoundException when brand does not exist")
    void throwsExceptionWhenBrandNotFound() {
        BrandValidationPort brandValidation = brandId -> false; // Brand no existe
        PriceQueryPort stubPort = (brandId, productId, date) -> Collections.emptyList();
        GetApplicablePriceUseCase getApplicablePriceUseCase = new GetApplicablePriceUseCase(stubPort, brandValidation);

        BrandNotFoundException exception = assertThrows(
            BrandNotFoundException.class,
            () -> getApplicablePriceUseCase.getApplicablePrice(999L, 35455L, LocalDateTime.now())
        );

        assertEquals("Brand with id 999 not found", exception.getMessage());
    }

    @Test
    @DisplayName("Validates brand before querying prices")
    void validatesBrandBeforeQuery() {
        // Stub que falla si se llama (no debería llegar a llamarse)
        PriceQueryPort stubPort = (brandId, productId, date) -> {
            throw new RuntimeException("Should not query prices for invalid brand");
        };

        BrandValidationPort brandValidation = brandId -> false;
        GetApplicablePriceUseCase getApplicablePriceUseCase = new GetApplicablePriceUseCase(stubPort, brandValidation);

        // Debe lanzar BrandNotFoundException antes de intentar buscar precios
        assertThrows(
            BrandNotFoundException.class,
            () -> getApplicablePriceUseCase.getApplicablePrice(999L, 35455L, LocalDateTime.now())
        );
    }
}
