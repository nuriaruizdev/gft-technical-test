package com.gft.candidate.challenge.application.port.out;

import com.gft.candidate.challenge.application.domain.model.Price;

import java.time.LocalDateTime;
import java.util.List;

public interface PriceQueryPort {
    List<Price> findApplicablePrice(long brandId, long productId, LocalDateTime applicationDate);
}
