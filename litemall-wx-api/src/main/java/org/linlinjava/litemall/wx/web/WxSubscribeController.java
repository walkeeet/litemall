package org.linlinjava.litemall.wx.web;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.validation.constraints.NotNull;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.core.util.JacksonUtil;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.core.validator.Order;
import org.linlinjava.litemall.core.validator.Sort;
import org.linlinjava.litemall.db.domain.LitemallGoods;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscribe;
import org.linlinjava.litemall.db.service.LitemallGoodsService;
import org.linlinjava.litemall.db.service.LitemallGoodsSubscribeService;
import org.linlinjava.litemall.wx.annotation.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wx/subscribe")
@Validated
public class WxSubscribeController {
    private final Log logger = LogFactory.getLog(WxSubscribeController.class);

    @Autowired
    private LitemallGoodsSubscribeService subscribeService;
    @Autowired
    private LitemallGoodsService goodsService;

    @GetMapping("list")
    public Object list(@LoginUser Integer userId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @Sort @RequestParam(defaultValue = "add_time") String sort,
                       @Order @RequestParam(defaultValue = "desc") String order) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        List<LitemallGoodsSubscribe> subscribeList = subscribeService.queryByUserId(userId, page, limit, sort, order);

        List<Object> subscribes = new ArrayList<>(subscribeList.size());
        for (LitemallGoodsSubscribe subscribe : subscribeList) {
            Map<String, Object> s = new HashMap<>();
            s.put("id", subscribe.getId());
            s.put("goodsId", subscribe.getGoodsId());
            s.put("goodsName", subscribe.getGoodsName());
            s.put("picUrl", subscribe.getPicUrl());
            s.put("retailPrice", subscribe.getRetailPrice());
            s.put("addTime", subscribe.getAddTime());

            LitemallGoods goods = goodsService.findById(subscribe.getGoodsId());
            if (goods != null) {
                s.put("currentPrice", goods.getRetailPrice());
                BigDecimal priceDrop = subscribe.getRetailPrice().subtract(goods.getRetailPrice());
                s.put("priceDrop", priceDrop);
                s.put("hasDrop", priceDrop.compareTo(BigDecimal.ZERO) > 0);
            } else {
                s.put("currentPrice", null);
                s.put("priceDrop", BigDecimal.ZERO);
                s.put("hasDrop", false);
            }
            subscribes.add(s);
        }

        return ResponseUtil.okList(subscribes, subscribeList);
    }

    @PostMapping("add")
    public Object add(@LoginUser Integer userId, @RequestBody String body) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        Integer goodsId = JacksonUtil.parseInteger(body, "goodsId");
        if (goodsId == null) {
            return ResponseUtil.badArgument();
        }

        LitemallGoodsSubscribe existing = subscribeService.queryByUserIdAndGoodsId(userId, goodsId);
        if (existing != null) {
            return ResponseUtil.fail(700, "已经订阅该商品");
        }

        LitemallGoods goods = goodsService.findById(goodsId);
        if (goods == null) {
            return ResponseUtil.badArgument();
        }

        LitemallGoodsSubscribe subscribe = new LitemallGoodsSubscribe();
        subscribe.setUserId(userId);
        subscribe.setGoodsId(goodsId);
        subscribe.setGoodsName(goods.getName());
        subscribe.setPicUrl(goods.getPicUrl());
        subscribe.setRetailPrice(goods.getRetailPrice());
        subscribeService.add(subscribe);

        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    public Object delete(@LoginUser Integer userId, @RequestBody String body) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        Integer goodsId = JacksonUtil.parseInteger(body, "goodsId");
        if (goodsId == null) {
            return ResponseUtil.badArgument();
        }

        subscribeService.deleteByUserIdAndGoodsId(userId, goodsId);

        return ResponseUtil.ok();
    }

    @GetMapping("count")
    public Object count(@LoginUser Integer userId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        int count = subscribeService.countByUserId(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);

        return ResponseUtil.ok(data);
    }

    @GetMapping("status")
    public Object status(@LoginUser Integer userId, @NotNull Integer goodsId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        LitemallGoodsSubscribe subscribe = subscribeService.queryByUserIdAndGoodsId(userId, goodsId);
        Map<String, Object> data = new HashMap<>();
        data.put("subscribed", subscribe != null);
        if (subscribe != null) {
            data.put("id", subscribe.getId());
            data.put("retailPrice", subscribe.getRetailPrice());
        }

        return ResponseUtil.ok(data);
    }
}
