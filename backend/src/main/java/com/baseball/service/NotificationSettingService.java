package com.baseball.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baseball.entity.NotificationSetting;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface NotificationSettingService extends IService<NotificationSetting> {

    List<NotificationSetting> getByUserId(Long userId);

    Optional<NotificationSetting> getByUserIdAndMessageType(Long userId, Integer messageType);

    NotificationSetting saveSetting(Long userId, Integer messageType,
                                    Integer channelSite, Integer channelEmail, Integer channelSms);

    void initDefaultSettings(Long userId);

    boolean isChannelEnabled(Long userId, Integer messageType, Integer channelType);

    List<Long> filterUsersByNotificationSettings(List<Long> userIds,
                                                    Integer messageType, Integer channelType);

    void updateQuietHours(Long userId, String quietStart, String quietEnd);

    Map<Integer, NotificationSetting> getUserSettingsMap(Long userId);
}
