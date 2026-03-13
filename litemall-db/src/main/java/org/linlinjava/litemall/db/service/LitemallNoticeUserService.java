package org.linlinjava.litemall.db.service;

import com.github.pagehelper.PageHelper;
import org.linlinjava.litemall.db.dao.LitemallNoticeUserMapper;
import org.linlinjava.litemall.db.domain.LitemallNoticeUser;
import org.linlinjava.litemall.db.domain.LitemallNoticeUserExample;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LitemallNoticeUserService {
    public static final int TYPE_SYSTEM = 0;
    public static final int TYPE_PRICE_REDUCTION = 1;
    public static final int TYPE_ORDER = 2;

    @Resource
    private LitemallNoticeUserMapper noticeUserMapper;

    public int add(LitemallNoticeUser noticeUser) {
        noticeUser.setAddTime(LocalDateTime.now());
        noticeUser.setUpdateTime(LocalDateTime.now());
        return noticeUserMapper.insertSelective(noticeUser);
    }

    public void addPriceReductionNotice(Integer userId, String goodsName, String originalPrice, String newPrice) {
        LitemallNoticeUser noticeUser = new LitemallNoticeUser();
        noticeUser.setUserId(userId);
        noticeUser.setTitle("商品降价通知");
        noticeUser.setContent("您关注的商品【" + goodsName + "】已降价，原价" + originalPrice + "元，现价" + newPrice + "元，快去看看吧！");
        noticeUser.setType(TYPE_PRICE_REDUCTION);
        add(noticeUser);
    }

    public int updateById(LitemallNoticeUser noticeUser) {
        noticeUser.setUpdateTime(LocalDateTime.now());
        return noticeUserMapper.updateByPrimaryKeySelective(noticeUser);
    }

    public void deleteById(Integer id) {
        noticeUserMapper.logicalDeleteByPrimaryKey(id);
    }

    public LitemallNoticeUser findById(Integer id) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        example.or().andIdEqualTo(id).andDeletedEqualTo(false);
        return noticeUserMapper.selectOneByExample(example);
    }

    public List<LitemallNoticeUser> queryByUserId(Integer userId, Integer page, Integer limit, String sort, String order) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        LitemallNoticeUserExample.Criteria criteria = example.createCriteria();
        criteria.andUserIdEqualTo(userId);
        criteria.andDeletedEqualTo(false);
        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        }
        PageHelper.startPage(page, limit);
        return noticeUserMapper.selectByExample(example);
    }

    public List<LitemallNoticeUser> queryUnreadByUserId(Integer userId, Integer page, Integer limit) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        example.or().andUserIdEqualTo(userId).andReadTimeIsNull().andDeletedEqualTo(false);
        example.setOrderByClause("add_time desc");
        PageHelper.startPage(page, limit);
        return noticeUserMapper.selectByExample(example);
    }

    public int countUnreadByUserId(Integer userId) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        example.or().andUserIdEqualTo(userId).andReadTimeIsNull().andDeletedEqualTo(false);
        return (int) noticeUserMapper.countByExample(example);
    }

    public void markAsRead(Integer id) {
        LitemallNoticeUser noticeUser = new LitemallNoticeUser();
        noticeUser.setId(id);
        noticeUser.setReadTime(LocalDateTime.now());
        noticeUser.setUpdateTime(LocalDateTime.now());
        noticeUserMapper.updateByPrimaryKeySelective(noticeUser);
    }

    public void markAllAsRead(Integer userId) {
        LitemallNoticeUser noticeUser = new LitemallNoticeUser();
        noticeUser.setReadTime(LocalDateTime.now());
        noticeUser.setUpdateTime(LocalDateTime.now());
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        example.or().andUserIdEqualTo(userId).andReadTimeIsNull().andDeletedEqualTo(false);
        noticeUserMapper.updateByExampleSelective(noticeUser, example);
    }
}