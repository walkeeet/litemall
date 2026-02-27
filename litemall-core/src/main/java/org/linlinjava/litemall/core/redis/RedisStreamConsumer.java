package org.linlinjava.litemall.core.redis;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.db.service.LitemallNoticeUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisStreamConsumer implements CommandLineRunner {
    private final Log logger = LogFactory.getLog(RedisStreamConsumer.class);

    private static final String STREAM_KEY = RedisStreamProducer.PRICE_DROP_STREAM_KEY;
    private static final String GROUP_NAME = RedisStreamProducer.PRICE_DROP_CONSUMER_GROUP;
    private static final String CONSUMER_NAME = "price-drop-consumer-1";
    private static final int BATCH_SIZE = 10;
    private static final long BLOCK_TIME = 2000;

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private LitemallNoticeUserService noticeUserService;

    private volatile boolean running = true;

    @Override
    public void run(String... args) throws Exception {
        if (stringRedisTemplate == null) {
            logger.warn("Redis not configured, price drop consumer not started");
            return;
        }

        new Thread(() -> {
            try {
                ensureConsumerGroup();
                while (running) {
                    try {
                        consumeMessages();
                    } catch (Exception e) {
                        logger.error("Error consuming messages", e);
                        try {
                            Thread.sleep(5000);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                logger.error("Price drop consumer failed to start", e);
            }
        }, "redis-stream-consumer").start();
        
        logger.info("Price drop Redis stream consumer started");
    }

    private void ensureConsumerGroup() {
        try {
            RedisConnection conn = stringRedisTemplate.getConnectionFactory().getConnection();
            try {
                conn.xGroupCreate(STREAM_KEY.getBytes(), GROUP_NAME.getBytes(), ReadOffset.from("0"), true);
                logger.info("Consumer group created: " + GROUP_NAME);
            } catch (Exception e) {
                logger.debug("Consumer group may already exist or stream created: " + e.getMessage());
            } finally {
                conn.close();
            }
        } catch (Exception e) {
            logger.error("Failed to ensure consumer group", e);
        }
    }

    private void consumeMessages() {
        StreamReadOptions readOptions = StreamReadOptions.empty()
            .block(BLOCK_TIME, TimeUnit.MILLISECONDS)
            .count(BATCH_SIZE);

        List<MapRecord<String, String, String>> records = stringRedisTemplate.opsForStream()
            .read(
                Consumer.from(GROUP_NAME, CONSUMER_NAME),
                readOptions,
                StreamOffset.create(STREAM_KEY, ReadOffset.lastConsumed())
            );

        if (records != null && !records.isEmpty()) {
            for (MapRecord<String, String, String> record : records) {
                try {
                    processMessage(record.getValue());
                    stringRedisTemplate.opsForStream().acknowledge(STREAM_KEY, GROUP_NAME, record.getId());
                    logger.debug("Message processed and acked: " + record.getId());
                } catch (Exception e) {
                    logger.error("Failed to process message: " + record.getId(), e);
                }
            }
        }
    }

    private void processMessage(Map<String, String> message) {
        try {
            Integer userId = Integer.valueOf(message.get("userId"));
            String goodsName = message.get("goodsName");
            String oldPriceStr = message.get("oldPrice");
            String newPriceStr = message.get("newPrice");

            BigDecimal oldPrice = new BigDecimal(oldPriceStr);
            BigDecimal newPrice = new BigDecimal(newPriceStr);

            noticeUserService.addPriceDropNotice(userId, goodsName, oldPriceStr, newPriceStr);
            
            logger.info("Price drop notification sent to user " + userId + ": " + goodsName + " from " + oldPrice + " to " + newPrice);
        } catch (Exception e) {
            logger.error("Failed to process price drop message", e);
        }
    }

    public void stop() {
        running = false;
    }
}
