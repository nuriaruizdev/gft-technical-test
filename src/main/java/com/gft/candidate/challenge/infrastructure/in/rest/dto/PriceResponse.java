package com.gft.candidate.challenge.infrastructure.in.rest.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Response containing the applicable price information")
public class PriceResponse {
    @Schema(description = "Product identifier", example = "35455")
    public final long productId;

    @Schema(description = "Brand identifier", example = "1")
    public final long brandId;

    @Schema(description = "Price list identifier", example = "1")
    public final int priceList;

    @Schema(description = "Start date of price validity", example = "2020-06-14T00:00:00")
    public final LocalDateTime startDate;

    @Schema(description = "End date of price validity", example = "2020-12-31T23:59:59")
    public final LocalDateTime endDate;

    @Schema(description = "Final price to apply", example = "35.50")
    public final BigDecimal price;

    @Schema(description = "Currency code", example = "EUR")
    public final String curr;

    @JsonCreator
    public PriceResponse(
            @JsonProperty("productId") long productId,
            @JsonProperty("brandId") long brandId,
            @JsonProperty("priceList") int priceList,
            @JsonProperty("startDate") LocalDateTime startDate,
            @JsonProperty("endDate") LocalDateTime endDate,
            @JsonProperty("price") BigDecimal price,
            @JsonProperty("curr") String curr) {
        this.productId = productId;
        this.brandId = brandId;
        this.priceList = priceList;
        this.startDate = startDate;
        this.endDate = endDate;
        this.price = price;
        this.curr = curr;
    }
}
