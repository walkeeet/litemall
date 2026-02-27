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
    @Resource
    private LitemallNoticeUserMapper noticeUserMapper;

    public static final Byte NOTICE_TYPE_SYSTEM = 0;
    public static final Byte NOTICE_TYPE_PRICE_DROP = 1;

    public LitemallNoticeUser queryById(Integer id) {
        return noticeUserMapper.selectByPrimaryKey(id);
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

    public List<LitemallNoticeUser> queryByUserIdAndType(Integer userId, Byte noticeType, Integer page, Integer limit, String sort, String order) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        LitemallNoticeUserExample.Criteria criteria = example.createCriteria();

        criteria.andUserIdEqualTo(userId);
        criteria.andNoticeTypeEqualTo(noticeType);
        criteria.andDeletedEqualTo(false);

        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        }

        PageHelper.startPage(page, limit);
        return noticeUserMapper.selectByExample(example);
    }

    public List<LitemallNoticeUser> queryUnread(Integer userId, Integer page, Integer limit) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        example.or().andUserIdEqualTo(userId).andReadTimeIsNull().andDeletedEqualTo(false);
        example.setOrderByClause("add_time desc");

        PageHelper.startPage(page, limit);
        return noticeUserMapper.selectByExample(example);
    }

    public int countUnread(Integer userId) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        example.or().andUserIdEqualTo(userId).andReadTimeIsNull().andDeletedEqualTo(false);
        return (int) noticeUserMapper.countByExample(example);
    }

    public int countByUserId(Integer userId) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        example.or().andUserIdEqualTo(userId).andDeletedEqualTo(false);
        return (int) noticeUserMapper.countByExample(example);
    }

    public int add(LitemallNoticeUser noticeUser) {
        noticeUser.setAddTime(LocalDateTime.now());
        noticeUser.setUpdateTime(LocalDateTime.now());
        return noticeUserMapper.insertSelective(noticeUser);
    }

    public void markAsRead(Integer id) {
        LitemallNoticeUser noticeUser = queryById(id);
        if (noticeUser != null) {
            noticeUser.setReadTime(LocalDateTime.now());
            noticeUser.setUpdateTime(LocalDateTime.now());
            noticeUserMapper.updateByPrimaryKeySelective(noticeUser);
        }
    }

    public void markAllAsRead(Integer userId) {
        LitemallNoticeUserExample example = new LitemallNoticeUserExample();
        example.or().andUserIdEqualTo(userId).andReadTimeIsNull().andDeletedEqualTo(false);

        LitemallNoticeUser update = new LitemallNoticeUser();
        update.setReadTime(LocalDateTime.now());
        update.setUpdateTime(LocalDateTime.now());

        noticeUserMapper.updateByExampleSelective(update, example);
    }

    public void deleteById(Integer id) {
        noticeUserMapper.logicalDeleteByPrimaryKey(id);
    }

    public void addPriceDropNotice(Integer userId, String goodsName, String oldPrice, String newPrice) {
        LitemallNoticeUser noticeUser = new LitemallNoticeUser();
        noticeUser.setUserId(userId);
        noticeUser.setNoticeType(NOTICE_TYPE_PRICE_DROP);
        noticeUser.setNoticeTitle("商品降价通知");
        noticeUser.setNoticeContent(String.format("您订阅的商品【%s】已降价！原价¥%s，现价¥%s，快去看看吧！", goodsName, oldPrice, newPrice));
        add(noticeUser);
    }
}
