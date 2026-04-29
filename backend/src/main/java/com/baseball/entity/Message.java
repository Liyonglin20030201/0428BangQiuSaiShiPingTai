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
@TableName("message")
public class Message implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer messageType;

    private String title;

    private String content;

    private Integer relatedType;

    private Long relatedId;

    private Integer isRead;

    private Integer isImportant;

    private LocalDateTime sendTime;

    private LocalDateTime readTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    public static final int RELATED_TYPE_SCHEDULE = 0;
    @TableField(exist = false)
    public static final int RELATED_TYPE_GAME = 1;
    @TableField(exist = false)
    public static final int RELATED_TYPE_TEAM = 2;
    @TableField(exist = false)
    public static final int RELATED_TYPE_PLAYER = 3;
    @TableField(exist = false)
    public static final int RELATED_TYPE_REFEREE = 4;
}
