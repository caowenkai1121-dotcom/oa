package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.security.LoginUser;
import com.oa.service.OaMessageService;
import com.oa.utils.RequestUtils;
import com.oa.vo.MessageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/message")
public class OaMessageController {

    @Autowired
    private OaMessageService messageService;

    /**
     * 获取消息详情
     */
    @GetMapping("/{id}")
    public Result<MessageVO> getById(@PathVariable Long id) {
        MessageVO vo = messageService.getById(id);
        return Result.success(vo);
    }

    /**
     * 获取我的消息列表
     */
    @GetMapping("/list")
    public Result<Page<MessageVO>> getMyMessages(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer isRead,
            @RequestParam(required = false) Integer msgType) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<MessageVO> page = messageService.getMyMessages(user.getUserId(), pageNum, pageSize, isRead, msgType);
        return Result.success(page);
    }

    /**
     * 标记为已读
     */
    @PostMapping("/read/{id}")
    public Result<?> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.success("已标记为已读");
    }

    /**
     * 全部标记为已读
     */
    @PostMapping("/read/all")
    public Result<?> markAllAsRead() {
        LoginUser user = RequestUtils.getLoginUser();
        messageService.markAllAsRead(user.getUserId());
        return Result.success("已全部标记为已读");
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        messageService.delete(id);
        return Result.success("删除成功");
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread/count")
    public Result<Long> getUnreadCount() {
        LoginUser user = RequestUtils.getLoginUser();
        Long count = messageService.getUnreadCount(user.getUserId());
        return Result.success(count);
    }
}
