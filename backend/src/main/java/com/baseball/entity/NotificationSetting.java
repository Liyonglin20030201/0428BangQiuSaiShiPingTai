package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("notification_setting")
public class NotificationSetting implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer messageType;

    private Integer channelSite;

    private Integer channelEmail;

    private Integer channelSms;

    private LocalTime quietStart;

    private LocalTime quietEnd;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int CHANNEL_ENABLED = 1;
    @TableField(exist = false)
    public static final int CHANNEL_DISABLED = 0;
}
