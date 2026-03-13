package org.linlinjava.litemall.core.listener;

import org.linlinjava.litemall.core.service.RedisStreamService;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscription;
import org.linlinjava.litemall.db.service.LitemallGoodsSubscriptionService;
import org.linlinjava.litemall.db.service.LitemallNoticeUserService;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Component
public class PriceReductionMessageListener implements StreamListener<String, MapRecord<String, String, String>> {

    @Resource
    private LitemallGoodsSubscriptionService subscriptionService;

    @Resource
    private LitemallNoticeUserService noticeUserService;

    @Resource
    private RedisStreamService redisStreamService;

    @PostConstruct
    public void init() {
        redisStreamService.createConsumerGroup();
    }

    @Override
    public void onMessage(MapRecord<String, String, String> message) {
        Map<String, String> value = message.getValue();
        String goodsIdStr = value.get("goodsId");
        String goodsName = value.get("goodsName");
        String oldPrice = value.get("oldPrice");
        String newPrice = value.get("newPrice");

        if (goodsIdStr == null || goodsName == null || oldPrice == null || newPrice == null) {
            redisStreamService.acknowledgeMessage(message.getId());
            return;
        }

        Integer goodsId = Integer.parseInt(goodsIdStr);

        List<LitemallGoodsSubscription> subscriptions = subscriptionService.queryUnNotifiedByGoodsId(goodsId);

        for (LitemallGoodsSubscription subscription : subscriptions) {
            noticeUserService.addPriceReductionNotice(
                    subscription.getUserId(),
                    goodsName,
                    oldPrice,
                    newPrice
            );
            subscriptionService.markAsNotified(subscription.getId());
        }

        redisStreamService.acknowledgeMessage(message.getId());
    }
}