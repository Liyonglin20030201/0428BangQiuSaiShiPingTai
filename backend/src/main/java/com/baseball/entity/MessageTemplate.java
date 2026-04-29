package com.baseball.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("message_template")
public class MessageTemplate implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String templateCode;

    private String templateName;

    private Integer messageType;

    private Integer channelType;

    private String subjectTemplate;

    private String contentTemplate;

    private String variables;

    private Integer isEnabled;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int MESSAGE_TYPE_SCHEDULE_CHANGE = 0;
    @TableField(exist = false)
    public static final int MESSAGE_TYPE_SCORE_UPDATE = 1;
    @TableField(exist = false)
    public static final int MESSAGE_TYPE_NEWS = 2;
    @TableField(exist = false)
    public static final int MESSAGE_TYPE_REGISTRATION = 3;
    @TableField(exist = false)
    public static final int MESSAGE_TYPE_REFEREE_ASSIGN = 4;
    @TableField(exist = false)
    public static final int MESSAGE_TYPE_SYSTEM = 5;

    @TableField(exist = false)
    public static final int CHANNEL_SITE = 0;
    @TableField(exist = false)
    public static final int CHANNEL_EMAIL = 1;
    @TableField(exist = false)
    public static final int CHANNEL_SMS = 2;
}
