package com.baseball.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baseball.entity.NotificationSetting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface NotificationSettingMapper extends BaseMapper<NotificationSetting> {

    @Select("SELECT * FROM notification_setting WHERE user_id = #{userId} AND deleted = 0")
    List<NotificationSetting> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM notification_setting WHERE user_id = #{userId} AND message_type = #{messageType} AND deleted = 0")
    Optional<NotificationSetting> findByUserIdAndMessageType(@Param("userId") Long userId, @Param("messageType") Integer messageType);
}
