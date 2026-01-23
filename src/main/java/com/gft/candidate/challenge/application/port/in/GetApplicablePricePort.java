package com.gft.candidate.challenge.application.port.in;

import com.gft.candidate.challenge.domain.model.Price;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Use case for retrieving the applicable price for a product and brand at a given date.
 */
public interface GetApplicablePricePort {
    Optional<Price> getApplicablePrice(long brandId, long productId, LocalDateTime applicationDate);
}
