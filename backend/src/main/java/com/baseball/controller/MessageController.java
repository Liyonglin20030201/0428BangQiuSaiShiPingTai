package com.baseball.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baseball.common.Result;
import com.baseball.entity.Message;
import com.baseball.entity.NotificationSetting;
import com.baseball.service.MessageService;
import com.baseball.service.NotificationSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private NotificationSettingService notificationSettingService;

    @GetMapping("/my")
    public Result<Page<Message>> getMyMessages(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer messageType,
            @RequestParam(required = false) Integer isRead) {
        Page<Message> page = new Page<>(pageNum, pageSize);
        Page<Message> result = messageService.getPage(page, 1L, messageType, isRead);
        return Result.success(result);
    }

    @GetMapping("/my/unread-count")
    public Result<Map<String, Object>> getUnreadCount() {
        int count = messageService.countUnread(1L);
        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", count);
        return Result.success(result);
    }

    @GetMapping("/my/unread")
    public Result<List<Message>> getUnreadMessages() {
        List<Message> messages = messageService.getUnreadMessages(1L);
        return Result.success(messages);
    }

    @GetMapping("/{id}")
    public Result<Message> getMessage(@PathVariable Long id) {
        messageService.markAsRead(id);
        Message message = messageService.getById(id);
        return Result.success(message);
    }

    @PostMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.success();
    }

    @PostMapping("/all/read")
    public Result<Void> markAllAsRead() {
        messageService.markAllAsRead(1L);
        return Result.success();
    }

    @GetMapping("/settings")
    public Result<List<NotificationSetting>> getNotificationSettings() {
        List<NotificationSetting> settings = notificationSettingService.getByUserId(1L);
        if (settings.isEmpty()) {
            notificationSettingService.initDefaultSettings(1L);
            settings = notificationSettingService.getByUserId(1L);
        }
        return Result.success(settings);
    }

    @PutMapping("/settings/{messageType}")
    public Result<NotificationSetting> updateNotificationSetting(
            @PathVariable Integer messageType,
            @RequestBody Map<String, Integer> settings) {
        NotificationSetting setting = notificationSettingService.saveSetting(
                1L, messageType,
                settings.get("channelSite"),
                settings.get("channelEmail"),
                settings.get("channelSms")
        );
        return Result.success(setting);
    }

    @PutMapping("/settings/quiet-hours")
    public Result<Void> updateQuietHours(@RequestBody Map<String, String> params) {
        notificationSettingService.updateQuietHours(
                1L,
                params.get("quietStart"),
                params.get("quietEnd")
        );
        return Result.success();
    }

    @PostMapping("/send")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> sendMessage(
            @RequestParam Long userId,
            @RequestParam Integer messageType,
            @RequestParam String title,
            @RequestParam(required = false) String content) {
        messageService.sendMessage(userId, messageType, title, content);
        return Result.success();
    }

    @PostMapping("/send/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> sendBatchMessages(
            @RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Long> userIds = (List<Long>) params.get("userIds");
        Integer messageType = (Integer) params.get("messageType");
        String title = (String) params.get("title");
        String content = (String) params.get("content");
        messageService.sendBatchMessages(userIds, messageType, title, content);
        return Result.success();
    }

    @GetMapping("/admin/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<Message>> getMessagePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer messageType,
            @RequestParam(required = false) Integer isRead) {
        Page<Message> page = new Page<>(pageNum, pageSize);
        Page<Message> result = messageService.getPage(page, userId, messageType, isRead);
        return Result.success(result);
    }
}
