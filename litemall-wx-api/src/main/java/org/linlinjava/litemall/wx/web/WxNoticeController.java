package org.linlinjava.litemall.wx.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.core.util.JacksonUtil;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.core.validator.Order;
import org.linlinjava.litemall.core.validator.Sort;
import org.linlinjava.litemall.db.domain.LitemallNoticeUser;
import org.linlinjava.litemall.db.service.LitemallNoticeUserService;
import org.linlinjava.litemall.wx.annotation.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wx/notice")
@Validated
public class WxNoticeController {
    private final Log logger = LogFactory.getLog(WxNoticeController.class);

    @Autowired
    private LitemallNoticeUserService noticeUserService;

    @GetMapping("list")
    public Object list(@LoginUser Integer userId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @Sort @RequestParam(defaultValue = "add_time") String sort,
                       @Order @RequestParam(defaultValue = "desc") String order) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        List<LitemallNoticeUser> noticeList = noticeUserService.queryByUserId(userId, page, limit, sort, order);

        List<Object> notices = new ArrayList<>(noticeList.size());
        for (LitemallNoticeUser notice : noticeList) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", notice.getId());
            n.put("noticeTitle", notice.getNoticeTitle());
            n.put("noticeContent", notice.getNoticeContent());
            n.put("noticeType", notice.getNoticeType());
            n.put("readTime", notice.getReadTime());
            n.put("addTime", notice.getAddTime());
            n.put("isRead", notice.getReadTime() != null);
            notices.add(n);
        }

        return ResponseUtil.okList(notices, noticeList);
    }

    @GetMapping("unread")
    public Object unread(@LoginUser Integer userId,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer limit) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        List<LitemallNoticeUser> noticeList = noticeUserService.queryUnread(userId, page, limit);

        List<Object> notices = new ArrayList<>(noticeList.size());
        for (LitemallNoticeUser notice : noticeList) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", notice.getId());
            n.put("noticeTitle", notice.getNoticeTitle());
            n.put("noticeContent", notice.getNoticeContent());
            n.put("noticeType", notice.getNoticeType());
            n.put("addTime", notice.getAddTime());
            notices.add(n);
        }

        return ResponseUtil.okList(notices, noticeList);
    }

    @GetMapping("unread/count")
    public Object unreadCount(@LoginUser Integer userId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        int count = noticeUserService.countUnread(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);

        return ResponseUtil.ok(data);
    }

    @PostMapping("read")
    public Object read(@LoginUser Integer userId, @RequestBody String body) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        Integer id = JacksonUtil.parseInteger(body, "id");
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        noticeUserService.markAsRead(id);

        return ResponseUtil.ok();
    }

    @PostMapping("read/all")
    public Object readAll(@LoginUser Integer userId) {
        if (userId == null) {
            return ResponseUtil.unlogin();
        }

        noticeUserService.markAllAsRead(userId);

        return ResponseUtil.ok();
    }
}
