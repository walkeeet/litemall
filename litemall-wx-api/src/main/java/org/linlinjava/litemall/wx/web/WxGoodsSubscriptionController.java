package org.linlinjava.litemall.wx.web;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.core.service.GoodsSubscriptionCacheService;
import org.linlinjava.litemall.core.util.JacksonUtil;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.core.validator.Order;
import org.linlinjava.litemall.core.validator.Sort;
import org.linlinjava.litemall.db.domain.LitemallGoods;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscription;
import org.linlinjava.litemall.db.service.LitemallGoodsService;
import org.linlinjava.litemall.db.service.LitemallGoodsSubscriptionService;
import org.linlinjava.litemall.wx.annotation.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户商品降价订阅服务
 */
@RestController
@RequestMapping("/wx/subscription")
@Validated
public class WxGoodsSubscriptionController {
    private final Log logger = LogFactory.getLog(WxGoodsSubscriptionController.class);

    @Autowired
    private LitemallGoodsSubscriptionService subscriptionService;

    @Autowired
    private LitemallGoodsService goodsService;

    @Autowired
    private GoodsSubscriptionCacheService cacheService;

    /**
     * 用户订阅列表
     *
     * @param userId 用户ID
     * @param page   分页页数
     * @param limit  分页大小
     * @param sort   排序字段
     * @param order  排序方式
     * @return 用户订阅列表
     */
    @GetMapping("list")
    public Object list(@LoginUser Integer userId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @Sort @RequestParam(defaultValue = "add_time") String sort,
                       @Order @RequestParam(defaultValue = "desc") String order) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        List<LitemallGoodsSubscription> subscriptionList = subscriptionService.queryByUserId(userId, page, limit, sort, order);

        List<Object> subscriptions = new ArrayList<>(subscriptionList.size());
        for (LitemallGoodsSubscription subscription : subscriptionList) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", subscription.getId());
            item.put("goodsId", subscription.getGoodsId());
            item.put("originalPrice", subscription.getOriginalPrice());
            item.put("expectedPrice", subscription.getExpectedPrice());
            item.put("isNotified", subscription.getIsNotified());
            item.put("addTime", subscription.getAddTime());

            LitemallGoods goods = goodsService.findById(subscription.getGoodsId());
            if (goods != null) {
                item.put("name", goods.getName());
                item.put("brief", goods.getBrief());
                item.put("picUrl", goods.getPicUrl());
                item.put("currentPrice", goods.getRetailPrice());
            }
            subscriptions.add(item);
        }

        return ResponseUtil.okList(subscriptions, subscriptionList);
    }

    /**
     * 添加商品订阅
     *
     * @param userId 用户ID
     * @param body   请求内容
     * @return 操作结果
     */
    @PostMapping("subscribe")
    public Object subscribe(@LoginUser Integer userId, @RequestBody String body) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        Integer goodsId = JacksonUtil.parseInteger(body, "goodsId");
        BigDecimal expectedPrice = JacksonUtil.parseBigDecimal(body, "expectedPrice");

        if (goodsId == null) {
            return ResponseUtil.badArgument();
        }

        LitemallGoods goods = goodsService.findById(goodsId);
        if (goods == null) {
            return ResponseUtil.badArgumentValue();
        }

        if (subscriptionService.hasSubscribed(userId, goodsId)) {
            return ResponseUtil.fail(600, "您已经订阅过该商品");
        }

        LitemallGoodsSubscription subscription = new LitemallGoodsSubscription();
        subscription.setUserId(userId);
        subscription.setGoodsId(goodsId);
        subscription.setOriginalPrice(goods.getRetailPrice());
        subscription.setExpectedPrice(expectedPrice != null ? expectedPrice : goods.getRetailPrice());

        subscriptionService.add(subscription);
        cacheService.addSubscription(userId, goodsId);

        return ResponseUtil.ok();
    }

    /**
     * 取消商品订阅
     *
     * @param userId 用户ID
     * @param body   请求内容
     * @return 操作结果
     */
    @PostMapping("unsubscribe")
    public Object unsubscribe(@LoginUser Integer userId, @RequestBody String body) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        Integer goodsId = JacksonUtil.parseInteger(body, "goodsId");
        if (goodsId == null) {
            return ResponseUtil.badArgument();
        }

        LitemallGoodsSubscription subscription = subscriptionService.queryByUserIdAndGoodsId(userId, goodsId);
        if (subscription == null) {
            return ResponseUtil.fail(601, "您未订阅该商品");
        }

        subscriptionService.deleteById(subscription.getId());
        cacheService.removeSubscription(userId, goodsId);

        return ResponseUtil.ok();
    }

    /**
     * 检查是否已订阅
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 检查结果
     */
    @GetMapping("check")
    public Object check(@LoginUser Integer userId, @NotNull Integer goodsId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        Map<String, Object> result = new HashMap<>();
        boolean subscribed = subscriptionService.hasSubscribed(userId, goodsId);
        result.put("subscribed", subscribed);

        if (subscribed) {
            LitemallGoodsSubscription subscription = subscriptionService.queryByUserIdAndGoodsId(userId, goodsId);
            if (subscription != null) {
                result.put("expectedPrice", subscription.getExpectedPrice());
            }
        }

        return ResponseUtil.ok(result);
    }

    /**
     * 更新期望价格
     *
     * @param userId 用户ID
     * @param body   请求内容
     * @return 操作结果
     */
    @PostMapping("updateExpectedPrice")
    public Object updateExpectedPrice(@LoginUser Integer userId, @RequestBody String body) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        Integer goodsId = JacksonUtil.parseInteger(body, "goodsId");
        BigDecimal expectedPrice = JacksonUtil.parseBigDecimal(body, "expectedPrice");

        if (goodsId == null || expectedPrice == null) {
            return ResponseUtil.badArgument();
        }

        LitemallGoodsSubscription subscription = subscriptionService.queryByUserIdAndGoodsId(userId, goodsId);
        if (subscription == null) {
            return ResponseUtil.fail(601, "您未订阅该商品");
        }

        subscription.setExpectedPrice(expectedPrice);
        subscriptionService.updateById(subscription);

        return ResponseUtil.ok();
    }
}