package com.bidflare.auction.model;

import java.math.BigDecimal;

public record AuctionClosedEvent(
    Long auctionId,
    String winnerDisplayName,
        BigDecimal finalPrice
) {
    public String getType() {
        return "AuctionClosed";
    }
}
