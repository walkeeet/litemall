package org.linlinjava.litemall.core.redis;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscribe;
import org.linlinjava.litemall.db.service.LitemallGoodsSubscribeService;
import org.linlinjava.litemall.db.service.LitemallNoticeUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;

@Component
public class RedisStreamProducer {
    private final Log logger = LogFactory.getLog(RedisStreamProducer.class);

    public static final String PRICE_DROP_STREAM_KEY = "goods:price:drop";
    public static final String PRICE_DROP_CONSUMER_GROUP = "price-drop-consumer-group";

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private LitemallGoodsSubscribeService subscribeService;

    @Autowired
    private LitemallNoticeUserService noticeUserService;

    public void sendPriceDropMessage(Integer goodsId, String goodsName, String picUrl,
                                      BigDecimal oldPrice, BigDecimal newPrice) {
        if (stringRedisTemplate == null) {
            logger.warn("Redis not configured, fallback to sync processing");
            processPriceDropSync(goodsId, goodsName, picUrl, oldPrice, newPrice);
            return;
        }

        List<LitemallGoodsSubscribe> subscribeList = subscribeService.queryByGoodsId(goodsId);
        if (subscribeList == null || subscribeList.isEmpty()) {
            logger.debug("No subscribers for goods: " + goodsId);
            return;
        }

        for (LitemallGoodsSubscribe subscribe : subscribeList) {
            Map<String, String> message = new HashMap<>();
            message.put("userId", String.valueOf(subscribe.getUserId()));
            message.put("goodsId", String.valueOf(goodsId));
            message.put("goodsName", goodsName);
            message.put("picUrl", picUrl != null ? picUrl : "");
            message.put("oldPrice", oldPrice.toPlainString());
            message.put("newPrice", newPrice.toPlainString());
            message.put("subscribeId", String.valueOf(subscribe.getId()));
            message.put("timestamp", String.valueOf(System.currentTimeMillis()));

            try {
                RecordId recordId = stringRedisTemplate.opsForStream().add(
                    PRICE_DROP_STREAM_KEY,
                    message
                );
                logger.info("Price drop message sent, goodsId: " + goodsId + ", userId: " + subscribe.getUserId() + ", recordId: " + recordId);
            } catch (Exception e) {
                logger.error("Failed to send price drop message to Redis Stream, goodsId: " + goodsId + ", userId: " + subscribe.getUserId(), e);
                try {
                    sendPriceDropMessageSync(subscribe.getUserId(), goodsName, oldPrice, newPrice);
                } catch (Exception ex) {
                    logger.error("Sync processing also failed", ex);
                }
            }
        }
    }

    public void sendPriceDropMessageSync(Integer userId, String goodsName,
                                          BigDecimal oldPrice, BigDecimal newPrice) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("userId", userId);
        messageData.put("goodsName", goodsName);
        messageData.put("oldPrice", oldPrice.toPlainString());
        messageData.put("newPrice", newPrice.toPlainString());
        messageData.put("timestamp", System.currentTimeMillis());

        logger.info("Sync price drop notification: " + JSON.toJSONString(messageData));
        
        processPriceDropNotification(userId, goodsName, oldPrice, newPrice);
    }

    private void processPriceDropSync(Integer goodsId, String goodsName, String picUrl,
                                      BigDecimal oldPrice, BigDecimal newPrice) {
        List<LitemallGoodsSubscribe> subscribeList = subscribeService.queryByGoodsId(goodsId);
        if (subscribeList == null || subscribeList.isEmpty()) {
            return;
        }

        for (LitemallGoodsSubscribe subscribe : subscribeList) {
            processPriceDropNotification(subscribe.getUserId(), goodsName, oldPrice, newPrice);
        }
    }

    private void processPriceDropNotification(Integer userId, String goodsName,
                                               BigDecimal oldPrice, BigDecimal newPrice) {
        try {
            noticeUserService.addPriceDropNotice(userId, goodsName, oldPrice.toPlainString(), newPrice.toPlainString());
            logger.info("Price drop notification processed - userId: " + userId + ", goods: " + goodsName + ", " + oldPrice + " -> " + newPrice);
        } catch (Exception e) {
            logger.error("Failed to save price drop notification for userId: " + userId, e);
        }
    }
}
