package org.linlinjava.litemall.db.service.redis;

import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.Subscription;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 降价订阅Redis服务
 * 使用Redis缓存和Redis Stream消息队列
 */
@Service
public class RedisPriceSubscribeService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String PRICE_SUBSCRIBE_KEY_PREFIX = "price:subscribe:";
    private static final String PRICE_DROP_STREAM_KEY = "stream:price:drop";
    private static final String PRICE_DROP_CONSUMER_GROUP = "price-drop-group";

    private StreamMessageListenerContainer<String, ?> listenerContainer;
    private Subscription subscription;

    /**
     * 缓存用户订阅状态到Redis
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     */
    public void cacheSubscribe(Integer userId, Integer goodsId) {
        String key = PRICE_SUBSCRIBE_KEY_PREFIX + "user:" + userId;
        stringRedisTemplate.opsForSet().add(key, goodsId.toString());
    }

    /**
     * 从Redis缓存中移除用户订阅状态
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     */
    public void removeCacheSubscribe(Integer userId, Integer goodsId) {
        String key = PRICE_SUBSCRIBE_KEY_PREFIX + "user:" + userId;
        stringRedisTemplate.opsForSet().remove(key, goodsId.toString());
    }

    /**
     * 检查用户是否已订阅商品（从缓存）
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 是否已订阅
     */
    public boolean isSubscribedFromCache(Integer userId, Integer goodsId) {
        String key = PRICE_SUBSCRIBE_KEY_PREFIX + "user:" + userId;
        return stringRedisTemplate.opsForSet().isMember(key, goodsId.toString());
    }

    /**
     * 缓存商品订阅用户列表
     *
     * @param goodsId 商品ID
     * @param userId  用户ID
     */
    public void cacheGoodsSubscriber(Integer goodsId, Integer userId) {
        String key = PRICE_SUBSCRIBE_KEY_PREFIX + "goods:" + goodsId;
        stringRedisTemplate.opsForSet().add(key, userId.toString());
    }

    /**
     * 从缓存中移除商品订阅用户
     *
     * @param goodsId 商品ID
     * @param userId  用户ID
     */
    public void removeCacheGoodsSubscriber(Integer goodsId, Integer userId) {
        String key = PRICE_SUBSCRIBE_KEY_PREFIX + "goods:" + goodsId;
        stringRedisTemplate.opsForSet().remove(key, userId.toString());
    }

    /**
     * 获取商品订阅用户列表（从缓存）
     *
     * @param goodsId 商品ID
     * @return 用户ID列表
     */
    public java.util.Set<String> getGoodsSubscribersFromCache(Integer goodsId) {
        String key = PRICE_SUBSCRIBE_KEY_PREFIX + "goods:" + goodsId;
        return stringRedisTemplate.opsForSet().members(key);
    }

    /**
     * 缓存商品当前价格
     *
     * @param goodsId     商品ID
     * @param retailPrice 当前价格
     */
    public void cacheGoodsPrice(Integer goodsId, BigDecimal retailPrice) {
        String key = PRICE_SUBSCRIBE_KEY_PREFIX + "price:" + goodsId;
        stringRedisTemplate.opsForValue().set(key, retailPrice.toString());
    }

    /**
     * 获取缓存的商品价格
     *
     * @param goodsId 商品ID
     * @return 价格
     */
    public BigDecimal getCachedGoodsPrice(Integer goodsId) {
        String key = PRICE_SUBSCRIBE_KEY_PREFIX + "price:" + goodsId;
        String priceStr = stringRedisTemplate.opsForValue().get(key);
        if (priceStr != null) {
            return new BigDecimal(priceStr);
        }
        return null;
    }

    /**
     * 发送降价消息到Redis Stream
     *
     * @param goodsId      商品ID
     * @param goodsName    商品名称
     * @param oldPrice     原价
     * @param newPrice     新价格
     * @param subscriberId 订阅用户ID（可选，如果为null则通知所有订阅者）
     */
    public void sendPriceDropMessage(Integer goodsId, String goodsName, BigDecimal oldPrice, BigDecimal newPrice, Integer subscriberId) {
        Map<String, String> message = new HashMap<>();
        message.put("goodsId", goodsId.toString());
        message.put("goodsName", goodsName);
        message.put("oldPrice", oldPrice.toString());
        message.put("newPrice", newPrice.toString());
        if (subscriberId != null) {
            message.put("subscriberId", subscriberId.toString());
        }
        message.put("timestamp", String.valueOf(System.currentTimeMillis()));

        StreamOperations<String, Object, Object> streamOps = redisTemplate.opsForStream();
        streamOps.add(PRICE_DROP_STREAM_KEY, message);
    }

    /**
     * 创建消费者组（用于消息队列消费）
     */
    @PostConstruct
    public void createConsumerGroup() {
        try {
            // 尝试创建消费者组，如果已存在则忽略错误
            redisTemplate.opsForStream().createGroup(PRICE_DROP_STREAM_KEY, PRICE_DROP_CONSUMER_GROUP);
        } catch (Exception e) {
            // 消费者组可能已存在，忽略错误
        }
    }

    /**
     * 读取降价消息（用于消费者）
     *
     * @param consumerName 消费者名称
     * @param count        读取数量
     * @return 消息列表
     */
    public java.util.List<org.springframework.data.redis.connection.stream.MapRecord<String, Object, Object>> readPriceDropMessages(String consumerName, int count) {
        StreamOperations<String, Object, Object> streamOps = redisTemplate.opsForStream();
        return streamOps.read(
                org.springframework.data.redis.connection.stream.Consumer.from(PRICE_DROP_CONSUMER_GROUP, consumerName),
                org.springframework.data.redis.connection.stream.StreamReadOptions.empty().count(count),
                org.springframework.data.redis.connection.stream.StreamOffset.create(PRICE_DROP_STREAM_KEY, org.springframework.data.redis.connection.stream.ReadOffset.lastConsumed())
        );
    }

    /**
     * 确认消息已处理
     *
     * @param messageId 消息ID
     */
    public void acknowledgeMessage(String messageId) {
        redisTemplate.opsForStream().acknowledge(PRICE_DROP_CONSUMER_GROUP, org.springframework.data.redis.connection.stream.RecordId.of(messageId));
    }

    /**
     * 清理过期的订阅缓存
     *
     * @param goodsId 商品ID
     */
    public void clearGoodsCache(Integer goodsId) {
        String priceKey = PRICE_SUBSCRIBE_KEY_PREFIX + "price:" + goodsId;
        String subscribersKey = PRICE_SUBSCRIBE_KEY_PREFIX + "goods:" + goodsId;
        stringRedisTemplate.delete(priceKey);
        stringRedisTemplate.delete(subscribersKey);
    }
}
