package org.linlinjava.litemall.admin.service;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.admin.dto.GoodsAllinone;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.db.domain.LitemallGoods;
import org.linlinjava.litemall.db.service.LitemallGoodsService;
import org.linlinjava.litemall.db.service.PriceDropNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 扩展AdminGoodsService，添加降价通知功能
 */
@Service
public class AdminGoodsServiceWithPriceDrop {
    private final Log logger = LogFactory.getLog(AdminGoodsServiceWithPriceDrop.class);

    @Autowired
    private AdminGoodsService adminGoodsService;

    @Autowired
    private LitemallGoodsService goodsService;

    @Autowired
    private PriceDropNotificationService priceDropNotificationService;

    /**
     * 编辑商品（带降价通知）
     * 在原有编辑功能基础上，增加降价检测和通知逻辑
     *
     * @param goodsAllinone 商品信息
     * @return 操作结果
     */
    @Transactional
    public Object updateWithPriceDropCheck(GoodsAllinone goodsAllinone) {
        LitemallGoods goods = goodsAllinone.getGoods();
        Integer goodsId = goods.getId();

        // 获取商品原价格
        LitemallGoods oldGoods = goodsService.findById(goodsId);
        BigDecimal oldPrice = oldGoods != null ? oldGoods.getRetailPrice() : null;

        // 调用原有的更新方法
        Object result = adminGoodsService.update(goodsAllinone);

        // 检查是否更新成功
        if (result != null && ResponseUtil.isOk(result)) {
            // 获取商品新价格
            LitemallGoods newGoods = goodsService.findById(goodsId);
            BigDecimal newPrice = newGoods != null ? newGoods.getRetailPrice() : null;

            // 如果价格发生变化，检查是否需要发送降价通知
            if (oldPrice != null && newPrice != null && newPrice.compareTo(oldPrice) < 0) {
                try {
                    priceDropNotificationService.handlePriceDrop(newGoods, oldPrice, newPrice);
                } catch (Exception e) {
                    logger.error("发送降价通知失败", e);
                    // 通知失败不影响商品更新
                }
            }
        }

        return result;
    }

    /**
     * 直接修改商品价格（用于商家单独修改价格场景）
     *
     * @param goodsId   商品ID
     * @param newPrice  新价格
     * @return 操作结果
     */
    @Transactional
    public Object updateGoodsPrice(Integer goodsId, BigDecimal newPrice) {
        if (goodsId == null || newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseUtil.badArgument();
        }

        // 获取商品原价格
        LitemallGoods oldGoods = goodsService.findById(goodsId);
        if (oldGoods == null) {
            return ResponseUtil.badArgumentValue("商品不存在");
        }

        BigDecimal oldPrice = oldGoods.getRetailPrice();

        // 更新商品价格
        LitemallGoods goods = new LitemallGoods();
        goods.setId(goodsId);
        goods.setRetailPrice(newPrice);
        goodsService.updateById(goods);

        // 获取更新后的商品
        LitemallGoods newGoods = goodsService.findById(goodsId);

        // 如果降价，发送通知
        if (newPrice.compareTo(oldPrice) < 0) {
            try {
                priceDropNotificationService.handlePriceDrop(newGoods, oldPrice, newPrice);
            } catch (Exception e) {
                logger.error("发送降价通知失败", e);
            }
        }

        return ResponseUtil.ok();
    }
}
