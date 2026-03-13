package org.linlinjava.litemall.wx.web;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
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
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品降价订阅服务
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

    /**
     * 用户订阅列表
     *
     * @param userId 用户ID
     * @param page   分页页数
     * @param limit  分页大小
     * @param sort   排序字段
     * @param order  排序方式
     * @return 订阅列表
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
            Map<String, Object> s = new HashMap<>();
            s.put("id", subscription.getId());
            s.put("goodsId", subscription.getGoodsId());
            s.put("goodsName", subscription.getGoodsName());
            s.put("originalPrice", subscription.getOriginalPrice());
            s.put("status", subscription.getStatus());
            s.put("addTime", subscription.getAddTime());

            // 查询当前商品价格
            LitemallGoods goods = goodsService.findById(subscription.getGoodsId());
            if (goods != null) {
                s.put("currentPrice", goods.getRetailPrice());
                s.put("picUrl", goods.getPicUrl());
                s.put("brief", goods.getBrief());
                // 计算降价幅度
                BigDecimal priceDrop = subscription.getOriginalPrice().subtract(goods.getRetailPrice());
                s.put("priceDrop", priceDrop);
                s.put("isDropped", priceDrop.compareTo(BigDecimal.ZERO) > 0);
            }
            subscriptions.add(s);
        }

        return ResponseUtil.okList(subscriptions, subscriptionList);
    }

    /**
     * 添加降价订阅
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 操作结果
     */
    @PostMapping("subscribe")
    public Object subscribe(@LoginUser Integer userId,
                            @NotNull @RequestParam Integer goodsId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        // 检查是否已订阅
        if (subscriptionService.isSubscribed(userId, goodsId)) {
            return ResponseUtil.fail(600, "已订阅该商品降价提醒");
        }

        // 查询商品信息
        LitemallGoods goods = goodsService.findById(goodsId);
        if (goods == null) {
            return ResponseUtil.badArgumentValue();
        }

        LitemallGoodsSubscription subscription = new LitemallGoodsSubscription();
        subscription.setUserId(userId);
        subscription.setGoodsId(goodsId);
        subscription.setGoodsName(goods.getName());
        subscription.setOriginalPrice(goods.getRetailPrice());
        subscription.setStatus((byte) 1);

        subscriptionService.add(subscription);
        return ResponseUtil.ok();
    }

    /**
     * 取消降价订阅
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 操作结果
     */
    @PostMapping("unsubscribe")
    public Object unsubscribe(@LoginUser Integer userId,
                              @NotNull @RequestParam Integer goodsId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        int result = subscriptionService.cancelSubscription(userId, goodsId);
        if (result == 0) {
            return ResponseUtil.fail(601, "未找到该订阅");
        }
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
    public Object check(@LoginUser Integer userId,
                        @NotNull @RequestParam Integer goodsId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        boolean isSubscribed = subscriptionService.isSubscribed(userId, goodsId);
        Map<String, Object> result = new HashMap<>();
        result.put("isSubscribed", isSubscribed);
        return ResponseUtil.ok(result);
    }
}
