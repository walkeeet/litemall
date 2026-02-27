package org.linlinjava.litemall.db.service;

import com.github.pagehelper.PageHelper;
import org.linlinjava.litemall.db.dao.LitemallGoodsSubscribeMapper;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscribe;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscribeExample;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LitemallGoodsSubscribeService {
    @Resource
    private LitemallGoodsSubscribeMapper subscribeMapper;

    public LitemallGoodsSubscribe queryById(Integer id) {
        return subscribeMapper.selectByPrimaryKey(id);
    }

    public List<LitemallGoodsSubscribe> queryByUserId(Integer userId, Integer page, Integer limit, String sort, String order) {
        LitemallGoodsSubscribeExample example = new LitemallGoodsSubscribeExample();
        LitemallGoodsSubscribeExample.Criteria criteria = example.createCriteria();

        criteria.andUserIdEqualTo(userId);
        criteria.andDeletedEqualTo(false);

        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        }

        PageHelper.startPage(page, limit);
        return subscribeMapper.selectByExample(example);
    }

    public List<LitemallGoodsSubscribe> queryByGoodsId(Integer goodsId) {
        LitemallGoodsSubscribeExample example = new LitemallGoodsSubscribeExample();
        example.or().andGoodsIdEqualTo(goodsId).andDeletedEqualTo(false);
        return subscribeMapper.selectByExample(example);
    }

    public LitemallGoodsSubscribe queryByUserIdAndGoodsId(Integer userId, Integer goodsId) {
        LitemallGoodsSubscribeExample example = new LitemallGoodsSubscribeExample();
        example.or().andUserIdEqualTo(userId).andGoodsIdEqualTo(goodsId).andDeletedEqualTo(false);
        return subscribeMapper.selectOneByExample(example);
    }

    public int countByUserId(Integer userId) {
        LitemallGoodsSubscribeExample example = new LitemallGoodsSubscribeExample();
        example.or().andUserIdEqualTo(userId).andDeletedEqualTo(false);
        return (int) subscribeMapper.countByExample(example);
    }

    public int add(LitemallGoodsSubscribe subscribe) {
        subscribe.setAddTime(LocalDateTime.now());
        subscribe.setUpdateTime(LocalDateTime.now());
        return subscribeMapper.insertSelective(subscribe);
    }

    public void deleteById(Integer id) {
        subscribeMapper.logicalDeleteByPrimaryKey(id);
    }

    public void deleteByUserIdAndGoodsId(Integer userId, Integer goodsId) {
        LitemallGoodsSubscribe subscribe = queryByUserIdAndGoodsId(userId, goodsId);
        if (subscribe != null) {
            deleteById(subscribe.getId());
        }
    }

    public void update(LitemallGoodsSubscribe subscribe) {
        subscribe.setUpdateTime(LocalDateTime.now());
        subscribeMapper.updateByPrimaryKeySelective(subscribe);
    }
}
