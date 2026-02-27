package org.linlinjava.litemall.db.service;

import com.github.pagehelper.PageHelper;
import org.linlinjava.litemall.db.dao.LitemallUserMessageMapper;
import org.linlinjava.litemall.db.domain.LitemallUserMessage;
import org.linlinjava.litemall.db.domain.LitemallUserMessageExample;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LitemallUserMessageService {

    @Resource
    private LitemallUserMessageMapper userMessageMapper;

    /**
     * 查询用户消息列表
     *
     * @param userId 用户ID
     * @param type   消息类型
     * @param page   分页页数
     * @param limit  分页大小
     * @param sort   排序字段
     * @param order  排序方式
     * @return 消息列表
     */
    public List<LitemallUserMessage> queryByUser(Integer userId, Byte type, Integer page, Integer limit, String sort, String order) {
        LitemallUserMessageExample example = new LitemallUserMessageExample();
        LitemallUserMessageExample.Criteria criteria = example.createCriteria();
        criteria.andUserIdEqualTo(userId);
        criteria.andDeletedEqualTo(false);

        if (type != null) {
            criteria.andTypeEqualTo(type);
        }

        if (!StringUtils.isEmpty(sort) && !StringUtils.isEmpty(order)) {
            example.setOrderByClause(sort + " " + order);
        } else {
            example.setOrderByClause("add_time desc");
        }

        PageHelper.startPage(page, limit);
        return userMessageMapper.selectByExample(example);
    }

    /**
     * 查询用户未读消息数量
     *
     * @param userId 用户ID
     * @return 未读消息数量
     */
    public int countUnread(Integer userId) {
        LitemallUserMessageExample example = new LitemallUserMessageExample();
        example.or().andUserIdEqualTo(userId)
                .andIsReadEqualTo(false)
                .andDeletedEqualTo(false);
        return (int) userMessageMapper.countByExample(example);
    }

    /**
     * 添加消息
     *
     * @param message 消息信息
     * @return 影响行数
     */
    public int add(LitemallUserMessage message) {
        message.setAddTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        message.setIsRead(false);
        return userMessageMapper.insertSelective(message);
    }

    /**
     * 标记消息为已读
     *
     * @param id     消息ID
     * @param userId 用户ID
     */
    public void markAsRead(Integer id, Integer userId) {
        LitemallUserMessageExample example = new LitemallUserMessageExample();
        example.or().andIdEqualTo(id)
                .andUserIdEqualTo(userId)
                .andDeletedEqualTo(false);

        LitemallUserMessage message = new LitemallUserMessage();
        message.setIsRead(true);
        message.setReadTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        userMessageMapper.updateByExampleSelective(message, example);
    }

    /**
     * 标记用户所有消息为已读
     *
     * @param userId 用户ID
     */
    public void markAllAsRead(Integer userId) {
        LitemallUserMessageExample example = new LitemallUserMessageExample();
        example.or().andUserIdEqualTo(userId)
                .andIsReadEqualTo(false)
                .andDeletedEqualTo(false);

        LitemallUserMessage message = new LitemallUserMessage();
        message.setIsRead(true);
        message.setReadTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        userMessageMapper.updateByExampleSelective(message, example);
    }

    /**
     * 删除消息（逻辑删除）
     *
     * @param id     消息ID
     * @param userId 用户ID
     */
    public void deleteById(Integer id, Integer userId) {
        LitemallUserMessageExample example = new LitemallUserMessageExample();
        example.or().andIdEqualTo(id)
                .andUserIdEqualTo(userId);
        userMessageMapper.logicalDeleteByExample(example);
    }

    /**
     * 查询消息详情
     *
     * @param id     消息ID
     * @param userId 用户ID
     * @return 消息信息
     */
    public LitemallUserMessage findById(Integer id, Integer userId) {
        LitemallUserMessageExample example = new LitemallUserMessageExample();
        example.or().andIdEqualTo(id)
                .andUserIdEqualTo(userId)
                .andDeletedEqualTo(false);
        return userMessageMapper.selectOneByExample(example);
    }

    /**
     * 批量添加消息
     *
     * @param messages 消息列表
     */
    public void batchAdd(List<LitemallUserMessage> messages) {
        for (LitemallUserMessage message : messages) {
            message.setAddTime(LocalDateTime.now());
            message.setUpdateTime(LocalDateTime.now());
            message.setIsRead(false);
            userMessageMapper.insertSelective(message);
        }
    }
}
