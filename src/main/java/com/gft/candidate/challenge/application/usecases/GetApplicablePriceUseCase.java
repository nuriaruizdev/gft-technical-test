package com.gft.candidate.challenge.application.usecases;

import com.gft.candidate.challenge.application.port.in.GetApplicablePricePort;
import com.gft.candidate.challenge.domain.exception.BrandNotFoundException;
import com.gft.candidate.challenge.domain.model.Price;
import com.gft.candidate.challenge.application.port.out.BrandValidationPort;
import com.gft.candidate.challenge.application.port.out.PriceQueryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;

@Service
public class GetApplicablePriceUseCase implements GetApplicablePricePort {
    private final PriceQueryPort priceQueryPort;
    private final BrandValidationPort brandValidationPort;

    public GetApplicablePriceUseCase(PriceQueryPort priceQueryPort, BrandValidationPort brandValidationPort) {
        this.priceQueryPort = priceQueryPort;
        this.brandValidationPort = brandValidationPort;
    }

    @Override
    public Optional<Price> getApplicablePrice(long brandId, long productId, LocalDateTime applicationDate) {
        if (!brandValidationPort.existsById(brandId)) {
            throw new BrandNotFoundException(brandId);
        }

        return priceQueryPort.findApplicablePrice(brandId, productId, applicationDate)
                .stream()
                .max(Comparator.comparingInt(Price::getPriority));
    }
}
