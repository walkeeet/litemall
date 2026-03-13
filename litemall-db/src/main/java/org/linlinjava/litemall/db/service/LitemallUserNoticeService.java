package org.linlinjava.litemall.db.service;

import com.github.pagehelper.PageHelper;
import org.linlinjava.litemall.db.dao.LitemallUserNoticeMapper;
import org.linlinjava.litemall.db.domain.LitemallUserNotice;
import org.linlinjava.litemall.db.domain.LitemallUserNoticeExample;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LitemallUserNoticeService {
    @Resource
    private LitemallUserNoticeMapper userNoticeMapper;

    /**
     * 添加站内信
     */
    public int add(LitemallUserNotice notice) {
        notice.setAddTime(LocalDateTime.now());
        notice.setUpdateTime(LocalDateTime.now());
        notice.setReadStatus((byte) 0);
        return userNoticeMapper.insertSelective(notice);
    }

    /**
     * 批量添加站内信
     */
    public void batchAdd(List<LitemallUserNotice> notices) {
        LocalDateTime now = LocalDateTime.now();
        for (LitemallUserNotice notice : notices) {
            notice.setAddTime(now);
            notice.setUpdateTime(now);
            notice.setReadStatus((byte) 0);
            userNoticeMapper.insertSelective(notice);
        }
    }

    /**
     * 查询用户的站内信列表
     */
    public List<LitemallUserNotice> queryByUserId(Integer userId, Integer page, Integer limit, String sort, String order) {
        LitemallUserNoticeExample example = new LitemallUserNoticeExample();
        LitemallUserNoticeExample.Criteria criteria = example.createCriteria();

        criteria.andUserIdEqualTo(userId);
        criteria.andDeletedEqualTo(false);

        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        }

        PageHelper.startPage(page, limit);
        return userNoticeMapper.selectByExample(example);
    }

    /**
     * 标记已读
     */
    public int markAsRead(Integer id) {
        LitemallUserNotice notice = new LitemallUserNotice();
        notice.setId(id);
        notice.setReadStatus((byte) 1);
        notice.setReadTime(LocalDateTime.now());
        notice.setUpdateTime(LocalDateTime.now());
        return userNoticeMapper.updateByPrimaryKeySelective(notice);
    }

    /**
     * 批量标记已读
     */
    public int batchMarkAsRead(List<Integer> ids) {
        LitemallUserNotice notice = new LitemallUserNotice();
        notice.setReadStatus((byte) 1);
        notice.setReadTime(LocalDateTime.now());
        notice.setUpdateTime(LocalDateTime.now());

        LitemallUserNoticeExample example = new LitemallUserNoticeExample();
        example.or().andIdIn(ids).andDeletedEqualTo(false);
        return userNoticeMapper.updateByExampleSelective(notice, example);
    }

    /**
     * 删除站内信
     */
    public void deleteById(Integer id) {
        userNoticeMapper.logicalDeleteByPrimaryKey(id);
    }

    /**
     * 根据ID查询
     */
    public LitemallUserNotice findById(Integer id) {
        return userNoticeMapper.selectByPrimaryKey(id);
    }

    /**
     * 查询未读数量
     */
    public long countUnread(Integer userId) {
        LitemallUserNoticeExample example = new LitemallUserNoticeExample();
        example.or().andUserIdEqualTo(userId).andReadStatusEqualTo((byte) 0).andDeletedEqualTo(false);
        return userNoticeMapper.countByExample(example);
    }

    /**
     * 管理员查询站内信列表
     */
    public List<LitemallUserNotice> querySelective(Integer userId, Byte type, Integer page, Integer limit, String sort, String order) {
        LitemallUserNoticeExample example = new LitemallUserNoticeExample();
        LitemallUserNoticeExample.Criteria criteria = example.createCriteria();

        if (userId != null) {
            criteria.andUserIdEqualTo(userId);
        }
        if (type != null) {
            criteria.andTypeEqualTo(type);
        }
        criteria.andDeletedEqualTo(false);

        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        }

        PageHelper.startPage(page, limit);
        return userNoticeMapper.selectByExample(example);
    }
}
