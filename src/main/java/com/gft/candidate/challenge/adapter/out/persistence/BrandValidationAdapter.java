package com.gft.candidate.challenge.adapter.out.persistence;

import com.gft.candidate.challenge.application.port.out.BrandValidationPort;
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

