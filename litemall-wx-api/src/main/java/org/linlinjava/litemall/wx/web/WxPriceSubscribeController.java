package org.linlinjava.litemall.wx.web;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.core.validator.Order;
import org.linlinjava.litemall.core.validator.Sort;
import org.linlinjava.litemall.db.domain.LitemallGoods;
import org.linlinjava.litemall.db.domain.LitemallPriceSubscribe;
import org.linlinjava.litemall.db.service.LitemallGoodsService;
import org.linlinjava.litemall.db.service.LitemallPriceSubscribeService;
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
@RequestMapping("/wx/price-subscribe")
@Validated
public class WxPriceSubscribeController {
    private final Log logger = LogFactory.getLog(WxPriceSubscribeController.class);

    @Autowired
    private LitemallPriceSubscribeService priceSubscribeService;

    @Autowired
    private LitemallGoodsService goodsService;

    /**
     * 订阅商品降价通知
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 操作结果
     */
    @PostMapping("/subscribe")
    public Object subscribe(@LoginUser Integer userId, @NotNull Integer goodsId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        // 检查商品是否存在
        LitemallGoods goods = goodsService.findByIdVO(goodsId);
        if (goods == null) {
            return ResponseUtil.badArgumentValue("商品不存在");
        }

        // 检查是否已订阅
        LitemallPriceSubscribe existSubscribe = priceSubscribeService.queryByUserAndGoods(userId, goodsId);
        if (existSubscribe != null) {
            return ResponseUtil.fail(501, "已订阅该商品降价通知");
        }

        // 创建订阅记录
        LitemallPriceSubscribe subscribe = new LitemallPriceSubscribe();
        subscribe.setUserId(userId);
        subscribe.setGoodsId(goodsId);
        subscribe.setGoodsName(goods.getName());
        subscribe.setGoodsPicUrl(goods.getPicUrl());
        subscribe.setOriginalPrice(goods.getRetailPrice());
        priceSubscribeService.add(subscribe);

        return ResponseUtil.ok();
    }

    /**
     * 取消订阅
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 操作结果
     */
    @PostMapping("/unsubscribe")
    public Object unsubscribe(@LoginUser Integer userId, @NotNull Integer goodsId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        priceSubscribeService.deleteByUserAndGoods(userId, goodsId);

        return ResponseUtil.ok();
    }

    /**
     * 查询用户订阅列表
     *
     * @param userId 用户ID
     * @param page   分页页数
     * @param limit  分页大小
     * @param sort   排序字段
     * @param order  排序方式
     * @return 订阅列表
     */
    @GetMapping("/list")
    public Object list(@LoginUser Integer userId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @Sort @RequestParam(defaultValue = "add_time") String sort,
                       @Order @RequestParam(defaultValue = "desc") String order) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        List<LitemallPriceSubscribe> subscribeList = priceSubscribeService.queryByUser(userId, page, limit, sort, order);

        List<Map<String, Object>> result = new ArrayList<>(subscribeList.size());
        for (LitemallPriceSubscribe subscribe : subscribeList) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", subscribe.getId());
            item.put("goodsId", subscribe.getGoodsId());
            item.put("goodsName", subscribe.getGoodsName());
            item.put("goodsPicUrl", subscribe.getGoodsPicUrl());
            item.put("originalPrice", subscribe.getOriginalPrice());
            item.put("addTime", subscribe.getAddTime());

            // 查询商品当前价格
            LitemallGoods goods = goodsService.findByIdVO(subscribe.getGoodsId());
            if (goods != null) {
                item.put("currentPrice", goods.getRetailPrice());
                // 计算降价幅度
                BigDecimal originalPrice = subscribe.getOriginalPrice();
                BigDecimal currentPrice = goods.getRetailPrice();
                if (currentPrice.compareTo(originalPrice) < 0) {
                    BigDecimal decrease = originalPrice.subtract(currentPrice);
                    item.put("decreaseAmount", decrease);
                    item.put("hasDecreased", true);
                } else {
                    item.put("decreaseAmount", BigDecimal.ZERO);
                    item.put("hasDecreased", false);
                }
            } else {
                item.put("currentPrice", subscribe.getOriginalPrice());
                item.put("decreaseAmount", BigDecimal.ZERO);
                item.put("hasDecreased", false);
            }

            result.add(item);
        }

        return ResponseUtil.okList(result, subscribeList);
    }

    /**
     * 查询用户是否已订阅商品
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 是否已订阅
     */
    @GetMapping("/check")
    public Object check(@LoginUser Integer userId, @NotNull Integer goodsId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        LitemallPriceSubscribe subscribe = priceSubscribeService.queryByUserAndGoods(userId, goodsId);

        Map<String, Object> result = new HashMap<>();
        result.put("isSubscribed", subscribe != null);
        if (subscribe != null) {
            result.put("subscribeId", subscribe.getId());
            result.put("subscribeTime", subscribe.getAddTime());
        }

        return ResponseUtil.ok(result);
    }
}
