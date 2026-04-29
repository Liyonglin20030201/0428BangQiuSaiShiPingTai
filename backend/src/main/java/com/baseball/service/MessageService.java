package com.baseball.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.Message;

import java.util.List;
import java.util.Map;

public interface MessageService extends IService<Message> {

    Page<Message> getPage(Page<Message> page, Long userId, Integer messageType, Integer isRead);

    List<Message> getMessagesByUser(Long userId);

    List<Message> getUnreadMessages(Long userId);

    int countUnread(Long userId);

    void markAsRead(Long id);

    void markAllAsRead(Long userId);

    void sendMessage(Long userId, Integer messageType, String title, String content);

    void sendMessage(Long userId, Integer messageType, String title, String content,
                      Integer relatedType, Long relatedId);

    void sendMessageWithTemplate(Long userId, String templateCode, Map<String, Object> variables);

    void sendBatchMessages(List<Long> userIds, Integer messageType, String title, String content);

    void sendBatchMessagesWithTemplate(List<Long> userIds, String templateCode, Map<String, Object> variables);

    List<Message> getMessagesByRelated(Integer relatedType, Long relatedId);
}
