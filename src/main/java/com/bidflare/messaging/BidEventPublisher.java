package com.bidflare.messaging;

import com.bidflare.bid.model.BidPlacedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.redisson.codec.TypedJsonJacksonCodec;
import org.springframework.stereotype.Component;

@Component
public class BidEventPublisher {

    private static final String TOPIC = "auction-updates";

    private final RTopic topic;

    public BidEventPublisher(RedissonClient redissonClient, ObjectMapper objectMapper) {
        this.topic = redissonClient.getTopic(TOPIC,
                new TypedJsonJacksonCodec(BidPlacedEvent.class, objectMapper.copy()));
    }

    public void publish(BidPlacedEvent event) {
        topic.publish(event);
    }
}
