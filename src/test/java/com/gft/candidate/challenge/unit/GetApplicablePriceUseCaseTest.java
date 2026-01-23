package com.gft.candidate.challenge.unit;

import com.gft.candidate.challenge.application.port.in.GetApplicablePricePort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class GetApplicablePriceUseCaseTest {

    @Test
    @DisplayName("Use case interface exists and follows hexagonal architecture")
    void useCaseInterfaceExists() {
        assertNotNull(GetApplicablePricePort.class);
        // Verify it's an interface (port)
        assert GetApplicablePricePort.class.isInterface();
    }
}

