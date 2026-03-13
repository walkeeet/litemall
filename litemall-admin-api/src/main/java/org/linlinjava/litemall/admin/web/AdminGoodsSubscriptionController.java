package org.linlinjava.litemall.admin.web;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.linlinjava.litemall.admin.annotation.RequiresPermissionsDesc;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.linlinjava.litemall.core.validator.Order;
import org.linlinjava.litemall.core.validator.Sort;
import org.linlinjava.litemall.db.domain.LitemallGoodsSubscription;
import org.linlinjava.litemall.db.service.LitemallGoodsSubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/subscription")
@Validated
public class AdminGoodsSubscriptionController {
    private final Log logger = LogFactory.getLog(AdminGoodsSubscriptionController.class);

    @Autowired
    private LitemallGoodsSubscriptionService subscriptionService;

    @RequiresPermissions("admin:subscription:list")
    @RequiresPermissionsDesc(menu = {"商品管理", "降价订阅"}, button = "查询")
    @GetMapping("/list")
    public Object list(@RequestParam(required = false) Integer userId,
                       @RequestParam(required = false) Integer goodsId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @Sort @RequestParam(defaultValue = "add_time") String sort,
                       @Order @RequestParam(defaultValue = "desc") String order) {
        List<LitemallGoodsSubscription> subscriptionList = subscriptionService.querySelective(userId, goodsId, page, limit, sort, order);
        return ResponseUtil.okList(subscriptionList);
    }
}
