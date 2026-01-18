package com.gft.candidate.challenge.application.port.in;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PriceDto {
    private final long brandId;
    private final long productId;
    private final int priceList;
    private final LocalDateTime startDate;
    private final LocalDateTime endDate;
    private final BigDecimal price;
    private final String currency;

    public PriceDto(long brandId, long productId, int priceList, LocalDateTime startDate,
                    LocalDateTime endDate, BigDecimal price, String currency) {
        this.brandId = brandId;
        this.productId = productId;
        this.priceList = priceList;
        this.startDate = startDate;
        this.endDate = endDate;
        this.price = price;
        this.currency = currency;
    }

    public long getBrandId() { return brandId; }
    public long getProductId() { return productId; }
    public int getPriceList() { return priceList; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }
}

