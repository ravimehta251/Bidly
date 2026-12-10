package com.bidflare.messaging;

import com.bidflare.auction.model.AuctionClosedEvent;
import com.bidflare.auction.model.AuctionStartedEvent;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.redisson.codec.TypedJsonJacksonCodec;
import org.springframework.stereotype.Component;

@Component
public class AuctionEventPublisher {
    private static final String TOPIC = "auction-closed";
    private static final String STARTED_TOPIC = "auction-started";
    private final RTopic topic;
    private final RTopic startedTopic;

    public AuctionEventPublisher(RedissonClient redissonClient) {
        this.topic = redissonClient.getTopic(TOPIC, new TypedJsonJacksonCodec(AuctionClosedEvent.class));
        this.startedTopic = redissonClient.getTopic(STARTED_TOPIC, new TypedJsonJacksonCodec(AuctionStartedEvent.class));
    }

    public void publish(AuctionClosedEvent event) {
        topic.publish(event);
    }

    public void publish(AuctionStartedEvent event) {
        startedTopic.publish(event);
    }
}
