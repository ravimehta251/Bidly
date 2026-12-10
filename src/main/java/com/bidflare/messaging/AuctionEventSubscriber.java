package com.bidflare.messaging;

import com.bidflare.auction.model.AuctionClosedEvent;
import com.bidflare.auction.model.AuctionStartedEvent;
import jakarta.annotation.PostConstruct;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.redisson.codec.TypedJsonJacksonCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuctionEventSubscriber {
    private static final Logger log = LoggerFactory.getLogger(AuctionEventSubscriber.class);
    private static final String TOPIC = "auction-closed";
    private static final String STARTED_TOPIC = "auction-started";
    private final RedissonClient redissonClient;
    private final SimpMessagingTemplate messagingTemplate;

    public AuctionEventSubscriber(RedissonClient redissonClient, SimpMessagingTemplate messagingTemplate) {
        this.redissonClient = redissonClient;
        this.messagingTemplate = messagingTemplate;
    }

    @PostConstruct
    public void subscribe() {
        RTopic startedTopic = redissonClient.getTopic(STARTED_TOPIC, new TypedJsonJacksonCodec(AuctionStartedEvent.class));
        startedTopic.addListener(AuctionStartedEvent.class, (channel, event) -> {
            log.debug("Received auction start event for {}", event.auctionId());
            messagingTemplate.convertAndSend("/topic/auctions/" + event.auctionId() + "/started", event);
        });

        RTopic topic = redissonClient.getTopic(TOPIC, new TypedJsonJacksonCodec(AuctionClosedEvent.class));
        topic.addListener(AuctionClosedEvent.class, (channel, event) -> {
            log.debug("Received auction close event for {}", event.auctionId());
            messagingTemplate.convertAndSend("/topic/auctions/" + event.auctionId() + "/closed", event);
        });
    }
}
