package com.bidflare.auction.model;

public record AuctionStartedEvent(Long auctionId) {
    public String getType() {
        return "AuctionStarted";
    }
}
