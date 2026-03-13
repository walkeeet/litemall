package org.linlinjava.litemall.core.redis;

import org.linlinjava.litemall.db.domain.LitemallGoodsSubscription;
import org.linlinjava.litemall.db.domain.LitemallUserNotice;
import org.linlinjava.litemall.db.service.LitemallGoodsSubscriptionService;
import org.linlinjava.litemall.db.service.LitemallUserNoticeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商品降价消息消费者
 * 从Redis Stream中消费降价消息，并给订阅用户发送站内信
 */
@Component
public class PriceDropMessageConsumer implements StreamListener<String, MapRecord<String, String, String>> {
    private static final Logger logger = LoggerFactory.getLogger(PriceDropMessageConsumer.class);

    private final LitemallGoodsSubscriptionService subscriptionService;

    private final LitemallUserNoticeService userNoticeService;

    public PriceDropMessageConsumer(LitemallGoodsSubscriptionService subscriptionService,
                                    LitemallUserNoticeService userNoticeService) {
        this.subscriptionService = subscriptionService;
        this.userNoticeService = userNoticeService;
    }

    @Override
    public void onMessage(MapRecord<String, String, String> message) {
        try {
            Map<String, String> values = message.getValue();
            Integer goodsId = Integer.valueOf(values.get("goodsId"));
            String goodsName = values.get("goodsName");
            BigDecimal originalPrice = new BigDecimal(values.get("originalPrice"));
            BigDecimal newPrice = new BigDecimal(values.get("newPrice"));

            logger.info("开始处理商品降价消息: goodsId={}, goodsName={}, 原价={}, 新价={}",
                    goodsId, goodsName, originalPrice, newPrice);

            // 查询该商品的所有订阅用户
            List<LitemallGoodsSubscription> subscriptions = subscriptionService.queryByGoodsId(goodsId);

            if (subscriptions.isEmpty()) {
                logger.info("商品{}没有订阅用户，无需发送通知", goodsId);
                return;
            }

            logger.info("商品{}有{}个订阅用户，开始发送站内信", goodsId, subscriptions.size());

            // 给每个订阅用户发送站内信
            for (LitemallGoodsSubscription subscription : subscriptions) {
                LitemallUserNotice notice = new LitemallUserNotice();
                notice.setUserId(subscription.getUserId());
                notice.setTitle("商品降价通知");
                notice.setContent(String.format("您订阅的商品【%s】已降价，原价%.2f元，现价%.2f元，降价%.2f元！",
                        goodsName, originalPrice, newPrice, originalPrice.subtract(newPrice)));
                notice.setType((byte) 1); // 1表示降价通知类型

                userNoticeService.add(notice);
                logger.info("已给用户{}发送商品{}降价通知", subscription.getUserId(), goodsId);
            }

            logger.info("商品{}降价消息处理完成，共发送{}条通知", goodsId, subscriptions.size());
        } catch (Exception e) {
            logger.error("处理商品降价消息异常", e);
        }
    }
}
