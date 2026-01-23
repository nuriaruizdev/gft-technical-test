package com.gft.candidate.challenge.infrastructure.out.persistence.adapter;

import com.gft.candidate.challenge.application.port.out.BrandValidationPort;
import com.gft.candidate.challenge.infrastructure.out.persistence.repository.BrandJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class BrandValidationAdapter implements BrandValidationPort {

    private final BrandJpaRepository brandRepository;

    public BrandValidationAdapter(BrandJpaRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    @Override
    public boolean existsById(long brandId) {
        return brandRepository.existsById(brandId);
    }
}

