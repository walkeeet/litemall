package org.linlinjava.litemall.core.config;

import org.linlinjava.litemall.core.listener.PriceReductionMessageListener;
import org.linlinjava.litemall.core.service.RedisStreamService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.Subscription;

import java.time.Duration;

@Configuration
public class RedisStreamConfig {

    @Bean
    public StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String, ?> streamMessageListenerContainerOptions() {
        return StreamMessageListenerContainer.StreamMessageListenerContainerOptions
                .builder()
                .pollTimeout(Duration.ofSeconds(1))
                .build();
    }

    @Bean
    public StreamMessageListenerContainer<String, ?> streamMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String, ?> options) {
        return StreamMessageListenerContainer.create(connectionFactory, options);
    }

    @Bean
    public Subscription priceReductionSubscription(
            StreamMessageListenerContainer<String, ?> container,
            PriceReductionMessageListener listener) {

        container.start();

        return container.receive(
                Consumer.from(RedisStreamService.GROUP_PRICE_REDUCTION, RedisStreamService.CONSUMER_PRICE_REDUCTION),
                StreamOffset.create(RedisStreamService.STREAM_PRICE_REDUCTION, ReadOffset.lastConsumed()),
                listener
        );
    }
}