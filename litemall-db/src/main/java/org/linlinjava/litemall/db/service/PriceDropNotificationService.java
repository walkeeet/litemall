package org.linlinjava.litemall.db.service;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.db.domain.LitemallGoods;
import org.linlinjava.litemall.db.domain.LitemallPriceSubscribe;
import org.linlinjava.litemall.db.domain.LitemallUserMessage;
import org.linlinjava.litemall.db.service.redis.RedisPriceSubscribeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 降价通知服务
 * 处理商品降价后的通知逻辑
 */
@Service
public class PriceDropNotificationService {
    private final Log logger = LogFactory.getLog(PriceDropNotificationService.class);

    @Autowired
    private LitemallPriceSubscribeService priceSubscribeService;

    @Autowired
    private LitemallUserMessageService userMessageService;

    @Autowired
    private RedisPriceSubscribeService redisPriceSubscribeService;

    /**
     * 处理商品降价通知
     * 当商家修改商品价格时调用此方法
     *
     * @param goods   商品信息
     * @param oldPrice 原价格
     * @param newPrice 新价格
     */
    @Transactional
    public void handlePriceDrop(LitemallGoods goods, BigDecimal oldPrice, BigDecimal newPrice) {
        if (goods == null || oldPrice == null || newPrice == null) {
            return;
        }

        // 只有降价才发送通知
        if (newPrice.compareTo(oldPrice) >= 0) {
            return;
        }

        Integer goodsId = goods.getId();
        String goodsName = goods.getName();

        // 1. 查询该商品的所有有效订阅
        List<LitemallPriceSubscribe> subscribeList = priceSubscribeService.queryByGoods(goodsId);
        if (subscribeList == null || subscribeList.isEmpty()) {
            return;
        }

        // 2. 发送降价消息到Redis Stream（用于异步处理）
        redisPriceSubscribeService.sendPriceDropMessage(goodsId, goodsName, oldPrice, newPrice, null);

        // 3. 直接发送站内信通知（同步处理，确保及时性）
        sendPriceDropNotifications(goods, oldPrice, newPrice, subscribeList);

        // 4. 更新缓存中的商品价格
        redisPriceSubscribeService.cacheGoodsPrice(goodsId, newPrice);

        logger.info(String.format("商品[%s]降价通知已发送，原价：%s，现价：%s，订阅用户数：%d",
                goodsName, oldPrice.toString(), newPrice.toString(), subscribeList.size()));
    }

    /**
     * 发送降价站内信通知
     *
     * @param goods         商品信息
     * @param oldPrice      原价格
     * @param newPrice      新价格
     * @param subscribeList 订阅列表
     */
    private void sendPriceDropNotifications(LitemallGoods goods, BigDecimal oldPrice, BigDecimal newPrice, List<LitemallPriceSubscribe> subscribeList) {
        String goodsName = goods.getName();
        Integer goodsId = goods.getId();

        // 计算降价信息
        BigDecimal decreaseAmount = oldPrice.subtract(newPrice);
        double decreasePercent = decreaseAmount.doubleValue() / oldPrice.doubleValue() * 100;
        DecimalFormat df = new DecimalFormat("0.00");

        String title = "您关注的商品降价了！";
        String content = String.format("您关注的商品[%s]已降价，原价￥%s，现价￥%s，降幅%.2f%%，快来抢购吧！",
                goodsName, oldPrice.toString(), newPrice.toString(), decreasePercent);

        List<LitemallUserMessage> messageList = new ArrayList<>();

        for (LitemallPriceSubscribe subscribe : subscribeList) {
            // 创建站内信
            LitemallUserMessage message = new LitemallUserMessage();
            message.setUserId(subscribe.getUserId());
            message.setTitle(title);
            message.setContent(content);
            message.setType((byte) 0); // 0-降价通知
            message.setBizId(goodsId);
            message.setBizType("goods");
            messageList.add(message);

            // 标记订阅为已通知
            priceSubscribeService.markAsNotified(subscribe.getId());
        }

        // 批量保存站内信
        if (!messageList.isEmpty()) {
            userMessageService.batchAdd(messageList);
        }
    }

