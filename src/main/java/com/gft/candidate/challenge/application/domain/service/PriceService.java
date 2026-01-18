package com.gft.candidate.challenge.application.domain.service;

import com.gft.candidate.challenge.application.domain.exception.BrandNotFoundException;
import com.gft.candidate.challenge.application.domain.model.Price;
import com.gft.candidate.challenge.application.port.in.GetApplicablePriceUseCase;
import com.gft.candidate.challenge.application.port.in.PriceDto;
import com.gft.candidate.challenge.application.port.out.BrandValidationPort;
import com.gft.candidate.challenge.application.port.out.PriceQueryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;

@Service
public class PriceService implements GetApplicablePriceUseCase {
    private final PriceQueryPort priceQueryPort;
    private final BrandValidationPort brandValidationPort;

    public PriceService(PriceQueryPort priceQueryPort, BrandValidationPort brandValidationPort) {
        this.priceQueryPort = priceQueryPort;
        this.brandValidationPort = brandValidationPort;
    }

    @Override
    public Optional<PriceDto> getApplicablePrice(long brandId, long productId, LocalDateTime applicationDate) {
        if (!brandValidationPort.existsById(brandId)) {
            throw new BrandNotFoundException(brandId);
        }

        return priceQueryPort.findApplicablePrice(brandId, productId, applicationDate)
                .stream()
                .max(Comparator.comparingInt(Price::getPriority))
                .map(this::toDto);
    }

    private PriceDto toDto(Price price) {
        return new PriceDto(
                price.getBrandId(),
                price.getProductId(),
                price.getPriceList(),
                price.getStartDate(),
                price.getEndDate(),
                price.getPrice(),
                price.getCurrency()
        );
    }
}
