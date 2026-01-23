package com.gft.candidate.challenge.infrastructure.out.persistence.repository;

import com.gft.candidate.challenge.infrastructure.out.persistence.entity.BrandEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BrandJpaRepository extends JpaRepository<BrandEntity, Long> {
}

