package org.linlinjava.litemall.core.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class GoodsSubscriptionCacheService {
    private static final String SUBSCRIPTION_KEY_PREFIX = "goods:subscription:";
    private static final String USER_SUBSCRIPTION_KEY_PREFIX = "user:subscription:";
    private static final long EXPIRE_TIME = 24 * 60 * 60; // 24小时

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public void addSubscription(Integer userId, Integer goodsId) {
        String goodsKey = SUBSCRIPTION_KEY_PREFIX + goodsId;
        redisTemplate.opsForSet().add(goodsKey, userId);
        redisTemplate.expire(goodsKey, EXPIRE_TIME, TimeUnit.SECONDS);

        String userKey = USER_SUBSCRIPTION_KEY_PREFIX + userId;
        redisTemplate.opsForSet().add(userKey, goodsId);
        redisTemplate.expire(userKey, EXPIRE_TIME, TimeUnit.SECONDS);
    }

    public void removeSubscription(Integer userId, Integer goodsId) {
        String goodsKey = SUBSCRIPTION_KEY_PREFIX + goodsId;
        redisTemplate.opsForSet().remove(goodsKey, userId);

        String userKey = USER_SUBSCRIPTION_KEY_PREFIX + userId;
        redisTemplate.opsForSet().remove(userKey, goodsId);
    }

    public Set<Object> getSubscribedUsers(Integer goodsId) {
        String key = SUBSCRIPTION_KEY_PREFIX + goodsId;
        return redisTemplate.opsForSet().members(key);
    }

    public Set<Object> getUserSubscriptions(Integer userId) {
        String key = USER_SUBSCRIPTION_KEY_PREFIX + userId;
        return redisTemplate.opsForSet().members(key);
    }

    public boolean isSubscribed(Integer userId, Integer goodsId) {
        String key = SUBSCRIPTION_KEY_PREFIX + goodsId;
        Boolean member = redisTemplate.opsForSet().isMember(key, userId);
        return member != null && member;
    }

    public void clearGoodsSubscriptions(Integer goodsId) {
        String key = SUBSCRIPTION_KEY_PREFIX + goodsId;
        Set<Object> userIds = redisTemplate.opsForSet().members(key);
        if (userIds != null) {
            for (Object userId : userIds) {
                String userKey = USER_SUBSCRIPTION_KEY_PREFIX + userId;
                redisTemplate.opsForSet().remove(userKey, goodsId);
            }
        }
        redisTemplate.delete(key);
    }
}