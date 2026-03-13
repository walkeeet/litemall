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
    private LitemallGoodsSubscriptionMapper subscriptionMapper;

    public int add(LitemallGoodsSubscription subscription) {
        subscription.setAddTime(LocalDateTime.now());
        subscription.setUpdateTime(LocalDateTime.now());
        subscription.setIsNotified(false);
        return subscriptionMapper.insertSelective(subscription);
    }

    public int updateById(LitemallGoodsSubscription subscription) {
        subscription.setUpdateTime(LocalDateTime.now());
        return subscriptionMapper.updateByPrimaryKeySelective(subscription);
    }

    public void deleteById(Integer id) {
        subscriptionMapper.logicalDeleteByPrimaryKey(id);
    }

    public LitemallGoodsSubscription findById(Integer id) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andIdEqualTo(id).andDeletedEqualTo(false);
        return subscriptionMapper.selectOneByExample(example);
    }

    public LitemallGoodsSubscription queryByUserIdAndGoodsId(Integer userId, Integer goodsId) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andUserIdEqualTo(userId).andGoodsIdEqualTo(goodsId).andDeletedEqualTo(false);
        return subscriptionMapper.selectOneByExample(example);
    }

    public List<LitemallGoodsSubscription> queryByUserId(Integer userId, Integer page, Integer limit, String sort, String order) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        LitemallGoodsSubscriptionExample.Criteria criteria = example.createCriteria();
        criteria.andUserIdEqualTo(userId);
        criteria.andDeletedEqualTo(false);
        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        }
        PageHelper.startPage(page, limit);
        return subscriptionMapper.selectByExample(example);
    }

    public List<LitemallGoodsSubscription> queryByGoodsId(Integer goodsId) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andGoodsIdEqualTo(goodsId).andIsNotifiedEqualTo(false).andDeletedEqualTo(false);
        return subscriptionMapper.selectByExample(example);
    }

    public int countByUserId(Integer userId) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andUserIdEqualTo(userId).andDeletedEqualTo(false);
        return (int) subscriptionMapper.countByExample(example);
    }

    public boolean hasSubscribed(Integer userId, Integer goodsId) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andUserIdEqualTo(userId).andGoodsIdEqualTo(goodsId).andDeletedEqualTo(false);
        return subscriptionMapper.countByExample(example) > 0;
    }

    public List<LitemallGoodsSubscription> queryUnNotifiedByGoodsId(Integer goodsId) {
        LitemallGoodsSubscriptionExample example = new LitemallGoodsSubscriptionExample();
        example.or().andGoodsIdEqualTo(goodsId).andIsNotifiedEqualTo(false).andDeletedEqualTo(false);
        return subscriptionMapper.selectByExample(example);
    }

    public void markAsNotified(Integer id) {
        LitemallGoodsSubscription subscription = new LitemallGoodsSubscription();
        subscription.setId(id);
        subscription.setIsNotified(true);
        subscription.setNotifyTime(LocalDateTime.now());
        subscription.setUpdateTime(LocalDateTime.now());
        subscriptionMapper.updateByPrimaryKeySelective(subscription);
    }
}