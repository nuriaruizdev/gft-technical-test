package com.gft.candidate.challenge.infrastructure.out.persistence.adapter;

import com.gft.candidate.challenge.infrastructure.out.persistence.repository.PriceJpaRepository;
import com.gft.candidate.challenge.domain.model.Price;
import com.gft.candidate.challenge.application.port.out.PriceQueryPort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceQueryAdapter implements PriceQueryPort {

    private final PriceJpaRepository repository;

    public PriceQueryAdapter(PriceJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Price> findApplicablePrice(long brandId, long productId, LocalDateTime applicationDate) {
        return repository.findApplicable(brandId, productId, applicationDate)
                .stream()
                .map(e -> new Price(
                        e.getBrandId(),
                        e.getProductId(),
                        e.getPriceList(),
                        e.getStartDate(),
                        e.getEndDate(),
                        e.getPriority(),
                        e.getPrice(),
                        e.getCurrency()
                ))
                .collect(Collectors.toList());
    }
}
