package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.vo.MessageVO;

/**
 * 消息服务接口
 */
public interface OaMessageService {

    /**
     * 发送消息
     */
    void send(Long userId, Integer msgType, String title, String content, Long bizId, String bizType, Long senderId, String senderName);

    /**
     * 发送系统消息
     */
    void sendSystemMessage(Long userId, String title, String content);

    /**
     * 获取消息详情
     */
    MessageVO getById(Long id);

    /**
     * 获取我的消息列表
     */
    Page<MessageVO> getMyMessages(Long userId, Integer pageNum, Integer pageSize, Integer isRead, Integer msgType);

    /**
     * 标记为已读
     */
    void markAsRead(Long id);

    /**
     * 全部标记为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 删除消息
     */
    void delete(Long id);

    /**
     * 获取未读消息数量
     */
    Long getUnreadCount(Long userId);
}
