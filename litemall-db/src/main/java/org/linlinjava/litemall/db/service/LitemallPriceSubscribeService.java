package org.linlinjava.litemall.db.service;

import com.github.pagehelper.PageHelper;
import org.linlinjava.litemall.db.dao.LitemallPriceSubscribeMapper;
import org.linlinjava.litemall.db.domain.LitemallPriceSubscribe;
import org.linlinjava.litemall.db.domain.LitemallPriceSubscribeExample;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LitemallPriceSubscribeService {

    @Resource
    private LitemallPriceSubscribeMapper priceSubscribeMapper;

    /**
     * 查询用户是否已订阅商品
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 订阅记录
     */
    public LitemallPriceSubscribe queryByUserAndGoods(Integer userId, Integer goodsId) {
        LitemallPriceSubscribeExample example = new LitemallPriceSubscribeExample();
        example.or().andUserIdEqualTo(userId)
                .andGoodsIdEqualTo(goodsId)
                .andStatusEqualTo((byte) 0)
                .andDeletedEqualTo(false);
        return priceSubscribeMapper.selectOneByExample(example);
    }

    /**
     * 查询用户的订阅列表
     *
     * @param userId 用户ID
     * @param page   分页页数
     * @param limit  分页大小
     * @param sort   排序字段
     * @param order  排序方式
     * @return 订阅列表
     */
    public List<LitemallPriceSubscribe> queryByUser(Integer userId, Integer page, Integer limit, String sort, String order) {
        LitemallPriceSubscribeExample example = new LitemallPriceSubscribeExample();
        LitemallPriceSubscribeExample.Criteria criteria = example.createCriteria();
        criteria.andUserIdEqualTo(userId);
        criteria.andStatusEqualTo((byte) 0);
        criteria.andDeletedEqualTo(false);

        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        } else {
            example.setOrderByClause("add_time desc");
        }

        PageHelper.startPage(page, limit);
        return priceSubscribeMapper.selectByExample(example);
    }

    /**
     * 查询商品的订阅列表（用于降价通知）
     *
     * @param goodsId 商品ID
     * @return 订阅列表
     */
    public List<LitemallPriceSubscribe> queryByGoods(Integer goodsId) {
        LitemallPriceSubscribeExample example = new LitemallPriceSubscribeExample();
        example.or().andGoodsIdEqualTo(goodsId)
                .andStatusEqualTo((byte) 0)
                .andDeletedEqualTo(false);
        return priceSubscribeMapper.selectByExample(example);
    }

    /**
     * 添加订阅
     *
     * @param subscribe 订阅信息
     * @return 影响行数
     */
    public int add(LitemallPriceSubscribe subscribe) {
        subscribe.setAddTime(LocalDateTime.now());
        subscribe.setUpdateTime(LocalDateTime.now());
        subscribe.setStatus((byte) 0);
        return priceSubscribeMapper.insertSelective(subscribe);
    }

    /**
     * 取消订阅（逻辑删除）
     *
     * @param id 订阅ID
     */
    public void deleteById(Integer id) {
        LitemallPriceSubscribe subscribe = new LitemallPriceSubscribe();
        subscribe.setId(id);
        subscribe.setStatus((byte) 1);
        subscribe.setUpdateTime(LocalDateTime.now());
        priceSubscribeMapper.updateByPrimaryKeySelective(subscribe);
    }

    /**
     * 根据用户ID和商品ID取消订阅
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     */
    public void deleteByUserAndGoods(Integer userId, Integer goodsId) {
        LitemallPriceSubscribeExample example = new LitemallPriceSubscribeExample();
        example.or().andUserIdEqualTo(userId)
                .andGoodsIdEqualTo(goodsId)
                .andStatusEqualTo((byte) 0)
                .andDeletedEqualTo(false);

        LitemallPriceSubscribe subscribe = new LitemallPriceSubscribe();
        subscribe.setStatus((byte) 1);
        subscribe.setUpdateTime(LocalDateTime.now());
        priceSubscribeMapper.updateByExampleSelective(subscribe, example);
    }

    /**
     * 标记订阅为已通知
     *
     * @param id 订阅ID
     */
    public void markAsNotified(Integer id) {
        LitemallPriceSubscribe subscribe = new LitemallPriceSubscribe();
        subscribe.setId(id);
        subscribe.setStatus((byte) 2);
        subscribe.setUpdateTime(LocalDateTime.now());
        priceSubscribeMapper.updateByPrimaryKeySelective(subscribe);
    }

    /**
     * 查询订阅详情
     *
     * @param id 订阅ID
     * @return 订阅信息
     */
    public LitemallPriceSubscribe findById(Integer id) {
        return priceSubscribeMapper.selectByPrimaryKey(id);
    }

    /**
     * 统计用户订阅数量
     *
     * @param userId 用户ID
     * @return 订阅数量
     */
    public int countByUser(Integer userId) {
        LitemallPriceSubscribeExample example = new LitemallPriceSubscribeExample();
        example.or().andUserIdEqualTo(userId)
                .andStatusEqualTo((byte) 0)
                .andDeletedEqualTo(false);
        return (int) priceSubscribeMapper.countByExample(example);
    }
}
