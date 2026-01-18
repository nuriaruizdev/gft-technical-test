package com.gft.candidate.challenge.unit;

import com.gft.candidate.challenge.application.port.in.GetApplicablePriceUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class GetApplicablePriceUseCaseTest {

    @Test
    @DisplayName("Use case interface exists and follows hexagonal architecture")
    void useCaseInterfaceExists() {
        assertNotNull(GetApplicablePriceUseCase.class);
        // Verify it's an interface (port)
        assert GetApplicablePriceUseCase.class.isInterface();
    }
}

