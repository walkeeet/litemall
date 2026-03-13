package org.linlinjava.litemall.core.redis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Redis Stream消息队列服务
 * 用于处理商品降价通知的异步消息
 */
@Service
public class RedisStreamService {
    private static final Logger logger = LoggerFactory.getLogger(RedisStreamService.class);

    // Stream队列名称 - 商品降价通知
    public static final String STREAM_GOODS_PRICE_DROP = "stream:goods:price:drop";

    // 消费者组名称
    public static final String CONSUMER_GROUP = "goods_price_drop_group";

    // 消费者名称
    private static final String CONSUMER_NAME = "goods_price_drop_consumer";

    private final StringRedisTemplate redisTemplate;

    private final RedisConnectionFactory redisConnectionFactory;

    private final PriceDropMessageConsumer priceDropMessageConsumer;

    private StreamMessageListenerContainer<String, MapRecord<String, String, String>> listenerContainer;

    private ExecutorService executorService;

    public RedisStreamService(StringRedisTemplate redisTemplate,
                              RedisConnectionFactory redisConnectionFactory,
                              PriceDropMessageConsumer priceDropMessageConsumer) {
        this.redisTemplate = redisTemplate;
        this.redisConnectionFactory = redisConnectionFactory;
        this.priceDropMessageConsumer = priceDropMessageConsumer;
    }

    @PostConstruct
    public void init() {
        // 初始化消费者组
        try {
            redisTemplate.opsForStream().createGroup(STREAM_GOODS_PRICE_DROP, ReadOffset.from("0-0"), CONSUMER_GROUP);
        } catch (Exception e) {
            // 如果组已存在，会抛出异常，这里忽略
            logger.info("消费者组已存在: {}", CONSUMER_GROUP);
        }

        // 创建线程池
        executorService = Executors.newFixedThreadPool(4);

        // 创建消息监听容器
        StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String, MapRecord<String, String, String>> options =
                StreamMessageListenerContainer.StreamMessageListenerContainerOptions.builder()
                        .batchSize(10)
                        .pollTimeout(Duration.ofSeconds(1))
                        .executor(executorService)
                        .build();

        listenerContainer = StreamMessageListenerContainer.create(redisConnectionFactory, options);

        // 注册消息监听器 - 使用包装器处理消息确认
        listenerContainer.receive(
                Consumer.from(CONSUMER_GROUP, CONSUMER_NAME),
                StreamOffset.create(STREAM_GOODS_PRICE_DROP, ReadOffset.lastConsumed()),
                message -> {
                    try {
                        // 调用实际的消费者处理消息
                        priceDropMessageConsumer.onMessage(message);
                        // 确认消息已处理
                        acknowledge(message.getId());
                        logger.info("已确认消息: {}", message.getId());
                    } catch (Exception e) {
                        logger.error("处理消息异常，消息未确认: {}", message.getId(), e);
                    }
                }
        );

        // 启动监听容器
        listenerContainer.start();
        logger.info("Redis Stream消息监听器已启动");
    }

    @PreDestroy
    public void destroy() {
        if (listenerContainer != null) {
            listenerContainer.stop();
        }
        if (executorService != null) {
            executorService.shutdown();
        }
        logger.info("Redis Stream消息监听器已停止");
    }

    /**
     * 发送商品降价消息到Stream
     *
     * @param goodsId       商品ID
     * @param goodsName     商品名称
     * @param originalPrice 原价
     * @param newPrice      新价
     */
    public void sendPriceDropMessage(Integer goodsId, String goodsName, java.math.BigDecimal originalPrice, java.math.BigDecimal newPrice) {
        Map<String, String> message = new HashMap<>();
        message.put("goodsId", String.valueOf(goodsId));
        message.put("goodsName", goodsName);
        message.put("originalPrice", originalPrice.toString());
        message.put("newPrice", newPrice.toString());
        message.put("timestamp", String.valueOf(System.currentTimeMillis()));

        StringRecord record = StringRecord.of(Collections.singletonMap(STREAM_GOODS_PRICE_DROP, message));
        redisTemplate.opsForStream().add(record);
        logger.info("已发送商品降价消息到Stream: goodsId={}, goodsName={}", goodsId, goodsName);
    }

    /**
     * 确认消息已处理
     *
     * @param recordId 消息ID
     */
    public void acknowledge(RecordId recordId) {
        redisTemplate.opsForStream().acknowledge(STREAM_GOODS_PRICE_DROP, CONSUMER_GROUP, recordId);
    }
}
