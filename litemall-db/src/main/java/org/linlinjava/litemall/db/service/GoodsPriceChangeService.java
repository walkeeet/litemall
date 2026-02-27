package org.linlinjava.litemall.db.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.core.redis.RedisStreamProducer;
import org.linlinjava.litemall.db.domain.LitemallGoods;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GoodsPriceChangeService {
    private final Log logger = LogFactory.getLog(GoodsPriceChangeService.class);

    @Autowired
    private LitemallGoodsService goodsService;

    @Autowired
    private RedisStreamProducer redisStreamProducer;

    @Autowired
    private LitemallGoodsProductService productService;

    public void checkAndNotifyPriceChange(Integer goodsId, BigDecimal newPrice) {
        LitemallGoods oldGoods = goodsService.findById(goodsId);
        if (oldGoods == null) {
            logger.warn("Goods not found: " + goodsId);
            return;
        }

        BigDecimal oldPrice = oldGoods.getRetailPrice();
        if (oldPrice == null || newPrice == null) {
            return;
        }

        if (newPrice.compareTo(oldPrice) < 0) {
            logger.info("Price drop detected for goods: " + goodsId + ", from: " + oldPrice + " to: " + newPrice);
            
            redisStreamProducer.sendPriceDropMessage(
                goodsId,
                oldGoods.getName(),
                oldGoods.getPicUrl(),
                oldPrice,
                newPrice
            );
        }
    }

    public void checkAndNotifyProductPriceChange(Integer goodsId, List<ProductPriceInfo> productInfos) {
        LitemallGoods oldGoods = goodsService.findById(goodsId);
        if (oldGoods == null) {
            return;
        }

        BigDecimal oldProductPrice = findMinProductPrice(oldGoods.getRetailPrice());
        BigDecimal newProductPrice = findMinNewPrice(productInfos);

        if (newProductPrice.compareTo(oldProductPrice) < 0) {
            logger.info("Product price drop detected for goods: " + goodsId + ", from: " + oldProductPrice + " to: " + newProductPrice);
            
            redisStreamProducer.sendPriceDropMessage(
                goodsId,
                oldGoods.getName(),
                oldGoods.getPicUrl(),
                oldProductPrice,
                newProductPrice
            );
        }
    }

    private BigDecimal findMinProductPrice(BigDecimal defaultPrice) {
        return defaultPrice;
    }

    private BigDecimal findMinNewPrice(List<ProductPriceInfo> productInfos) {
        if (productInfos == null || productInfos.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal minPrice = new BigDecimal(Integer.MAX_VALUE);
        for (ProductPriceInfo info : productInfos) {
            if (info.getNewPrice() != null && info.getNewPrice().compareTo(minPrice) < 0) {
                minPrice = info.getNewPrice();
            }
        }
        return minPrice;
    }

    public static class ProductPriceInfo {
        private Integer productId;
        private BigDecimal oldPrice;
        private BigDecimal newPrice;

        public ProductPriceInfo(Integer productId, BigDecimal oldPrice, BigDecimal newPrice) {
            this.productId = productId;
            this.oldPrice = oldPrice;
            this.newPrice = newPrice;
        }

        public Integer getProductId() {
            return productId;
        }

        public void setProductId(Integer productId) {
            this.productId = productId;
        }

        public BigDecimal getOldPrice() {
            return oldPrice;
        }

        public void setOldPrice(BigDecimal oldPrice) {
            this.oldPrice = oldPrice;
        }

        public BigDecimal getNewPrice() {
            return newPrice;
        }

        public void setNewPrice(BigDecimal newPrice) {
            this.newPrice = newPrice;
        }
    }
}
