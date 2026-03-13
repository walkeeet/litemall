package org.linlinjava.litemall.db.service;

import com.github.pagehelper.PageHelper;
import org.linlinjava.litemall.db.dao.LitemallGoodsSubscriptionMapper;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscription;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscriptionExample;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LitemallGoodsSubscriptionService {
    @Resource
    private LitemallGoodsSubscriptionMapper goodsSubscriptionMapper;

    /**
     * 根据用户ID和商品ID查询订阅
     */
    public LitemallGoodsSubscription queryByUserIdAndGoodsId(Integer userId, Integer goodsId) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andUserIdEqualTo(userId).andGoodsIdEqualTo(goodsId).andDeletedEqualTo(false);
        return goodsSubscriptionMapper.selectOneByExample(example);
    }

    /**
     * 查询用户的订阅列表
     */
    public List<LitemallGoodsSubscription> queryByUserId(Integer userId, Integer page, Integer limit, String sort, String order) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        LitemallGoodsSubscriptionExample.Criteria criteria = example.createCriteria();

        criteria.andUserIdEqualTo(userId);
        criteria.andStatusEqualTo((byte) 1);
        criteria.andDeletedEqualTo(false);

        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        }

        PageHelper.startPage(page, limit);
        return goodsSubscriptionMapper.selectByExample(example);
    }

    /**
     * 查询商品的订阅用户列表
     */
    public List<LitemallGoodsSubscription> queryByGoodsId(Integer goodsId) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andGoodsIdEqualTo(goodsId).andStatusEqualTo((byte) 1).andDeletedEqualTo(false);
        return goodsSubscriptionMapper.selectByExample(example);
    }

    /**
     * 添加订阅
     */
    public int add(LitemallGoodsSubscription subscription) {
        subscription.setAddTime(LocalDateTime.now());
        subscription.setUpdateTime(LocalDateTime.now());
        return goodsSubscriptionMapper.insertSelective(subscription);
    }

    /**
     * 取消订阅
     */
    public int cancelSubscription(Integer userId, Integer goodsId) {
        LitemallGoodsSubscription subscription = queryByUserIdAndGoodsId(userId, goodsId);
        if (subscription != null) {
            subscription.setStatus((byte) 0);
            subscription.setUpdateTime(LocalDateTime.now());
            return goodsSubscriptionMapper.updateByPrimaryKeySelective(subscription);
        }
        return 0;
    }

    /**
     * 更新订阅
     */
    public int update(LitemallGoodsSubscription subscription) {
        subscription.setUpdateTime(LocalDateTime.now());
        return goodsSubscriptionMapper.updateByPrimaryKeySelective(subscription);
    }

    /**
     * 删除订阅
     */
    public void deleteById(Integer id) {
        goodsSubscriptionMapper.logicalDeleteByPrimaryKey(id);
    }

    /**
     * 检查是否已订阅
     */
    public boolean isSubscribed(Integer userId, Integer goodsId) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andUserIdEqualTo(userId).andGoodsIdEqualTo(goodsId).andStatusEqualTo((byte) 1).andDeletedEqualTo(false);
        return goodsSubscriptionMapper.countByExample(example) > 0;
    }

    /**
     * 管理员查询订阅列表
     */
    public List<LitemallGoodsSubscription> querySelective(Integer userId, Integer goodsId, Integer page, Integer limit, String sort, String order) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        LitemallGoodsSubscriptionExample.Criteria criteria = example.createCriteria();

        if (userId != null) {
            criteria.andUserIdEqualTo(userId);
        }
        if (goodsId != null) {
            criteria.andGoodsIdEqualTo(goodsId);
        }
        criteria.andDeletedEqualTo(false);

        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        }

        PageHelper.startPage(page, limit);
        return goodsSubscriptionMapper.selectByExample(example);
    }
}