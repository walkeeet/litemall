package org.linlinjava.litemall.admin.aop;

import java.math.BigDecimal;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.linlinjava.litemall.admin.dto.GoodsAllinone;
import org.linlinjava.litemall.core.redis.RedisStreamProducer;
import org.linlinjava.litemall.db.domain.LitemallGoods;
import org.linlinjava.litemall.db.domain.LitemallGoodsProduct;
import org.linlinjava.litemall.db.service.LitemallGoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1)
public class GoodsPriceAspect {
    private final Log logger = LogFactory.getLog(GoodsPriceAspect.class);

    @Autowired
    private LitemallGoodsService goodsService;

    @Autowired
    private RedisStreamProducer redisStreamProducer;

    @Around("execution(* org.linlinjava.litemall.admin.service.AdminGoodsService.update(..)) && args(goodsAllinone)")
    public Object aroundGoodsUpdate(ProceedingJoinPoint joinPoint, GoodsAllinone goodsAllinone) throws Throwable {
        LitemallGoods goods = goodsAllinone.getGoods();
        if (goods == null || goods.getId() == null) {
            return joinPoint.proceed();
        }

        LitemallGoods oldGoods = goodsService.findById(goods.getId());
        if (oldGoods == null) {
            return joinPoint.proceed();
        }

        BigDecimal oldPrice = oldGoods.getRetailPrice();
        LitemallGoodsProduct[] products = goodsAllinone.getProducts();
        BigDecimal newPrice = calculateNewPrice(goods, products);
        String goodsName = oldGoods.getName();
        String picUrl = oldGoods.getPicUrl();
        Integer goodsId = goods.getId();

        Object result = joinPoint.proceed();

        try {
            if (newPrice != null && oldPrice != null && newPrice.compareTo(oldPrice) < 0) {
                logger.info("Goods price change detected - goodsId: " + goodsId + ", old: " + oldPrice + ", new: " + newPrice);
                redisStreamProducer.sendPriceDropMessage(goodsId, goodsName, picUrl, oldPrice, newPrice);
            }
        } catch (Exception e) {
            logger.error("Failed to handle price change notification", e);
        }

        return result;
    }

    private BigDecimal calculateNewPrice(LitemallGoods goods, LitemallGoodsProduct[] products) {
        if (goods.getRetailPrice() != null) {
            return goods.getRetailPrice();
        }
        
        if (products == null || products.length == 0) {
            return null;
        }

        BigDecimal minPrice = new BigDecimal(Integer.MAX_VALUE);
        for (LitemallGoodsProduct product : products) {
            BigDecimal productPrice = product.getPrice();
            if (productPrice != null && productPrice.compareTo(minPrice) < 0) {
                minPrice = productPrice;
            }
        }
        
        return minPrice.compareTo(new BigDecimal(Integer.MAX_VALUE)) < 0 ? minPrice : null;
    }
}
