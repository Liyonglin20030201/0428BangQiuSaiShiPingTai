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
@TableName("message_send_record")
public class MessageSendRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long messageId;

    private String templateCode;

    private Long userId;

    private Integer channelType;

    private String targetAddress;

    private String title;

    private String content;

    private Integer sendStatus;

    private LocalDateTime sendTime;

    private String failReason;

    private Integer retryCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int STATUS_PENDING = 0;
    @TableField(exist = false)
    public static final int STATUS_SUCCESS = 1;
    @TableField(exist = false)
    public static final int STATUS_FAILED = 2;
}
