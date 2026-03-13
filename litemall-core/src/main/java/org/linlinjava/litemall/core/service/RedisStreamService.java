package org.linlinjava.litemall.core.service;

import org.springframework.data.redis.connection.RedisStreamCommands;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Service
public class RedisStreamService {
    public static final String STREAM_PRICE_REDUCTION = "stream:price:reduction";
    public static final String GROUP_PRICE_REDUCTION = "group:price:reduction";
    public static final String CONSUMER_PRICE_REDUCTION = "consumer:price:reduction";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public RecordId sendPriceReductionMessage(Integer goodsId, String goodsName, String oldPrice, String newPrice) {
        Map<String, String> message = new HashMap<>();
        message.put("goodsId", String.valueOf(goodsId));
        message.put("goodsName", goodsName);
        message.put("oldPrice", oldPrice);
        message.put("newPrice", newPrice);
        message.put("timestamp", String.valueOf(System.currentTimeMillis()));

        return stringRedisTemplate.opsForStream().add(MapRecord.create(STREAM_PRICE_REDUCTION, message));
    }

    public void createConsumerGroup() {
        try {
            stringRedisTemplate.opsForStream().createGroup(STREAM_PRICE_REDUCTION, GROUP_PRICE_REDUCTION);
        } catch (Exception e) {
        }
    }

    public void acknowledgeMessage(RecordId recordId) {
        stringRedisTemplate.opsForStream().acknowledge(STREAM_PRICE_REDUCTION, GROUP_PRICE_REDUCTION, recordId);
    }
}