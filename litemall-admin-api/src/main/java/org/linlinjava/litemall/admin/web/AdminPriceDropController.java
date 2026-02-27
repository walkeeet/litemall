package org.linlinjava.litemall.admin.web;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.linlinjava.litemall.admin.annotation.RequiresPermissionsDesc;
import org.linlinjava.litemall.admin.service.AdminGoodsServiceWithPriceDrop;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.db.domain.LitemallPriceSubscribe;
import org.linlinjava.litemall.db.service.LitemallPriceSubscribeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 降价订阅管理接口
 * 供商家查看商品的订阅情况
 */
@RestController
@RequestMapping("/admin/price-drop")
@Validated
public class AdminPriceDropController {
    private final Log logger = LogFactory.getLog(AdminPriceDropController.class);

    @Autowired
    private LitemallPriceSubscribeService priceSubscribeService;

    @Autowired
    private AdminGoodsServiceWithPriceDrop adminGoodsServiceWithPriceDrop;

    /**
     * 查询商品的订阅列表
     *
     * @param goodsId 商品ID
     * @return 订阅列表
     */
    @RequiresPermissions("admin:price-drop:list")
    @RequiresPermissionsDesc(menu = {"商品管理", "降价订阅"}, button = "查询")
    @GetMapping("/list")
    public Object list(@NotNull Integer goodsId) {
        List<LitemallPriceSubscribe> subscribeList = priceSubscribeService.queryByGoods(goodsId);
        return ResponseUtil.okList(subscribeList);
    }

    /**
     * 修改商品价格（带降价通知）
     *
     * @param goodsId  商品ID
     * @param newPrice 新价格
     * @return 操作结果
     */
    @RequiresPermissions("admin:price-drop:update-price")
    @RequiresPermissionsDesc(menu = {"商品管理", "降价订阅"}, button = "修改价格")
    @PostMapping("/update-price")
    public Object updatePrice(@NotNull Integer goodsId, @NotNull BigDecimal newPrice) {
        return adminGoodsServiceWithPriceDrop.updateGoodsPrice(goodsId, newPrice);
    }

    /**
     * 统计商品的订阅数量
     *
     * @param goodsId 商品ID
     * @return 订阅数量
     */
    @RequiresPermissions("admin:price-drop:count")
    @RequiresPermissionsDesc(menu = {"商品管理", "降价订阅"}, button = "统计")
    @GetMapping("/count")
    public Object count(@NotNull Integer goodsId) {
        List<LitemallPriceSubscribe> subscribeList = priceSubscribeService.queryByGoods(goodsId);
        return ResponseUtil.ok(subscribeList.size());
    }
}
