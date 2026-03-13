package org.linlinjava.litemall.wx.web;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.core.validator.Order;
import org.linlinjava.litemall.core.validator.Sort;
import org.linlinjava.litemall.db.domain.LitemallUserNotice;
import org.linlinjava.litemall.db.service.LitemallUserNoticeService;
import org.linlinjava.litemall.wx.annotation.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户站内信服务
 */
@RestController
@RequestMapping("/wx/notice")
@Validated
public class WxNoticeController {
    private final Log logger = LogFactory.getLog(WxNoticeController.class);

    @Autowired
    private LitemallUserNoticeService userNoticeService;

    /**
     * 用户站内信列表
     *
     * @param userId 用户ID
     * @param page   分页页数
     * @param limit  分页大小
     * @param sort   排序字段
     * @param order  排序方式
     * @return 站内信列表
     */
    @GetMapping("list")
    public Object list(@LoginUser Integer userId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @Sort @RequestParam(defaultValue = "add_time") String sort,
                       @Order @RequestParam(defaultValue = "desc") String order) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        List<LitemallUserNotice> noticeList = userNoticeService.queryByUserId(userId, page, limit, sort, order);

        List<Object> notices = new ArrayList<>(noticeList.size());
        for (LitemallUserNotice notice : noticeList) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", notice.getId());
            n.put("title", notice.getTitle());
            n.put("content", notice.getContent());
            n.put("type", notice.getType());
            n.put("readStatus", notice.getReadStatus());
            n.put("addTime", notice.getAddTime());
            n.put("readTime", notice.getReadTime());
            notices.add(n);
        }

        return ResponseUtil.okList(notices, noticeList);
    }

    /**
     * 标记站内信已读
     *
     * @param userId 用户ID
     * @param id     站内信ID
     * @return 操作结果
     */
    @PostMapping("read")
    public Object read(@LoginUser Integer userId,
                       @NotNull @RequestParam Integer id) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        LitemallUserNotice notice = userNoticeService.findById(id);
        if (notice == null || !notice.getUserId().equals(userId)) {
            return ResponseUtil.badArgumentValue();
        }

        userNoticeService.markAsRead(id);
        return ResponseUtil.ok();
    }

    /**
     * 批量标记已读
     *
     * @param userId 用户ID
     * @param ids    站内信ID列表
     * @return 操作结果
     */
    @PostMapping("batchRead")
    public Object batchRead(@LoginUser Integer userId,
                            @RequestBody List<Integer> ids) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        if (ids == null || ids.isEmpty()) {
            return ResponseUtil.badArgument();
        }

        userNoticeService.batchMarkAsRead(ids);
        return ResponseUtil.ok();
    }

    /**
     * 删除站内信
     *
     * @param userId 用户ID
     * @param id     站内信ID
     * @return 操作结果
     */
    @PostMapping("delete")
    public Object delete(@LoginUser Integer userId,
                         @NotNull @RequestParam Integer id) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        LitemallUserNotice notice = userNoticeService.findById(id);
        if (notice == null || !notice.getUserId().equals(userId)) {
            return ResponseUtil.badArgumentValue();
        }

        userNoticeService.deleteById(id);
        return ResponseUtil.ok();
    }

    /**
     * 查询未读消息数量
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    @GetMapping("unreadCount")
    public Object unreadCount(@LoginUser Integer userId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        long count = userNoticeService.countUnread(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", count);
        return ResponseUtil.ok(result);
    }

    /**
     * 站内信详情
     *
     * @param userId 用户ID
     * @param id     站内信ID
     * @return 站内信详情
     */
    @GetMapping("detail")
    public Object detail(@LoginUser Integer userId,
                         @NotNull @RequestParam Integer id) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        LitemallUserNotice notice = userNoticeService.findById(id);
        if (notice == null || !notice.getUserId().equals(userId)) {
            return ResponseUtil.badArgumentValue();
        }

        // 标记为已读
        if (notice.getReadStatus() == 0) {
            userNoticeService.markAsRead(id);
            notice.setReadStatus((byte) 1);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", notice.getId());
        data.put("title", notice.getTitle());
        data.put("content", notice.getContent());
        data.put("type", notice.getType());
        data.put("readStatus", notice.getReadStatus());
        data.put("addTime", notice.getAddTime());
        data.put("readTime", notice.getReadTime());
        return ResponseUtil.ok(data);
    }
}
