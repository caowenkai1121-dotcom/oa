package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.OaMessage;
import com.oa.mapper.OaMessageMapper;
import com.oa.service.OaMessageService;
import com.oa.vo.MessageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 消息服务实现
 */
@Service
public class OaMessageServiceImpl implements OaMessageService {

    @Autowired
    private OaMessageMapper messageMapper;

    @Override
    public void send(Long userId, Integer msgType, String title, String content, Long bizId, String bizType, Long senderId, String senderName) {
        OaMessage message = new OaMessage();
        message.setUserId(userId);
        message.setMsgType(msgType);
        message.setTitle(title);
        message.setContent(content);
        message.setBizId(bizId);
        message.setBizType(bizType);
        message.setSenderId(senderId);
        message.setSenderName(senderName);
        message.setIsRead(0);
        messageMapper.insert(message);
    }

    @Override
    public void sendSystemMessage(Long userId, String title, String content) {
        send(userId, 1, title, content, null, null, null, "系统");
    }

    @Override
    public MessageVO getById(Long id) {
        OaMessage message = messageMapper.selectById(id);
        return message != null ? convertToVO(message) : null;
    }

    @Override
    public Page<MessageVO> getMyMessages(Long userId, Integer pageNum, Integer pageSize, Integer isRead, Integer msgType) {
        Page<OaMessage> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaMessage::getUserId, userId);
        if (isRead != null) {
            wrapper.eq(OaMessage::getIsRead, isRead);
        }
        if (msgType != null) {
            wrapper.eq(OaMessage::getMsgType, msgType);
        }
        wrapper.orderByDesc(OaMessage::getCreateTime);
        Page<OaMessage> result = messageMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public void markAsRead(Long id) {
        messageMapper.markAsRead(id);
    }

    @Override
    public void markAllAsRead(Long userId) {
        messageMapper.markAllAsRead(userId);
    }

    @Override
    public void delete(Long id) {
        messageMapper.deleteById(id);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        LambdaQueryWrapper<OaMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaMessage::getUserId, userId)
                .eq(OaMessage::getIsRead, 0);
        return messageMapper.selectCount(wrapper);
    }

    private Page<MessageVO> convertPage(Page<OaMessage> page) {
        Page<MessageVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private MessageVO convertToVO(OaMessage message) {
        MessageVO vo = new MessageVO();
        vo.setId(message.getId());
        vo.setUserId(message.getUserId());
        vo.setMsgType(message.getMsgType());
        vo.setMsgTypeText(getMsgTypeText(message.getMsgType()));
        vo.setTitle(message.getTitle());
        vo.setContent(message.getContent());
        vo.setBizId(message.getBizId());
        vo.setBizType(message.getBizType());
        vo.setIsRead(message.getIsRead());
        vo.setIsReadText(message.getIsRead() == 1 ? "已读" : "未读");
        vo.setReadTime(message.getReadTime());
        vo.setSenderId(message.getSenderId());
        vo.setSenderName(message.getSenderName());
        vo.setCreateTime(message.getCreateTime());
        return vo;
    }

    private String getMsgTypeText(Integer msgType) {
        if (msgType == null) return "系统消息";
        switch (msgType) {
            case 1: return "系统消息";
            case 2: return "审批提醒";
            case 3: return "会议提醒";
            case 4: return "任务提醒";
            case 5: return "公文提醒";
            default: return "系统消息";
        }
    }
}
