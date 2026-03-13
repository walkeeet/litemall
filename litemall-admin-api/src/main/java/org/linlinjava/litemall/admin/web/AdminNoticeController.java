package org.linlinjava.litemall.admin.web;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.core.validator.Order;
import org.linlinjava.litemall.core.validator.Sort;
import org.linlinjava.litemall.db.domain.LitemallUserNotice;
import org.linlinjava.litemall.db.service.LitemallUserNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员站内信管理
 */
@RestController
@RequestMapping("/admin/notice")
@Validated
public class AdminNoticeController {
    private final Log logger = LogFactory.getLog(AdminNoticeController.class);

    @Autowired
    private LitemallUserNoticeService userNoticeService;

    /**
     * 查询站内信列表
     *
     * @param userId 用户ID
     * @param type   消息类型
     * @param page   分页页数
     * @param limit  分页大小
     * @param sort   排序字段
     * @param order  排序方式
     * @return 站内信列表
     */
    @GetMapping("list")
    public Object list(@RequestParam(required = false) Integer userId,
                       @RequestParam(required = false) Byte type,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @Sort @RequestParam(defaultValue = "add_time") String sort,
                       @Order @RequestParam(defaultValue = "desc") String order) {

        List<LitemallUserNotice> noticeList = userNoticeService.querySelective(userId, type, page, limit, sort, order);

        List<Object> notices = new ArrayList<>(noticeList.size());
        for (LitemallUserNotice notice : noticeList) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", notice.getId());
            n.put("userId", notice.getUserId());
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
     * 站内信详情
     *
     * @param id 站内信ID
     * @return 站内信详情
     */
    @GetMapping("detail")
    public Object detail(@RequestParam Integer id) {
        LitemallUserNotice notice = userNoticeService.findById(id);
        if (notice == null) {
            return ResponseUtil.badArgumentValue();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", notice.getId());
        data.put("userId", notice.getUserId());
        data.put("title", notice.getTitle());
        data.put("content", notice.getContent());
        data.put("type", notice.getType());
        data.put("readStatus", notice.getReadStatus());
        data.put("addTime", notice.getAddTime());
        data.put("readTime", notice.getReadTime());
        return ResponseUtil.ok(data);
    }

    /**
     * 删除站内信
     *
     * @param id 站内信ID
     * @return 操作结果
     */
    @PostMapping("delete")
    public Object delete(@RequestBody LitemallUserNotice notice) {
        Integer id = notice.getId();
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        userNoticeService.deleteById(id);
        return ResponseUtil.ok();
    }
}