    /**
     * 从Redis Stream消费降价消息并发送通知
     * 此方法可由定时任务或消息监听器调用
     */
    public void consumePriceDropMessages() {
        String consumerName = "consumer-" + Thread.currentThread().getId();
        var messages = redisPriceSubscribeService.readPriceDropMessages(consumerName, 10);

        if (messages == null || messages.isEmpty()) {
            return;
        }

        for (var message : messages) {
            try {
                var value = message.getValue();
                Integer goodsId = Integer.valueOf((String) value.get("goodsId"));
                String goodsName = (String) value.get("goodsName");
                BigDecimal oldPrice = new BigDecimal((String) value.get("oldPrice"));
                BigDecimal newPrice = new BigDecimal((String) value.get("newPrice"));

                // 处理单个降价消息
                processSinglePriceDropMessage(goodsId, goodsName, oldPrice, newPrice);

                // 确认消息已处理
                redisPriceSubscribeService.acknowledgeMessage(message.getId().getValue());
            } catch (Exception e) {
                logger.error("处理降价消息失败", e);
            }
        }
    }

    /**
     * 处理单个降价消息
     *
     * @param goodsId   商品ID
     * @param goodsName 商品名称
     * @param oldPrice  原价格
     * @param newPrice  新价格
     */
    private void processSinglePriceDropMessage(Integer goodsId, String goodsName, BigDecimal oldPrice, BigDecimal newPrice) {
        // 从缓存获取订阅用户
        Set<String> subscriberIds = redisPriceSubscribeService.getGoodsSubscribersFromCache(goodsId);

        if (subscriberIds == null || subscriberIds.isEmpty()) {
            // 缓存中没有，从数据库查询
            List<LitemallPriceSubscribe> subscribeList = priceSubscribeService.queryByGoods(goodsId);
            if (subscribeList == null || subscribeList.isEmpty()) {
                return;
            }

            // 同步缓存
            for (LitemallPriceSubscribe subscribe : subscribeList) {
                redisPriceSubscribeService.cacheGoodsSubscriber(goodsId, subscribe.getUserId());
            }

            subscriberIds = redisPriceSubscribeService.getGoodsSubscribersFromCache(goodsId);
        }

        if (subscriberIds == null || subscriberIds.isEmpty()) {
            return;
        }

        // 计算降价信息
        BigDecimal decreaseAmount = oldPrice.subtract(newPrice);
        double decreasePercent = decreaseAmount.doubleValue() / oldPrice.doubleValue() * 100;

        String title = "您关注的商品降价了！";
        String content = String.format("您关注的商品[%s]已降价，原价￥%s，现价￥%s，降幅%.2f%%，快来抢购吧！",
                goodsName, oldPrice.toString(), newPrice.toString(), decreasePercent);

        List<LitemallUserMessage> messageList = new ArrayList<>();

        for (String subscriberIdStr : subscriberIds) {
            try {
                Integer userId = Integer.valueOf(subscriberIdStr);

                LitemallUserMessage message = new LitemallUserMessage();
                message.setUserId(userId);
                message.setTitle(title);
                message.setContent(content);
                message.setType((byte) 0); // 0-降价通知
                message.setBizId(goodsId);
                message.setBizType("goods");
                messageList.add(message);
            } catch (NumberFormatException e) {
                logger.warn("无效的用户ID: " + subscriberIdStr);
            }
        }

        // 批量保存站内信
        if (!messageList.isEmpty()) {
            userMessageService.batchAdd(messageList);
        }

        logger.info(String.format("从消息队列处理商品[%s]降价通知，订阅用户数：%d", goodsName, messageList.size()));
    }
}
